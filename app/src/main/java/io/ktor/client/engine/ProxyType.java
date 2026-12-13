package io.ktor.client.engine;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: ProxyConfig.kt */
/* JADX INFO: loaded from: classes2.dex */
public enum ProxyType {
    SOCKS,
    HTTP,
    UNKNOWN;

    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

    public static EnumEntries<ProxyType> getEntries() {
        return $ENTRIES;
    }
}
