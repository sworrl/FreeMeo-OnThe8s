package com.weatherstartv;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Environment;
import android.os.StatFs;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: UploadReceiptStore.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0007\bÆ\u0002\u0018\u00002\u00020\u0001:\u0002*+B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\n\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\fJ\u0010\u0010\r\u001a\u00020\u00072\u0006\u0010\u000e\u001a\u00020\u000fH\u0002J\u001c\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00070\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u0010\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u000e\u001a\u00020\u000fH\u0002J\u000e\u0010\u0015\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\fJ\u000e\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u000e\u001a\u00020\u000fJ\u000e\u0010\u0018\u001a\u00020\u00042\u0006\u0010\u0019\u001a\u00020\u0007J\u0010\u0010\u001a\u001a\u0004\u0018\u00010\f2\u0006\u0010\u000e\u001a\u00020\u000fJ\u0010\u0010\u001b\u001a\u0004\u0018\u00010\f2\u0006\u0010\u000e\u001a\u00020\u000fJ\u0010\u0010\u001c\u001a\u00020\u00172\u0006\u0010\u000e\u001a\u00020\u000fH\u0002J\u0018\u0010\u001d\u001a\n \u001f*\u0004\u0018\u00010\u001e0\u001e2\u0006\u0010\u000e\u001a\u00020\u000fH\u0002J8\u0010 \u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010!\u001a\u00020\u00042\u0006\u0010\"\u001a\u00020\u00042\f\u0010#\u001a\b\u0012\u0004\u0012\u00020%0$2\n\b\u0002\u0010&\u001a\u0004\u0018\u00010\u0013J\u001a\u0010'\u001a\u0004\u0018\u00010\f2\u0006\u0010\u000e\u001a\u00020\u000f2\b\b\u0002\u0010(\u001a\u00020\u0007J\u000e\u0010)\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\fR\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006,"}, d2 = {"Lcom/weatherstartv/UploadReceiptStore;", "", "()V", "ACTION_RECEIPT_UPDATED", "", "KEY_ACTIVE_RECEIPT", "MERGE_WINDOW_MS", "", "MODAL_DURATION_MS", "PREFS_NAME", "capacityLine", "receipt", "Lcom/weatherstartv/UploadReceiptStore$Receipt;", "computePhotoLibraryBytes", "context", "Landroid/content/Context;", "computeStorageStats", "Lkotlin/Pair;", "anchor", "Ljava/io/File;", "defaultStorageAnchor", "detailLine", "dismiss", "", "formatBytes", "bytes", "getActiveReceipt", "getSettingsAlertReceipt", "notifyChanged", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "record", "sourceKey", "sourceLabel", "items", "", "Lcom/weatherstartv/UploadReceiptStore$Item;", "storageAnchor", "reopenModal", "durationMs", "summaryLine", "Item", "Receipt", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UploadReceiptStore {
    public static final String ACTION_RECEIPT_UPDATED = "com.onthe8s.UPLOAD_RECEIPT_UPDATED";
    public static final UploadReceiptStore INSTANCE = new UploadReceiptStore();
    private static final String KEY_ACTIVE_RECEIPT = "active_receipt";
    private static final long MERGE_WINDOW_MS = 90000;
    private static final long MODAL_DURATION_MS = 120000;
    private static final String PREFS_NAME = "upload_receipts";

    private UploadReceiptStore() {
    }

    /* JADX INFO: compiled from: UploadReceiptStore.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0011\u001a\u00020\u0012HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0014"}, d2 = {"Lcom/weatherstartv/UploadReceiptStore$Item;", "", "name", "", "sizeBytes", "", "(Ljava/lang/String;J)V", "getName", "()Ljava/lang/String;", "getSizeBytes", "()J", "component1", "component2", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Item {
        private final String name;
        private final long sizeBytes;

        public static /* synthetic */ Item copy$default(Item item, String str, long j, int i, Object obj) {
            if ((i & 1) != 0) {
                str = item.name;
            }
            if ((i & 2) != 0) {
                j = item.sizeBytes;
            }
            return item.copy(str, j);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getName() {
            return this.name;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final long getSizeBytes() {
            return this.sizeBytes;
        }

        public final Item copy(String name, long sizeBytes) {
            Intrinsics.checkNotNullParameter(name, "name");
            return new Item(name, sizeBytes);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Item)) {
                return false;
            }
            Item item = (Item) other;
            return Intrinsics.areEqual(this.name, item.name) && this.sizeBytes == item.sizeBytes;
        }

        public final String getName() {
            return this.name;
        }

        public final long getSizeBytes() {
            return this.sizeBytes;
        }

        public int hashCode() {
            return (this.name.hashCode() * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.sizeBytes);
        }

        public String toString() {
            return "Item(name=" + this.name + ", sizeBytes=" + this.sizeBytes + ')';
        }

        public Item(String name, long j) {
            Intrinsics.checkNotNullParameter(name, "name");
            this.name = name;
            this.sizeBytes = j;
        }
    }

    /* JADX INFO: compiled from: UploadReceiptStore.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010 \n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\"\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\b\u0018\u0000 62\u00020\u0001:\u00016Bc\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\u000b\u0012\u0006\u0010\r\u001a\u00020\u000b\u0012\u0006\u0010\u000e\u001a\u00020\u000b\u0012\u0006\u0010\u000f\u001a\u00020\u000b\u0012\u0006\u0010\u0010\u001a\u00020\u000b¢\u0006\u0002\u0010\u0011J\t\u0010!\u001a\u00020\u0003HÆ\u0003J\t\u0010\"\u001a\u00020\u000bHÆ\u0003J\t\u0010#\u001a\u00020\u000bHÆ\u0003J\t\u0010$\u001a\u00020\u0003HÆ\u0003J\t\u0010%\u001a\u00020\u0003HÆ\u0003J\u000f\u0010&\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007HÆ\u0003J\t\u0010'\u001a\u00020\tHÆ\u0003J\t\u0010(\u001a\u00020\u000bHÆ\u0003J\t\u0010)\u001a\u00020\u000bHÆ\u0003J\t\u0010*\u001a\u00020\u000bHÆ\u0003J\t\u0010+\u001a\u00020\u000bHÆ\u0003J}\u0010,\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\u000b2\b\b\u0002\u0010\r\u001a\u00020\u000b2\b\b\u0002\u0010\u000e\u001a\u00020\u000b2\b\b\u0002\u0010\u000f\u001a\u00020\u000b2\b\b\u0002\u0010\u0010\u001a\u00020\u000bHÆ\u0001J\u0013\u0010-\u001a\u00020.2\b\u0010/\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00100\u001a\u00020\tHÖ\u0001J\u0010\u00101\u001a\u00020.2\b\b\u0002\u00102\u001a\u00020\u000bJ\u0006\u00103\u001a\u000204J\t\u00105\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\r\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\u0010\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0013R\u0011\u0010\f\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0013R\u0011\u0010\u000f\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0013R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0015R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0015R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u0013R\u0011\u0010\u000e\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u0013¨\u00067"}, d2 = {"Lcom/weatherstartv/UploadReceiptStore$Receipt;", "", "id", "", "sourceKey", "sourceLabel", "itemNames", "", "itemCount", "", "totalBytesReceived", "", "photoLibraryBytes", "freeBytes", "totalStorageBytes", "receivedAtMs", "modalUntilMs", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;IJJJJJJ)V", "getFreeBytes", "()J", "getId", "()Ljava/lang/String;", "getItemCount", "()I", "getItemNames", "()Ljava/util/List;", "getModalUntilMs", "getPhotoLibraryBytes", "getReceivedAtMs", "getSourceKey", "getSourceLabel", "getTotalBytesReceived", "getTotalStorageBytes", "component1", "component10", "component11", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "", "other", "hashCode", "isModalActive", "nowMs", "toJson", "Lorg/json/JSONObject;", "toString", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Receipt {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        private final long freeBytes;
        private final String id;
        private final int itemCount;
        private final List<String> itemNames;
        private final long modalUntilMs;
        private final long photoLibraryBytes;
        private final long receivedAtMs;
        private final String sourceKey;
        private final String sourceLabel;
        private final long totalBytesReceived;
        private final long totalStorageBytes;

        /* JADX WARN: Multi-variable type inference failed */
        public static /* synthetic */ Receipt copy$default(Receipt receipt, String str, String str2, String str3, List list, int i, long j, long j2, long j3, long j4, long j5, long j6, int i2, Object obj) {
            return receipt.copy((i2 & 1) != 0 ? receipt.id : str, (i2 & 2) != 0 ? receipt.sourceKey : str2, (i2 & 4) != 0 ? receipt.sourceLabel : str3, (i2 & 8) != 0 ? receipt.itemNames : list, (i2 & 16) != 0 ? receipt.itemCount : i, (i2 & 32) != 0 ? receipt.totalBytesReceived : j, (i2 & 64) != 0 ? receipt.photoLibraryBytes : j2, (i2 & 128) != 0 ? receipt.freeBytes : j3, (i2 & 256) != 0 ? receipt.totalStorageBytes : j4, (i2 & 512) != 0 ? receipt.receivedAtMs : j5, (i2 & 1024) != 0 ? receipt.modalUntilMs : j6);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getId() {
            return this.id;
        }

        /* JADX INFO: renamed from: component10, reason: from getter */
        public final long getReceivedAtMs() {
            return this.receivedAtMs;
        }

        /* JADX INFO: renamed from: component11, reason: from getter */
        public final long getModalUntilMs() {
            return this.modalUntilMs;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getSourceKey() {
            return this.sourceKey;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getSourceLabel() {
            return this.sourceLabel;
        }

        public final List<String> component4() {
            return this.itemNames;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final int getItemCount() {
            return this.itemCount;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final long getTotalBytesReceived() {
            return this.totalBytesReceived;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final long getPhotoLibraryBytes() {
            return this.photoLibraryBytes;
        }

        /* JADX INFO: renamed from: component8, reason: from getter */
        public final long getFreeBytes() {
            return this.freeBytes;
        }

        /* JADX INFO: renamed from: component9, reason: from getter */
        public final long getTotalStorageBytes() {
            return this.totalStorageBytes;
        }

        public final Receipt copy(String id, String sourceKey, String sourceLabel, List<String> itemNames, int itemCount, long totalBytesReceived, long photoLibraryBytes, long freeBytes, long totalStorageBytes, long receivedAtMs, long modalUntilMs) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(sourceKey, "sourceKey");
            Intrinsics.checkNotNullParameter(sourceLabel, "sourceLabel");
            Intrinsics.checkNotNullParameter(itemNames, "itemNames");
            return new Receipt(id, sourceKey, sourceLabel, itemNames, itemCount, totalBytesReceived, photoLibraryBytes, freeBytes, totalStorageBytes, receivedAtMs, modalUntilMs);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Receipt)) {
                return false;
            }
            Receipt receipt = (Receipt) other;
            return Intrinsics.areEqual(this.id, receipt.id) && Intrinsics.areEqual(this.sourceKey, receipt.sourceKey) && Intrinsics.areEqual(this.sourceLabel, receipt.sourceLabel) && Intrinsics.areEqual(this.itemNames, receipt.itemNames) && this.itemCount == receipt.itemCount && this.totalBytesReceived == receipt.totalBytesReceived && this.photoLibraryBytes == receipt.photoLibraryBytes && this.freeBytes == receipt.freeBytes && this.totalStorageBytes == receipt.totalStorageBytes && this.receivedAtMs == receipt.receivedAtMs && this.modalUntilMs == receipt.modalUntilMs;
        }

        public final long getFreeBytes() {
            return this.freeBytes;
        }

        public final String getId() {
            return this.id;
        }

        public final int getItemCount() {
            return this.itemCount;
        }

        public final List<String> getItemNames() {
            return this.itemNames;
        }

        public final long getModalUntilMs() {
            return this.modalUntilMs;
        }

        public final long getPhotoLibraryBytes() {
            return this.photoLibraryBytes;
        }

        public final long getReceivedAtMs() {
            return this.receivedAtMs;
        }

        public final String getSourceKey() {
            return this.sourceKey;
        }

        public final String getSourceLabel() {
            return this.sourceLabel;
        }

        public final long getTotalBytesReceived() {
            return this.totalBytesReceived;
        }

        public final long getTotalStorageBytes() {
            return this.totalStorageBytes;
        }

        public int hashCode() {
            return (((((((((((((((((((this.id.hashCode() * 31) + this.sourceKey.hashCode()) * 31) + this.sourceLabel.hashCode()) * 31) + this.itemNames.hashCode()) * 31) + this.itemCount) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.totalBytesReceived)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.photoLibraryBytes)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.freeBytes)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.totalStorageBytes)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.receivedAtMs)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.modalUntilMs);
        }

        public final boolean isModalActive(long nowMs) {
            return nowMs < this.modalUntilMs;
        }

        public String toString() {
            return "Receipt(id=" + this.id + ", sourceKey=" + this.sourceKey + ", sourceLabel=" + this.sourceLabel + ", itemNames=" + this.itemNames + ", itemCount=" + this.itemCount + ", totalBytesReceived=" + this.totalBytesReceived + ", photoLibraryBytes=" + this.photoLibraryBytes + ", freeBytes=" + this.freeBytes + ", totalStorageBytes=" + this.totalStorageBytes + ", receivedAtMs=" + this.receivedAtMs + ", modalUntilMs=" + this.modalUntilMs + ')';
        }

        public Receipt(String id, String sourceKey, String sourceLabel, List<String> itemNames, int i, long j, long j2, long j3, long j4, long j5, long j6) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(sourceKey, "sourceKey");
            Intrinsics.checkNotNullParameter(sourceLabel, "sourceLabel");
            Intrinsics.checkNotNullParameter(itemNames, "itemNames");
            this.id = id;
            this.sourceKey = sourceKey;
            this.sourceLabel = sourceLabel;
            this.itemNames = itemNames;
            this.itemCount = i;
            this.totalBytesReceived = j;
            this.photoLibraryBytes = j2;
            this.freeBytes = j3;
            this.totalStorageBytes = j4;
            this.receivedAtMs = j5;
            this.modalUntilMs = j6;
        }

        public static /* synthetic */ boolean isModalActive$default(Receipt receipt, long j, int i, Object obj) {
            if ((i & 1) != 0) {
                j = System.currentTimeMillis();
            }
            return receipt.isModalActive(j);
        }

        public final JSONObject toJson() throws JSONException {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("id", this.id);
            jSONObject.put("sourceKey", this.sourceKey);
            jSONObject.put("sourceLabel", this.sourceLabel);
            jSONObject.put("itemCount", this.itemCount);
            jSONObject.put("totalBytesReceived", this.totalBytesReceived);
            jSONObject.put("photoLibraryBytes", this.photoLibraryBytes);
            jSONObject.put("freeBytes", this.freeBytes);
            jSONObject.put("totalStorageBytes", this.totalStorageBytes);
            jSONObject.put("receivedAtMs", this.receivedAtMs);
            jSONObject.put("modalUntilMs", this.modalUntilMs);
            JSONArray jSONArray = new JSONArray();
            Iterator<T> it = this.itemNames.iterator();
            while (it.hasNext()) {
                jSONArray.put((String) it.next());
            }
            Unit unit = Unit.INSTANCE;
            jSONObject.put("itemNames", jSONArray);
            return jSONObject;
        }

        /* JADX INFO: compiled from: UploadReceiptStore.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006¨\u0006\u0007"}, d2 = {"Lcom/weatherstartv/UploadReceiptStore$Receipt$Companion;", "", "()V", "fromJson", "Lcom/weatherstartv/UploadReceiptStore$Receipt;", "json", "Lorg/json/JSONObject;", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final Receipt fromJson(JSONObject json) {
                Intrinsics.checkNotNullParameter(json, "json");
                String strOptString = json.optString("id");
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                String strOptString2 = json.optString("sourceKey");
                Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                String strOptString3 = json.optString("sourceLabel");
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                List listCreateListBuilder = CollectionsKt.createListBuilder();
                JSONArray jSONArrayOptJSONArray = json.optJSONArray("itemNames");
                if (jSONArrayOptJSONArray == null) {
                    jSONArrayOptJSONArray = new JSONArray();
                } else {
                    Intrinsics.checkNotNull(jSONArrayOptJSONArray);
                }
                int length = jSONArrayOptJSONArray.length();
                for (int i = 0; i < length; i++) {
                    String strOptString4 = jSONArrayOptJSONArray.optString(i);
                    Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                    listCreateListBuilder.add(strOptString4);
                }
                Unit unit = Unit.INSTANCE;
                return new Receipt(strOptString, strOptString2, strOptString3, CollectionsKt.build(listCreateListBuilder), json.optInt("itemCount", 0), json.optLong("totalBytesReceived", 0L), json.optLong("photoLibraryBytes", 0L), json.optLong("freeBytes", 0L), json.optLong("totalStorageBytes", 0L), json.optLong("receivedAtMs", 0L), json.optLong("modalUntilMs", 0L));
            }
        }
    }

    public static /* synthetic */ Receipt record$default(UploadReceiptStore uploadReceiptStore, Context context, String str, String str2, List list, File file, int i, Object obj) {
        if ((i & 16) != 0) {
            file = null;
        }
        return uploadReceiptStore.record(context, str, str2, list, file);
    }

    public final synchronized Receipt record(Context context, String sourceKey, String sourceLabel, List<Item> items, File storageAnchor) {
        Receipt receipt;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(sourceKey, "sourceKey");
        Intrinsics.checkNotNullParameter(sourceLabel, "sourceLabel");
        Intrinsics.checkNotNullParameter(items, "items");
        List<Item> list = items;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        for (Item item : list) {
            String name = item.getName();
            if (StringsKt.isBlank(name)) {
                name = "unnamed_photo";
            }
            arrayList.add(new Item(name, RangesKt.coerceAtLeast(item.getSizeBytes(), 0L)));
        }
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            Item item2 = (Item) obj;
            if (item2.getSizeBytes() > 0 || (true ^ StringsKt.isBlank(item2.getName()))) {
                arrayList2.add(obj);
            }
        }
        ArrayList arrayList3 = arrayList2;
        long jCurrentTimeMillis = System.currentTimeMillis();
        long jComputePhotoLibraryBytes = computePhotoLibraryBytes(context);
        Pair<Long, Long> pairComputeStorageStats = computeStorageStats(storageAnchor == null ? defaultStorageAnchor(context) : storageAnchor);
        long jLongValue = pairComputeStorageStats.component1().longValue();
        long jLongValue2 = pairComputeStorageStats.component2().longValue();
        Iterator it = arrayList3.iterator();
        long sizeBytes = 0;
        while (it.hasNext()) {
            sizeBytes += ((Item) it.next()).getSizeBytes();
        }
        Receipt activeReceipt = getActiveReceipt(context);
        if (activeReceipt != null && Intrinsics.areEqual(activeReceipt.getSourceKey(), sourceKey) && jCurrentTimeMillis - activeReceipt.getReceivedAtMs() <= MERGE_WINDOW_MS) {
            List<String> itemNames = activeReceipt.getItemNames();
            ArrayList arrayList4 = arrayList3;
            ArrayList arrayList5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(arrayList4, 10));
            Iterator it2 = arrayList4.iterator();
            while (it2.hasNext()) {
                arrayList5.add(((Item) it2.next()).getName());
            }
            receipt = Receipt.copy$default(activeReceipt, null, null, sourceLabel, CollectionsKt.takeLast(CollectionsKt.plus((Collection) itemNames, (Iterable) arrayList5), 8), activeReceipt.getItemCount() + arrayList3.size(), activeReceipt.getTotalBytesReceived() + sizeBytes, jComputePhotoLibraryBytes, jLongValue, jLongValue2, jCurrentTimeMillis, jCurrentTimeMillis + MODAL_DURATION_MS, 3, null);
        } else {
            String string = UUID.randomUUID().toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            ArrayList arrayList6 = arrayList3;
            ArrayList arrayList7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(arrayList6, 10));
            Iterator it3 = arrayList6.iterator();
            while (it3.hasNext()) {
                arrayList7.add(((Item) it3.next()).getName());
            }
            receipt = new Receipt(string, sourceKey, sourceLabel, CollectionsKt.takeLast(arrayList7, 8), RangesKt.coerceAtLeast(arrayList3.size(), 1), sizeBytes, jComputePhotoLibraryBytes, jLongValue, jLongValue2, jCurrentTimeMillis, jCurrentTimeMillis + MODAL_DURATION_MS);
        }
        prefs(context).edit().putString(KEY_ACTIVE_RECEIPT, receipt.toJson().toString()).apply();
        notifyChanged(context);
        return receipt;
    }

    public final synchronized Receipt getActiveReceipt(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        Receipt receiptFromJson = null;
        String string = prefs(context).getString(KEY_ACTIVE_RECEIPT, null);
        if (string == null) {
            return null;
        }
        try {
            receiptFromJson = Receipt.INSTANCE.fromJson(new JSONObject(string));
        } catch (Exception unused) {
        }
        return receiptFromJson;
    }

    public final Receipt getSettingsAlertReceipt(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        Receipt activeReceipt = getActiveReceipt(context);
        if (activeReceipt == null || !(!Receipt.isModalActive$default(activeReceipt, 0L, 1, null))) {
            return null;
        }
        return activeReceipt;
    }

    public final synchronized void dismiss(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        prefs(context).edit().remove(KEY_ACTIVE_RECEIPT).apply();
        notifyChanged(context);
    }

    public static /* synthetic */ Receipt reopenModal$default(UploadReceiptStore uploadReceiptStore, Context context, long j, int i, Object obj) {
        if ((i & 2) != 0) {
            j = MERGE_WINDOW_MS;
        }
        return uploadReceiptStore.reopenModal(context, j);
    }

    public final synchronized Receipt reopenModal(Context context, long durationMs) {
        Intrinsics.checkNotNullParameter(context, "context");
        Receipt activeReceipt = getActiveReceipt(context);
        if (activeReceipt == null) {
            return null;
        }
        Receipt receiptCopy$default = Receipt.copy$default(activeReceipt, null, null, null, null, 0, 0L, 0L, 0L, 0L, 0L, System.currentTimeMillis() + durationMs, 1023, null);
        prefs(context).edit().putString(KEY_ACTIVE_RECEIPT, receiptCopy$default.toJson().toString()).apply();
        notifyChanged(context);
        return receiptCopy$default;
    }

    public final String summaryLine(Receipt receipt) {
        Intrinsics.checkNotNullParameter(receipt, "receipt");
        return receipt.getSourceLabel() + " delivered " + receipt.getItemCount() + ' ' + (receipt.getItemCount() == 1 ? "photo" : "photos");
    }

    public final String detailLine(Receipt receipt) {
        Intrinsics.checkNotNullParameter(receipt, "receipt");
        int itemCount = receipt.getItemCount();
        if (itemCount == 0) {
            return "No filenames reported";
        }
        if (itemCount == 1) {
            String str = (String) CollectionsKt.firstOrNull((List) receipt.getItemNames());
            return str == null ? "1 photo" : str;
        }
        if (itemCount == 2) {
            return CollectionsKt.joinToString$default(receipt.getItemNames(), ", ", null, null, 0, null, null, 62, null);
        }
        return CollectionsKt.joinToString$default(CollectionsKt.take(receipt.getItemNames(), 2), ", ", null, null, 0, null, null, 62, null) + " + " + (receipt.getItemCount() - 2) + " more";
    }

    public final String capacityLine(Receipt receipt) {
        Intrinsics.checkNotNullParameter(receipt, "receipt");
        return formatBytes(receipt.getTotalBytesReceived()) + " received  •  " + formatBytes(receipt.getPhotoLibraryBytes()) + " in library  •  " + formatBytes(receipt.getFreeBytes()) + " free";
    }

    public final String formatBytes(long bytes) {
        if (bytes <= 0) {
            return "0 B";
        }
        String[] strArr = {"B", "KB", "MB", "GB", "TB"};
        double d = bytes;
        int i = 0;
        while (d >= 1024.0d && i < ArraysKt.getLastIndex(strArr)) {
            d /= 1024.0d;
            i++;
        }
        String str = String.format("%." + ((d >= 10.0d || i == 0) ? 0 : 1) + "f %s", Arrays.copyOf(new Object[]{Double.valueOf(d), strArr[i]}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    private final SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, 0);
    }

    private final File defaultStorageAnchor(Context context) {
        File file = new File(Environment.getExternalStorageDirectory(), "onthe8s_photos");
        if (!file.exists() && !file.mkdirs()) {
            file = null;
        }
        if (file == null) {
            file = context.getExternalFilesDir(null);
            if (file == null) {
                file = context.getFilesDir();
            }
            Intrinsics.checkNotNull(file);
        }
        return file;
    }

    private final Pair<Long, Long> computeStorageStats(File anchor) {
        try {
            StatFs statFs = new StatFs(anchor.getAbsolutePath());
            return TuplesKt.to(Long.valueOf(statFs.getAvailableBytes()), Long.valueOf(statFs.getTotalBytes()));
        } catch (Exception unused) {
            return TuplesKt.to(0L, 0L);
        }
    }

    private final long computePhotoLibraryBytes(Context context) {
        File[] fileArrListFiles;
        File[] fileArr = new File[3];
        fileArr[0] = new File(Environment.getExternalStorageDirectory(), "onthe8s_photos");
        fileArr[1] = new File(Environment.getExternalStorageDirectory(), "frameo_files/media");
        File externalFilesDir = context.getExternalFilesDir(null);
        fileArr[2] = externalFilesDir != null ? new File(externalFilesDir, "photos") : null;
        long length = 0;
        for (File file : CollectionsKt.listOfNotNull((Object[]) fileArr)) {
            if (file.exists() && file.isDirectory() && (fileArrListFiles = file.listFiles()) != null) {
                for (File file2 : fileArrListFiles) {
                    if (file2.isFile()) {
                        length += file2.length();
                    }
                }
            }
        }
        return length;
    }

    private final void notifyChanged(Context context) {
        context.sendBroadcast(new Intent(ACTION_RECEIPT_UPDATED).setPackage(context.getPackageName()));
    }
}
