package io.ktor.network.tls.extensions;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.bouncycastle.asn1.BERTags;
import org.bouncycastle.pqc.crypto.crystals.kyber.KyberEngine;

/* JADX INFO: compiled from: NamedCurves.kt */
/* JADX INFO: loaded from: classes2.dex */
public enum NamedCurve {
    sect163k1(1, 163),
    sect163r1(2, 163),
    sect163r2(3, 163),
    sect193r1(4, 193),
    sect193r2(5, 193),
    sect233k1(6, 233),
    sect233r1(7, 233),
    sect239k1(8, 239),
    sect283k1(9, 283),
    sect283r1(10, 283),
    sect409k1(11, 409),
    sect409r1(12, 409),
    sect571k1(13, 571),
    sect571r1(14, 571),
    secp160k1(15, 160),
    secp160r1(16, 160),
    secp160r2(17, 160),
    secp192k1(18, BERTags.PRIVATE),
    secp192r1(19, BERTags.PRIVATE),
    secp224k1(20, BERTags.FLAGS),
    secp224r1(21, BERTags.FLAGS),
    secp256k1(22, 256),
    secp256r1(23, 256),
    secp384r1(24, KyberEngine.KyberPolyBytes),
    secp521r1(25, 521);

    private final short code;
    private final int fieldSize;
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
    public static final Companion Companion = new Companion(null);

    public static EnumEntries<NamedCurve> getEntries() {
        return $ENTRIES;
    }

    NamedCurve(short s, int i) {
        this.code = s;
        this.fieldSize = i;
    }

    public final short getCode() {
        return this.code;
    }

    public final int getFieldSize() {
        return this.fieldSize;
    }

    /* JADX INFO: compiled from: NamedCurves.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }

        public final NamedCurve fromCode(short s) {
            NamedCurve next;
            Iterator<NamedCurve> it = NamedCurve.getEntries().iterator();
            while (it.hasNext()) {
                next = it.next();
                if (next.getCode() == s) {
                    return next;
                }
            }
            next = null;
            return next;
        }
    }
}
