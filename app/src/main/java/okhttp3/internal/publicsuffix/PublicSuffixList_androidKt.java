package okhttp3.internal.publicsuffix;

import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PublicSuffixList.android.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class PublicSuffixList_androidKt {
    public static final PublicSuffixList getDefault(PublicSuffixList.Companion companion) {
        Intrinsics.checkNotNullParameter(companion, "<this>");
        return new AssetPublicSuffixList(null, 1, null);
    }
}
