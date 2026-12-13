package io.ktor.network.tls.extensions;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: PointFormat.kt */
/* JADX INFO: loaded from: classes2.dex */
public enum PointFormat {
    UNCOMPRESSED((byte) 0),
    ANSIX962_COMPRESSED_PRIME((byte) 1),
    ANSIX962_COMPRESSED_CHAR2((byte) 2);

    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
    private final byte code;

    public static EnumEntries<PointFormat> getEntries() {
        return $ENTRIES;
    }

    PointFormat(byte b) {
        this.code = b;
    }

    public final byte getCode() {
        return this.code;
    }
}
