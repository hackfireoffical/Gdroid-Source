package io.ktor.utils.io;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt__CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: LineEndingMode.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class LineEndingMode {
    public static final int Any;
    public static final int CR;
    public static final int CRLF;
    public static final Companion Companion = new Companion(null);
    public static final int LF;
    public static final List<LineEndingMode> values;
    public final int mode;

    /* JADX INFO: renamed from: box-impl, reason: not valid java name */
    public static final /* synthetic */ LineEndingMode m8314boximpl(int i) {
        return new LineEndingMode(i);
    }

    /* JADX INFO: renamed from: constructor-impl, reason: not valid java name */
    public static int m8315constructorimpl(int i) {
        return i;
    }

    /* JADX INFO: renamed from: contains-lTjpP64, reason: not valid java name */
    public static final boolean m8316containslTjpP64(int i, int i2) {
        return (i2 | i) == i;
    }

    /* JADX INFO: renamed from: equals-impl, reason: not valid java name */
    public static boolean m8317equalsimpl(int i, Object obj) {
        return (obj instanceof LineEndingMode) && i == ((LineEndingMode) obj).m8322unboximpl();
    }

    /* JADX INFO: renamed from: equals-impl0, reason: not valid java name */
    public static final boolean m8318equalsimpl0(int i, int i2) {
        return i == i2;
    }

    /* JADX INFO: renamed from: hashCode-impl, reason: not valid java name */
    public static int m8319hashCodeimpl(int i) {
        return Integer.hashCode(i);
    }

    public boolean equals(Object obj) {
        return m8317equalsimpl(this.mode, obj);
    }

    public int hashCode() {
        return m8319hashCodeimpl(this.mode);
    }

    /* JADX INFO: renamed from: unbox-impl, reason: not valid java name */
    public final /* synthetic */ int m8322unboximpl() {
        return this.mode;
    }

    public /* synthetic */ LineEndingMode(int i) {
        this.mode = i;
    }

    /* JADX INFO: renamed from: plus-1Ter-O4, reason: not valid java name */
    public static final int m8320plus1TerO4(int i, int i2) {
        return m8315constructorimpl(i | i2);
    }

    public String toString() {
        return m8321toStringimpl(this.mode);
    }

    /* JADX INFO: renamed from: toString-impl, reason: not valid java name */
    public static String m8321toStringimpl(int i) {
        if (m8318equalsimpl0(i, CR)) {
            return "CR";
        }
        if (m8318equalsimpl0(i, LF)) {
            return "LF";
        }
        if (m8318equalsimpl0(i, CRLF)) {
            return "CRLF";
        }
        List<LineEndingMode> list = values;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            if (m8316containslTjpP64(i, ((LineEndingMode) obj).m8322unboximpl())) {
                arrayList.add(obj);
            }
        }
        return arrayList.toString();
    }

    /* JADX INFO: compiled from: LineEndingMode.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }

        /* JADX INFO: renamed from: getCR-f0jXZW8, reason: not valid java name */
        public final int m8323getCRf0jXZW8() {
            return LineEndingMode.CR;
        }

        /* JADX INFO: renamed from: getLF-f0jXZW8, reason: not valid java name */
        public final int m8325getLFf0jXZW8() {
            return LineEndingMode.LF;
        }

        /* JADX INFO: renamed from: getCRLF-f0jXZW8, reason: not valid java name */
        public final int m8324getCRLFf0jXZW8() {
            return LineEndingMode.CRLF;
        }
    }

    static {
        int iM8315constructorimpl = m8315constructorimpl(1);
        CR = iM8315constructorimpl;
        int iM8315constructorimpl2 = m8315constructorimpl(2);
        LF = iM8315constructorimpl2;
        int iM8315constructorimpl3 = m8315constructorimpl(4);
        CRLF = iM8315constructorimpl3;
        Any = m8315constructorimpl(7);
        values = CollectionsKt__CollectionsKt.listOf((Object[]) new LineEndingMode[]{m8314boximpl(iM8315constructorimpl), m8314boximpl(iM8315constructorimpl2), m8314boximpl(iM8315constructorimpl3)});
    }
}
