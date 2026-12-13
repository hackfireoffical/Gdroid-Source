package io.ktor.network.tls;

import java.util.List;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: TLSVersion.kt */
/* JADX INFO: loaded from: classes2.dex */
public enum TLSVersion {
    SSL3(768),
    TLS10(769),
    TLS11(770),
    TLS12(771);

    private final int code;
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
    public static final Companion Companion = new Companion(null);
    private static final List<TLSVersion> byOrdinal = getEntries();

    public static EnumEntries<TLSVersion> getEntries() {
        return $ENTRIES;
    }

    TLSVersion(int i) {
        this.code = i;
    }

    public final int getCode() {
        return this.code;
    }

    /* JADX INFO: compiled from: TLSVersion.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }

        public final TLSVersion byCode(int i) {
            if (768 <= i && i < 772) {
                return (TLSVersion) TLSVersion.byOrdinal.get(i - 768);
            }
            throw new IllegalArgumentException("Invalid TLS version code " + i);
        }
    }
}
