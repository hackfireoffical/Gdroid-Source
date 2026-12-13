package io.ktor.network.tls.extensions;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: SignatureAlgorithm.kt */
/* JADX INFO: loaded from: classes2.dex */
public enum SignatureAlgorithm {
    ANON((byte) 0),
    RSA((byte) 1),
    DSA((byte) 2),
    ECDSA((byte) 3),
    ED25519((byte) 7),
    ED448((byte) 8);

    private final byte code;
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
    public static final Companion Companion = new Companion(null);

    public static EnumEntries<SignatureAlgorithm> getEntries() {
        return $ENTRIES;
    }

    SignatureAlgorithm(byte b) {
        this.code = b;
    }

    public final byte getCode() {
        return this.code;
    }

    /* JADX INFO: compiled from: SignatureAlgorithm.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }

        public final SignatureAlgorithm byCode(byte b) {
            SignatureAlgorithm next;
            Iterator<SignatureAlgorithm> it = SignatureAlgorithm.getEntries().iterator();
            while (it.hasNext()) {
                next = it.next();
                if (next.getCode() == b) {
                    return next;
                }
            }
            next = null;
            return next;
        }
    }
}
