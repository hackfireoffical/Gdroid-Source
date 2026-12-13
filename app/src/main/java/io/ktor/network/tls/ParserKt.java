package io.ktor.network.tls;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.network.tls.extensions.NamedCurve;
import io.ktor.network.tls.extensions.TLSExtension;
import io.ktor.network.tls.extensions.TLSExtensionType;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteReadChannelOperationsKt;
import io.ktor.utils.io.core.BytePacketBuilderKt;
import io.ktor.utils.io.core.ByteReadPacketKt;
import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.math.BigInteger;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.spec.ECPoint;
import java.util.ArrayList;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.io.Buffer;
import kotlinx.io.Source;
import kotlinx.io.SourcesKt;
import org.bouncycastle.crypto.hpke.HPKE;

/* JADX INFO: compiled from: Parser.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class ParserKt {

    /* JADX INFO: compiled from: Parser.kt */
    public static final /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ServerKeyExchangeType.values().length];
            try {
                iArr[ServerKeyExchangeType.NamedCurve.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[ServerKeyExchangeType.ExplicitPrime.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[ServerKeyExchangeType.ExplicitChar.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.ParserKt$readShortCompatible$1, reason: invalid class name */
    /* JADX INFO: compiled from: Parser.kt */
    @DebugMetadata(c = "io.ktor.network.tls.ParserKt", f = "Parser.kt", l = {148, 149}, m = "readShortCompatible", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ParserKt.readShortCompatible(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.ParserKt$readTLSRecord$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Parser.kt */
    @DebugMetadata(c = "io.ktor.network.tls.ParserKt", f = "Parser.kt", l = {19, 20, 22, 25}, m = "readTLSRecord", v = 1)
    public static final class C00541 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public C00541(Continuation<? super C00541> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ParserKt.readTLSRecord(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.ParserKt$readTLSVersion$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Parser.kt */
    @DebugMetadata(c = "io.ktor.network.tls.ParserKt", f = "Parser.kt", l = {139}, m = "readTLSVersion", v = 1)
    public static final class C00551 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00551(Continuation<? super C00551> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ParserKt.readTLSVersion(null, this);
        }
    }

    /* JADX WARN: Code duplicated, block: B:29:0x00ae A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:30:0x00af  */
    /* JADX WARN: Code duplicated, block: B:33:0x00c2  */
    /* JADX WARN: Code duplicated, block: B:35:0x00d6 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:36:0x00d7  */
    /* JADX WARN: Code duplicated, block: B:39:0x00e0  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Instruction removed from duplicated block: B:39:0x00e0, please report this as an issue */
    public static final Object readTLSRecord(ByteReadChannel byteReadChannel, Continuation<? super TLSRecord> continuation) throws Throwable {
        C00541 c00541;
        ByteReadChannel byteReadChannel2;
        TLSRecordType.Companion companion;
        TLSRecordType tLSRecordTypeByCode;
        TLSVersion tLSVersion;
        Object shortCompatible;
        TLSRecordType tLSRecordType;
        TLSVersion tLSVersion2;
        ByteReadChannel byteReadChannel3;
        int iIntValue;
        TLSRecordType tLSRecordType2;
        if (continuation instanceof C00541) {
            c00541 = (C00541) continuation;
            int i = c00541.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00541.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00541 = new C00541(continuation);
            }
        } else {
            c00541 = new C00541(continuation);
        }
        Object tLSVersion3 = c00541.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00541.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(tLSVersion3);
            TLSRecordType.Companion companion2 = TLSRecordType.Companion;
            c00541.L$0 = byteReadChannel;
            c00541.L$1 = companion2;
            c00541.label = 1;
            Object obj = ByteReadChannelOperationsKt.readByte(byteReadChannel, c00541);
            if (obj == coroutine_suspended) {
                return coroutine_suspended;
            }
            byteReadChannel2 = byteReadChannel;
            companion = companion2;
            tLSVersion3 = obj;
        } else {
            if (i2 == 1) {
                companion = (TLSRecordType.Companion) c00541.L$1;
                byteReadChannel2 = (ByteReadChannel) c00541.L$0;
                ResultKt.throwOnFailure(tLSVersion3);
            } else if (i2 == 2) {
                tLSRecordTypeByCode = (TLSRecordType) c00541.L$1;
                byteReadChannel2 = (ByteReadChannel) c00541.L$0;
                ResultKt.throwOnFailure(tLSVersion3);
                tLSVersion = (TLSVersion) tLSVersion3;
                c00541.L$0 = byteReadChannel2;
                c00541.L$1 = tLSRecordTypeByCode;
                c00541.L$2 = tLSVersion;
                c00541.label = 3;
                shortCompatible = readShortCompatible(byteReadChannel2, c00541);
                if (shortCompatible == coroutine_suspended) {
                    return coroutine_suspended;
                }
                ByteReadChannel byteReadChannel4 = byteReadChannel2;
                tLSRecordType = tLSRecordTypeByCode;
                tLSVersion2 = tLSVersion;
                tLSVersion3 = shortCompatible;
                byteReadChannel3 = byteReadChannel4;
                iIntValue = ((Number) tLSVersion3).intValue() & 65535;
                if (iIntValue > 18432) {
                    throw new TLSException("Illegal TLS frame size: " + iIntValue, null, 2, null);
                }
                c00541.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
                c00541.L$1 = tLSRecordType;
                c00541.L$2 = tLSVersion2;
                c00541.I$0 = iIntValue;
                c00541.label = 4;
                tLSVersion3 = ByteReadChannelOperationsKt.readPacket(byteReadChannel3, iIntValue, c00541);
                if (tLSVersion3 == coroutine_suspended) {
                    return coroutine_suspended;
                }
                tLSRecordType2 = tLSRecordType;
            } else if (i2 == 3) {
                tLSVersion2 = (TLSVersion) c00541.L$2;
                tLSRecordType = (TLSRecordType) c00541.L$1;
                byteReadChannel3 = (ByteReadChannel) c00541.L$0;
                ResultKt.throwOnFailure(tLSVersion3);
                iIntValue = ((Number) tLSVersion3).intValue() & 65535;
                if (iIntValue > 18432) {
                    throw new TLSException("Illegal TLS frame size: " + iIntValue, null, 2, null);
                }
                c00541.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
                c00541.L$1 = tLSRecordType;
                c00541.L$2 = tLSVersion2;
                c00541.I$0 = iIntValue;
                c00541.label = 4;
                tLSVersion3 = ByteReadChannelOperationsKt.readPacket(byteReadChannel3, iIntValue, c00541);
                if (tLSVersion3 == coroutine_suspended) {
                    return coroutine_suspended;
                }
                tLSRecordType2 = tLSRecordType;
            } else {
                if (i2 != 4) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                tLSVersion2 = (TLSVersion) c00541.L$2;
                tLSRecordType2 = (TLSRecordType) c00541.L$1;
                ResultKt.throwOnFailure(tLSVersion3);
            }
            return new TLSRecord(tLSRecordType2, tLSVersion2, (Source) tLSVersion3);
        }
        tLSRecordTypeByCode = companion.byCode(((Number) tLSVersion3).byteValue() & 255);
        c00541.L$0 = byteReadChannel2;
        c00541.L$1 = tLSRecordTypeByCode;
        c00541.label = 2;
        tLSVersion3 = readTLSVersion(byteReadChannel2, c00541);
        if (tLSVersion3 == coroutine_suspended) {
            return coroutine_suspended;
        }
        tLSVersion = (TLSVersion) tLSVersion3;
        c00541.L$0 = byteReadChannel2;
        c00541.L$1 = tLSRecordTypeByCode;
        c00541.L$2 = tLSVersion;
        c00541.label = 3;
        shortCompatible = readShortCompatible(byteReadChannel2, c00541);
        if (shortCompatible == coroutine_suspended) {
            return coroutine_suspended;
        }
        ByteReadChannel byteReadChannel5 = byteReadChannel2;
        tLSRecordType = tLSRecordTypeByCode;
        tLSVersion2 = tLSVersion;
        tLSVersion3 = shortCompatible;
        byteReadChannel3 = byteReadChannel5;
        iIntValue = ((Number) tLSVersion3).intValue() & 65535;
        if (iIntValue > 18432) {
            throw new TLSException("Illegal TLS frame size: " + iIntValue, null, 2, null);
        }
        c00541.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
        c00541.L$1 = tLSRecordType;
        c00541.L$2 = tLSVersion2;
        c00541.I$0 = iIntValue;
        c00541.label = 4;
        tLSVersion3 = ByteReadChannelOperationsKt.readPacket(byteReadChannel3, iIntValue, c00541);
        if (tLSVersion3 == coroutine_suspended) {
            return coroutine_suspended;
        }
        tLSRecordType2 = tLSRecordType;
        return new TLSRecord(tLSRecordType2, tLSVersion2, (Source) tLSVersion3);
    }

    public static final TLSHandshake readTLSHandshake(Source source) {
        Intrinsics.checkNotNullParameter(source, "<this>");
        TLSHandshake tLSHandshake = new TLSHandshake();
        int i = source.readInt();
        tLSHandshake.setType(TLSHandshakeType.Companion.byCode(i >>> 24));
        Buffer buffer = new Buffer();
        BytePacketBuilderKt.writeFully$default(buffer, SourcesKt.readByteArray(source, i & 16777215), 0, 0, 6, null);
        tLSHandshake.setPacket(buffer);
        return tLSHandshake;
    }

    public static final TLSServerHello readTLSServerHello(Source source) throws TLSException, EOFException {
        Intrinsics.checkNotNullParameter(source, "<this>");
        TLSVersion tLSVersion = readTLSVersion(source);
        byte[] bArr = new byte[32];
        ByteReadPacketKt.readFully$default(source, bArr, 0, 0, 6, null);
        int i = source.readByte() & 255;
        if (i > 32) {
            throw new TLSException("sessionId length limit of 32 bytes exceeded: " + i + " specified", null, 2, null);
        }
        byte[] bArr2 = new byte[32];
        ByteReadPacketKt.readFully(source, bArr2, 0, i);
        short s = source.readShort();
        short s2 = (short) (source.readByte() & 255);
        if (s2 != 0) {
            throw new TLSException("Unsupported TLS compression method " + ((int) s2) + " (only null 0 compression method is supported)", null, 2, null);
        }
        if (((int) ByteReadPacketKt.getRemaining(source)) == 0) {
            return new TLSServerHello(tLSVersion, bArr, bArr2, s, s2, null, 32, null);
        }
        int i2 = source.readShort() & HPKE.aead_EXPORT_ONLY;
        if (((int) ByteReadPacketKt.getRemaining(source)) != i2) {
            throw new TLSException("Invalid extensions size: requested " + i2 + ", available " + ByteReadPacketKt.getRemaining(source), null, 2, null);
        }
        ArrayList arrayList = new ArrayList();
        while (ByteReadPacketKt.getRemaining(source) > 0) {
            int i3 = source.readShort() & HPKE.aead_EXPORT_ONLY;
            int i4 = source.readShort() & HPKE.aead_EXPORT_ONLY;
            TLSExtensionType tLSExtensionTypeByCode = TLSExtensionType.Companion.byCode(i3);
            Buffer buffer = new Buffer();
            BytePacketBuilderKt.writeFully$default(buffer, SourcesKt.readByteArray(source, i4), 0, 0, 6, null);
            Unit unit = Unit.INSTANCE;
            arrayList.add(new TLSExtension(tLSExtensionTypeByCode, i4, buffer));
        }
        return new TLSServerHello(tLSVersion, bArr, bArr2, s, s2, arrayList);
    }

    public static final NamedCurve readCurveParams(Source source) throws TLSException {
        Intrinsics.checkNotNullParameter(source, "<this>");
        int i = WhenMappings.$EnumSwitchMapping$0[ServerKeyExchangeType.Companion.byCode(source.readByte() & 255).ordinal()];
        if (i != 1) {
            if (i == 2) {
                throw new IllegalStateException("ExplicitPrime server key exchange type is not yet supported");
            }
            if (i != 3) {
                throw new NoWhenBranchMatchedException();
            }
            throw new IllegalStateException("ExplicitChar server key exchange type is not yet supported");
        }
        NamedCurve namedCurveFromCode = NamedCurve.Companion.fromCode(source.readShort());
        if (namedCurveFromCode != null) {
            return namedCurveFromCode;
        }
        throw new TLSException("Unknown EC id", null, 2, null);
    }

    public static final List<Certificate> readTLSCertificate(Source source) throws TLSException, CertificateException, EOFException {
        Intrinsics.checkNotNullParameter(source, "<this>");
        int tripleByteLength = readTripleByteLength(source);
        ArrayList arrayList = new ArrayList();
        CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
        Intrinsics.checkNotNull(certificateFactory);
        int i = 0;
        while (i < tripleByteLength) {
            int tripleByteLength2 = readTripleByteLength(source);
            if (tripleByteLength2 > tripleByteLength - i) {
                throw new TLSException("Certificate length is too big", null, 2, null);
            }
            if (tripleByteLength2 > ByteReadPacketKt.getRemaining(source)) {
                throw new TLSException("Certificate length is too big", null, 2, null);
            }
            byte[] bArr = new byte[tripleByteLength2];
            ByteReadPacketKt.readFully$default(source, bArr, 0, 0, 6, null);
            i += tripleByteLength2 + 3;
            arrayList.add(certificateFactory.generateCertificate(new ByteArrayInputStream(bArr)));
        }
        return arrayList;
    }

    public static final ECPoint readECPoint(Source source, int i) throws TLSException {
        Intrinsics.checkNotNullParameter(source, "<this>");
        int i2 = source.readByte() & 255;
        if (source.readByte() != 4) {
            throw new TLSException("Point should be uncompressed", null, 2, null);
        }
        int i3 = (i2 - 1) / 2;
        if (((i + 7) >>> 3) != i3) {
            throw new TLSException("Invalid point component length", null, 2, null);
        }
        return new ECPoint(new BigInteger(1, SourcesKt.readByteArray(source, i3)), new BigInteger(1, SourcesKt.readByteArray(source, i3)));
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object readTLSVersion(ByteReadChannel byteReadChannel, Continuation<? super TLSVersion> continuation) throws Throwable {
        C00551 c00551;
        TLSVersion.Companion companion;
        if (continuation instanceof C00551) {
            c00551 = (C00551) continuation;
            int i = c00551.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00551.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00551 = new C00551(continuation);
            }
        } else {
            c00551 = new C00551(continuation);
        }
        Object obj = c00551.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00551.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            TLSVersion.Companion companion2 = TLSVersion.Companion;
            c00551.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
            c00551.L$1 = companion2;
            c00551.label = 1;
            Object shortCompatible = readShortCompatible(byteReadChannel, c00551);
            if (shortCompatible == coroutine_suspended) {
                return coroutine_suspended;
            }
            obj = shortCompatible;
            companion = companion2;
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            companion = (TLSVersion.Companion) c00551.L$1;
            ResultKt.throwOnFailure(obj);
        }
        return companion.byCode(((Number) obj).intValue() & 65535);
    }

    public static final TLSVersion readTLSVersion(Source source) {
        return TLSVersion.Companion.byCode(source.readShort() & HPKE.aead_EXPORT_ONLY);
    }

    public static final int readTripleByteLength(Source source) {
        Intrinsics.checkNotNullParameter(source, "<this>");
        return (source.readShort() & HPKE.aead_EXPORT_ONLY) | ((source.readByte() & 255) << 16);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object readShortCompatible(ByteReadChannel byteReadChannel, Continuation<? super Integer> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        int i;
        if (continuation instanceof AnonymousClass1) {
            anonymousClass1 = (AnonymousClass1) continuation;
            int i2 = anonymousClass1.label;
            if ((i2 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                anonymousClass1.label = i2 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                anonymousClass1 = new AnonymousClass1(continuation);
            }
        } else {
            anonymousClass1 = new AnonymousClass1(continuation);
        }
        Object obj = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i3 = anonymousClass1.label;
        if (i3 == 0) {
            ResultKt.throwOnFailure(obj);
            anonymousClass1.L$0 = byteReadChannel;
            anonymousClass1.label = 1;
            obj = ByteReadChannelOperationsKt.readByte(byteReadChannel, anonymousClass1);
            if (obj == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i3 == 1) {
                byteReadChannel = (ByteReadChannel) anonymousClass1.L$0;
                ResultKt.throwOnFailure(obj);
            } else {
                if (i3 != 2) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                i = anonymousClass1.I$0;
                ResultKt.throwOnFailure(obj);
            }
            return Boxing.boxInt((i << 8) + (((Number) obj).byteValue() & 255));
        }
        int iByteValue = ((Number) obj).byteValue() & 255;
        anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
        anonymousClass1.I$0 = iByteValue;
        anonymousClass1.label = 2;
        Object obj2 = ByteReadChannelOperationsKt.readByte(byteReadChannel, anonymousClass1);
        if (obj2 == coroutine_suspended) {
            return coroutine_suspended;
        }
        obj = obj2;
        i = iByteValue;
        return Boxing.boxInt((i << 8) + (((Number) obj).byteValue() & 255));
    }
}
