package kotlinx.coroutines.internal;

import kotlin.Result;
import kotlin.ResultKt;

/* JADX INFO: compiled from: FastServiceLoader.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class FastServiceLoaderKt {
    public static final boolean ANDROID_DETECTED;

    static {
        Object objM8326constructorimpl;
        try {
            Result.Companion companion = Result.Companion;
            objM8326constructorimpl = Result.m8326constructorimpl(Class.forName("android.os.Build"));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            objM8326constructorimpl = Result.m8326constructorimpl(ResultKt.createFailure(th));
        }
        ANDROID_DETECTED = Result.m8329isSuccessimpl(objM8326constructorimpl);
    }

    public static final boolean getANDROID_DETECTED() {
        return ANDROID_DETECTED;
    }
}
