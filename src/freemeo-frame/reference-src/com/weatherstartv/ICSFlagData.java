package com.weatherstartv;

import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AtmosphericOpticsSuite.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B+\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007¢\u0006\u0002\u0010\bJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007HÆ\u0003J7\u0010\u0013\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007HÆ\u0001J\u0013\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001J\t\u0010\u0019\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\n¨\u0006\u001a"}, d2 = {"Lcom/weatherstartv/ICSFlagData;", "", "code", "", "name", "description", "colorsHex", "", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V", "getCode", "()Ljava/lang/String;", "getColorsHex", "()Ljava/util/List;", "getDescription", "getName", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class ICSFlagData {
    private final String code;
    private final List<String> colorsHex;
    private final String description;
    private final String name;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ ICSFlagData copy$default(ICSFlagData iCSFlagData, String str, String str2, String str3, List list, int i, Object obj) {
        if ((i & 1) != 0) {
            str = iCSFlagData.code;
        }
        if ((i & 2) != 0) {
            str2 = iCSFlagData.name;
        }
        if ((i & 4) != 0) {
            str3 = iCSFlagData.description;
        }
        if ((i & 8) != 0) {
            list = iCSFlagData.colorsHex;
        }
        return iCSFlagData.copy(str, str2, str3, list);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getCode() {
        return this.code;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getDescription() {
        return this.description;
    }

    public final List<String> component4() {
        return this.colorsHex;
    }

    public final ICSFlagData copy(String code, String name, String description, List<String> colorsHex) {
        Intrinsics.checkNotNullParameter(code, "code");
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(description, "description");
        Intrinsics.checkNotNullParameter(colorsHex, "colorsHex");
        return new ICSFlagData(code, name, description, colorsHex);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ICSFlagData)) {
            return false;
        }
        ICSFlagData iCSFlagData = (ICSFlagData) other;
        return Intrinsics.areEqual(this.code, iCSFlagData.code) && Intrinsics.areEqual(this.name, iCSFlagData.name) && Intrinsics.areEqual(this.description, iCSFlagData.description) && Intrinsics.areEqual(this.colorsHex, iCSFlagData.colorsHex);
    }

    public final String getCode() {
        return this.code;
    }

    public final List<String> getColorsHex() {
        return this.colorsHex;
    }

    public final String getDescription() {
        return this.description;
    }

    public final String getName() {
        return this.name;
    }

    public int hashCode() {
        return (((((this.code.hashCode() * 31) + this.name.hashCode()) * 31) + this.description.hashCode()) * 31) + this.colorsHex.hashCode();
    }

    public String toString() {
        return "ICSFlagData(code=" + this.code + ", name=" + this.name + ", description=" + this.description + ", colorsHex=" + this.colorsHex + ')';
    }

    public ICSFlagData(String code, String name, String description, List<String> colorsHex) {
        Intrinsics.checkNotNullParameter(code, "code");
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(description, "description");
        Intrinsics.checkNotNullParameter(colorsHex, "colorsHex");
        this.code = code;
        this.name = name;
        this.description = description;
        this.colorsHex = colorsHex;
    }
}
