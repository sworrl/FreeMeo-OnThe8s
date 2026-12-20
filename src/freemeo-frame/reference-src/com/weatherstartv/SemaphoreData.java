package com.weatherstartv;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AtmosphericOpticsSuite.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006¢\u0006\u0002\u0010\bJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0006HÆ\u0003J1\u0010\u0013\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u0006HÆ\u0001J\u0013\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001J\t\u0010\u0019\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\nR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\f¨\u0006\u001a"}, d2 = {"Lcom/weatherstartv/SemaphoreData;", "", "symbol", "", "meaning", "leftAngle", "", "rightAngle", "(Ljava/lang/String;Ljava/lang/String;DD)V", "getLeftAngle", "()D", "getMeaning", "()Ljava/lang/String;", "getRightAngle", "getSymbol", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SemaphoreData {
    private final double leftAngle;
    private final String meaning;
    private final double rightAngle;
    private final String symbol;

    public static /* synthetic */ SemaphoreData copy$default(SemaphoreData semaphoreData, String str, String str2, double d, double d2, int i, Object obj) {
        if ((i & 1) != 0) {
            str = semaphoreData.symbol;
        }
        if ((i & 2) != 0) {
            str2 = semaphoreData.meaning;
        }
        String str3 = str2;
        if ((i & 4) != 0) {
            d = semaphoreData.leftAngle;
        }
        double d3 = d;
        if ((i & 8) != 0) {
            d2 = semaphoreData.rightAngle;
        }
        return semaphoreData.copy(str, str3, d3, d2);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getSymbol() {
        return this.symbol;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getMeaning() {
        return this.meaning;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final double getLeftAngle() {
        return this.leftAngle;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final double getRightAngle() {
        return this.rightAngle;
    }

    public final SemaphoreData copy(String symbol, String meaning, double leftAngle, double rightAngle) {
        Intrinsics.checkNotNullParameter(symbol, "symbol");
        Intrinsics.checkNotNullParameter(meaning, "meaning");
        return new SemaphoreData(symbol, meaning, leftAngle, rightAngle);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SemaphoreData)) {
            return false;
        }
        SemaphoreData semaphoreData = (SemaphoreData) other;
        return Intrinsics.areEqual(this.symbol, semaphoreData.symbol) && Intrinsics.areEqual(this.meaning, semaphoreData.meaning) && Double.compare(this.leftAngle, semaphoreData.leftAngle) == 0 && Double.compare(this.rightAngle, semaphoreData.rightAngle) == 0;
    }

    public final double getLeftAngle() {
        return this.leftAngle;
    }

    public final String getMeaning() {
        return this.meaning;
    }

    public final double getRightAngle() {
        return this.rightAngle;
    }

    public final String getSymbol() {
        return this.symbol;
    }

    public int hashCode() {
        return (((((this.symbol.hashCode() * 31) + this.meaning.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.leftAngle)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.rightAngle);
    }

    public String toString() {
        return "SemaphoreData(symbol=" + this.symbol + ", meaning=" + this.meaning + ", leftAngle=" + this.leftAngle + ", rightAngle=" + this.rightAngle + ')';
    }

    public SemaphoreData(String symbol, String meaning, double d, double d2) {
        Intrinsics.checkNotNullParameter(symbol, "symbol");
        Intrinsics.checkNotNullParameter(meaning, "meaning");
        this.symbol = symbol;
        this.meaning = meaning;
        this.leftAngle = d;
        this.rightAngle = d2;
    }
}
