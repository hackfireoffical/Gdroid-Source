package io.ktor.network.tls;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: TLSHandshakeType.kt */
/* JADX INFO: loaded from: classes2.dex */
public enum ServerKeyExchangeType {
    ExplicitPrime(1),
    ExplicitChar(2),
    NamedCurve(3);

    private static final ServerKeyExchangeType[] byCode;
    private final int code;
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
    public static final Companion Companion = new Companion(null);

    public static EnumEntries<ServerKeyExchangeType> getEntries() {
        return $ENTRIES;
    }

    ServerKeyExchangeType(int i) {
        this.code = i;
    }

    public final int getCode() {
        return this.code;
    }

    static {
        ServerKeyExchangeType next;
        ServerKeyExchangeType[] serverKeyExchangeTypeArr = new ServerKeyExchangeType[256];
        for (int i = 0; i < 256; i++) {
            Iterator<ServerKeyExchangeType> it = getEntries().iterator();
            do {
                if (!it.hasNext()) {
                    next = null;
                    break;
                }
                next = it.next();
            } while (next.code != i);
            serverKeyExchangeTypeArr[i] = next;
        }
        byCode = serverKeyExchangeTypeArr;
    }

    /* JADX INFO: compiled from: TLSHandshakeType.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }

        public final ServerKeyExchangeType byCode(int i) {
            ServerKeyExchangeType serverKeyExchangeType = (i < 0 || i >= 256) ? null : ServerKeyExchangeType.byCode[i];
            if (serverKeyExchangeType != null) {
                return serverKeyExchangeType;
            }
            throw new IllegalArgumentException("Invalid TLS ServerKeyExchange type code: " + i);
        }
    }
}
