package io.ktor.network.tls;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.network.tls.cipher.TLSCipher;
import io.ktor.network.tls.extensions.HashAndSign;
import io.ktor.network.tls.extensions.SignatureAlgorithm;
import io.ktor.network.tls.extensions.SignatureAlgorithmKt;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteWriteChannel;
import io.ktor.utils.io.core.BytePacketBuilderKt;
import io.ktor.utils.io.core.ByteReadPacketKt;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import javax.crypto.KeyAgreement;
import javax.crypto.spec.SecretKeySpec;
import javax.security.auth.x500.X500Principal;
import kotlin.Lazy;
import kotlin.LazyKt__LazyJVMKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt___ArraysJvmKt;
import kotlin.collections.ArraysKt___ArraysKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt__IndentKt;
import kotlin.text.StringsKt__StringsJVMKt;
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import kotlinx.coroutines.CompletableJob;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt__JobKt;
import kotlinx.coroutines.channels.ActorKt;
import kotlinx.coroutines.channels.ProduceKt;
import kotlinx.coroutines.channels.ReceiveChannel;
import kotlinx.coroutines.channels.SendChannel;
import kotlinx.io.Buffer;
import kotlinx.io.Sink;
import kotlinx.io.Source;
import kotlinx.io.SourcesKt;
import org.bouncycastle.asn1.BERTags;

/* JADX INFO: compiled from: TLSClientHandshake.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class TLSClientHandshake implements CoroutineScope {
    public final Lazy cipher$delegate;
    public final byte[] clientSeed;
    public final CompletableJob closeTask;
    public final TLSConfig config;
    public final CoroutineContext coroutineContext;
    public final Sink digest;
    public final ReceiveChannel<TLSHandshake> handshakes;
    public final ReceiveChannel<TLSRecord> input;
    public final Lazy keyMaterial$delegate;
    private volatile SecretKeySpec masterSecret;
    public final SendChannel<TLSRecord> output;
    private volatile TLSServerHello serverHello;
    public boolean useCipher;

    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    public static final /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;

        static {
            int[] iArr = new int[SecretExchangeType.values().length];
            try {
                iArr[SecretExchangeType.ECDHE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[SecretExchangeType.RSA.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[TLSHandshakeType.values().length];
            try {
                iArr2[TLSHandshakeType.Certificate.ordinal()] = 1;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr2[TLSHandshakeType.CertificateRequest.ordinal()] = 2;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr2[TLSHandshakeType.ServerKeyExchange.ordinal()] = 3;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr2[TLSHandshakeType.ServerDone.ordinal()] = 4;
            } catch (NoSuchFieldError unused6) {
            }
            $EnumSwitchMapping$1 = iArr2;
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientHandshake$handleCertificatesAndKeys$1, reason: invalid class name */
    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientHandshake", f = "TLSClientHandshake.kt", l = {240, 307}, m = "handleCertificatesAndKeys", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientHandshake.this.handleCertificatesAndKeys(this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientHandshake$handleServerDone$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientHandshake", f = "TLSClientHandshake.kt", l = {327, 331, 345, 347, 348}, m = "handleServerDone", v = 1)
    public static final class C00561 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public Object L$6;
        public int label;
        public /* synthetic */ Object result;

        public C00561(Continuation<? super C00561> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientHandshake.this.handleServerDone(null, null, null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientHandshake$negotiate$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientHandshake", f = "TLSClientHandshake.kt", l = {177, 178, 181, 182}, m = "negotiate", v = 1)
    public static final class C00571 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public C00571(Continuation<? super C00571> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientHandshake.this.negotiate(this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientHandshake$receiveServerFinished$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientHandshake", f = "TLSClientHandshake.kt", l = {460}, m = "receiveServerFinished", v = 1)
    public static final class C00581 extends ContinuationImpl {
        public int label;
        public /* synthetic */ Object result;

        public C00581(Continuation<? super C00581> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientHandshake.this.receiveServerFinished(this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientHandshake$receiveServerHello$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientHandshake", f = "TLSClientHandshake.kt", l = {BERTags.FLAGS}, m = "receiveServerHello", v = 1)
    public static final class C00591 extends ContinuationImpl {
        public int label;
        public /* synthetic */ Object result;

        public C00591(Continuation<? super C00591> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientHandshake.this.receiveServerHello(this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientHandshake$sendChangeCipherSpec$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientHandshake", f = "TLSClientHandshake.kt", l = {444}, m = "sendChangeCipherSpec", v = 1)
    public static final class C00601 extends ContinuationImpl {
        public Object L$0;
        public int label;
        public /* synthetic */ Object result;

        public C00601(Continuation<? super C00601> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientHandshake.this.sendChangeCipherSpec(this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientHandshake$sendClientCertificate$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientHandshake", f = "TLSClientHandshake.kt", l = {411}, m = "sendClientCertificate", v = 1)
    public static final class C00611 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00611(Continuation<? super C00611> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientHandshake.this.sendClientCertificate(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientHandshake$sendHandshakeRecord$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TLSClientHandshake.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientHandshake", f = "TLSClientHandshake.kt", l = {494}, m = "sendHandshakeRecord", v = 1)
    public static final class C00621 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public int label;
        public /* synthetic */ Object result;

        public C00621(Continuation<? super C00621> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientHandshake.this.sendHandshakeRecord(null, null, this);
        }
    }

    public TLSClientHandshake(ByteReadChannel rawInput, final ByteWriteChannel rawOutput, TLSConfig config, CoroutineContext coroutineContext, CompletableJob closeTask) {
        Intrinsics.checkNotNullParameter(rawInput, "rawInput");
        Intrinsics.checkNotNullParameter(rawOutput, "rawOutput");
        Intrinsics.checkNotNullParameter(config, "config");
        Intrinsics.checkNotNullParameter(coroutineContext, "coroutineContext");
        Intrinsics.checkNotNullParameter(closeTask, "closeTask");
        this.config = config;
        this.coroutineContext = coroutineContext;
        this.closeTask = closeTask;
        this.digest = UtilsKt.Digest();
        this.clientSeed = TLSClientHandshakeKt.generateClientSeed(config.getRandom());
        this.keyMaterial$delegate = LazyKt__LazyJVMKt.lazy(new Function0() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda2
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return TLSClientHandshake.keyMaterial_delegate$lambda$0(this.f$0);
            }
        });
        this.cipher$delegate = LazyKt__LazyJVMKt.lazy(new Function0() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda3
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return TLSClientHandshake.cipher_delegate$lambda$0(this.f$0);
            }
        });
        this.input = ProduceKt.produce$default(this, new CoroutineName("cio-tls-parser"), 0, new TLSClientHandshake$input$1(rawInput, this, null), 2, null);
        SendChannel<TLSRecord> sendChannelActor$default = ActorKt.actor$default(this, new CoroutineName("cio-tls-encoder"), 0, null, null, new TLSClientHandshake$output$1(this, rawOutput, null), 14, null);
        sendChannelActor$default.invokeOnClose(new Function1() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda4
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return TLSClientHandshake.output$lambda$0$0(this.f$0, rawOutput, (Throwable) obj);
            }
        });
        this.output = sendChannelActor$default;
        this.handshakes = ProduceKt.produce$default(this, new CoroutineName("cio-tls-handshake"), 0, new TLSClientHandshake$handshakes$1(this, null), 2, null);
    }

    @Override // kotlinx.coroutines.CoroutineScope
    public CoroutineContext getCoroutineContext() {
        return this.coroutineContext;
    }

    public /* synthetic */ TLSClientHandshake(ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, TLSConfig tLSConfig, CoroutineContext coroutineContext, CompletableJob completableJob, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(byteReadChannel, byteWriteChannel, tLSConfig, coroutineContext, (i & 16) != 0 ? JobKt__JobKt.Job$default(null, 1, null) : completableJob);
    }

    public final byte[] getKeyMaterial() {
        return (byte[]) this.keyMaterial$delegate.getValue();
    }

    public static final byte[] keyMaterial_delegate$lambda$0(TLSClientHandshake tLSClientHandshake) {
        TLSServerHello tLSServerHello = tLSClientHandshake.serverHello;
        TLSServerHello tLSServerHello2 = null;
        if (tLSServerHello == null) {
            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
            tLSServerHello = null;
        }
        CipherSuite cipherSuite = tLSServerHello.getCipherSuite();
        SecretKeySpec secretKeySpec = tLSClientHandshake.masterSecret;
        if (secretKeySpec == null) {
            Intrinsics.throwUninitializedPropertyAccessException("masterSecret");
            secretKeySpec = null;
        }
        TLSServerHello tLSServerHello3 = tLSClientHandshake.serverHello;
        if (tLSServerHello3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
        } else {
            tLSServerHello2 = tLSServerHello3;
        }
        return KeysKt.keyMaterial(secretKeySpec, ArraysKt___ArraysJvmKt.plus(tLSServerHello2.getServerSeed(), tLSClientHandshake.clientSeed), cipherSuite.getKeyStrengthInBytes(), cipherSuite.getMacStrengthInBytes(), cipherSuite.getFixedIvLength());
    }

    public final TLSCipher getCipher() {
        return (TLSCipher) this.cipher$delegate.getValue();
    }

    public static final TLSCipher cipher_delegate$lambda$0(TLSClientHandshake tLSClientHandshake) {
        TLSCipher.Companion companion = TLSCipher.Companion;
        TLSServerHello tLSServerHello = tLSClientHandshake.serverHello;
        if (tLSServerHello == null) {
            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
            tLSServerHello = null;
        }
        return companion.fromSuite(tLSServerHello.getCipherSuite(), tLSClientHandshake.getKeyMaterial());
    }

    public final ReceiveChannel<TLSRecord> getInput() {
        return this.input;
    }

    public final boolean getUseCipher() {
        return this.useCipher;
    }

    public final void setUseCipher(boolean z) {
        this.useCipher = z;
    }

    public final SendChannel<TLSRecord> getOutput() {
        return this.output;
    }

    public static final Unit output$lambda$0$0(TLSClientHandshake tLSClientHandshake, ByteWriteChannel byteWriteChannel, Throwable th) {
        BuildersKt__Builders_commonKt.launch$default(tLSClientHandshake, new CoroutineName("cio-tls-closer"), null, new TLSClientHandshake$output$2$1$1(tLSClientHandshake, byteWriteChannel, null), 2, null);
        return Unit.INSTANCE;
    }

    public final Job close() {
        ReceiveChannel.DefaultImpls.cancel$default(this.input, null, 1, null);
        SendChannel.DefaultImpls.close$default(this.output, null, 1, null);
        return this.closeTask;
    }

    /* JADX WARN: Code duplicated, block: B:45:0x00c2 A[Catch: all -> 0x006c, TryCatch #2 {all -> 0x006c, blocks: (B:27:0x0068, B:43:0x00ba, B:45:0x00c2, B:46:0x00c8, B:32:0x007a), top: B:67:0x0025 }] */
    /* JADX WARN: Code duplicated, block: B:48:0x00df A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:49:0x00e0  */
    /* JADX WARN: Code duplicated, block: B:52:0x00f4 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:53:0x00f5  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object negotiate(Continuation<? super Unit> continuation) throws Exception {
        C00571 c00571;
        Digest digest;
        Digest digestM8293boximpl;
        Sink sink;
        int i;
        Digest digest2;
        TLSClientHandshake tLSClientHandshake;
        TLSServerHello tLSServerHello;
        Sink sink2;
        Digest digest3;
        if (continuation instanceof C00571) {
            c00571 = (C00571) continuation;
            int i2 = c00571.label;
            if ((i2 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00571.label = i2 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00571 = new C00571(continuation);
            }
        } else {
            c00571 = new C00571(continuation);
        }
        Object obj = c00571.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i3 = c00571.label;
        try {
            if (i3 == 0) {
                ResultKt.throwOnFailure(obj);
                digestM8293boximpl = Digest.m8293boximpl(this.digest);
                try {
                    Sink sinkM8301unboximpl = digestM8293boximpl.m8301unboximpl();
                    c00571.L$0 = digestM8293boximpl;
                    c00571.L$1 = SpillingKt.nullOutSpilledVariable(sinkM8301unboximpl);
                    c00571.I$0 = 0;
                    c00571.label = 1;
                    if (sendClientHello(c00571) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    sink = sinkM8301unboximpl;
                    i = 0;
                } catch (Throwable th) {
                    digest = digestM8293boximpl;
                    th = th;
                    throw th;
                }
            } else {
                if (i3 != 1) {
                    if (i3 == 2) {
                        i = c00571.I$0;
                        tLSClientHandshake = (TLSClientHandshake) c00571.L$2;
                        sink = (Sink) c00571.L$1;
                        digest2 = (Digest) c00571.L$0;
                        ResultKt.throwOnFailure(obj);
                        tLSClientHandshake.serverHello = (TLSServerHello) obj;
                        tLSServerHello = this.serverHello;
                        if (tLSServerHello == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
                            tLSServerHello = null;
                        }
                        verifyHello(tLSServerHello);
                        c00571.L$0 = digest2;
                        c00571.L$1 = SpillingKt.nullOutSpilledVariable(sink);
                        c00571.L$2 = null;
                        c00571.I$0 = i;
                        c00571.label = 3;
                        if (handleCertificatesAndKeys(c00571) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        sink2 = sink;
                        digest3 = digest2;
                        c00571.L$0 = digest3;
                        c00571.L$1 = SpillingKt.nullOutSpilledVariable(sink2);
                        c00571.I$0 = i;
                        c00571.label = 4;
                        if (receiveServerFinished(c00571) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        digest = digest3;
                        Unit unit = Unit.INSTANCE;
                        AutoCloseableKt.closeFinally(digest, null);
                        return Unit.INSTANCE;
                    }
                    if (i3 != 3) {
                        if (i3 != 4) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        digest = (Digest) c00571.L$0;
                        try {
                            ResultKt.throwOnFailure(obj);
                            Unit unit2 = Unit.INSTANCE;
                            AutoCloseableKt.closeFinally(digest, null);
                            return Unit.INSTANCE;
                        } catch (Throwable th2) {
                            th = th2;
                            try {
                                throw th;
                            } catch (Throwable th3) {
                                AutoCloseableKt.closeFinally(digest, th);
                                throw th3;
                            }
                        }
                    }
                    i = c00571.I$0;
                    sink2 = (Sink) c00571.L$1;
                    digest3 = (Digest) c00571.L$0;
                    try {
                        ResultKt.throwOnFailure(obj);
                        c00571.L$0 = digest3;
                        c00571.L$1 = SpillingKt.nullOutSpilledVariable(sink2);
                        c00571.I$0 = i;
                        c00571.label = 4;
                        if (receiveServerFinished(c00571) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        digest = digest3;
                        Unit unit3 = Unit.INSTANCE;
                        AutoCloseableKt.closeFinally(digest, null);
                        return Unit.INSTANCE;
                    } catch (Throwable th4) {
                        th = th4;
                        digest = digest3;
                        throw th;
                    }
                }
                i = c00571.I$0;
                sink = (Sink) c00571.L$1;
                Digest digest4 = (Digest) c00571.L$0;
                ResultKt.throwOnFailure(obj);
                digestM8293boximpl = digest4;
            }
            c00571.L$0 = digestM8293boximpl;
            c00571.L$1 = SpillingKt.nullOutSpilledVariable(sink);
            c00571.L$2 = this;
            c00571.I$0 = i;
            c00571.label = 2;
            Object objReceiveServerHello = receiveServerHello(c00571);
            if (objReceiveServerHello == coroutine_suspended) {
                return coroutine_suspended;
            }
            digest2 = digestM8293boximpl;
            obj = objReceiveServerHello;
            tLSClientHandshake = this;
            tLSClientHandshake.serverHello = (TLSServerHello) obj;
            tLSServerHello = this.serverHello;
            if (tLSServerHello == null) {
                Intrinsics.throwUninitializedPropertyAccessException("serverHello");
                tLSServerHello = null;
            }
            verifyHello(tLSServerHello);
            c00571.L$0 = digest2;
            c00571.L$1 = SpillingKt.nullOutSpilledVariable(sink);
            c00571.L$2 = null;
            c00571.I$0 = i;
            c00571.label = 3;
            if (handleCertificatesAndKeys(c00571) == coroutine_suspended) {
                return coroutine_suspended;
            }
            sink2 = sink;
            digest3 = digest2;
            c00571.L$0 = digest3;
            c00571.L$1 = SpillingKt.nullOutSpilledVariable(sink2);
            c00571.I$0 = i;
            c00571.label = 4;
            if (receiveServerFinished(c00571) == coroutine_suspended) {
                return coroutine_suspended;
            }
            digest = digest3;
            Unit unit4 = Unit.INSTANCE;
            AutoCloseableKt.closeFinally(digest, null);
            return Unit.INSTANCE;
        } catch (Throwable th5) {
            th = th5;
            digest = digest2;
        }
    }

    public final void verifyHello(TLSServerHello tLSServerHello) throws TLSException {
        CipherSuite cipherSuite = tLSServerHello.getCipherSuite();
        if (!this.config.getCipherSuites().contains(cipherSuite)) {
            throw new IllegalStateException(("Unsupported cipher suite " + cipherSuite.getName() + " in SERVER_HELLO").toString());
        }
        List<HashAndSign> supportedSignatureAlgorithms = SignatureAlgorithmKt.getSupportedSignatureAlgorithms();
        ArrayList arrayList = new ArrayList();
        for (Object obj : supportedSignatureAlgorithms) {
            HashAndSign hashAndSign = (HashAndSign) obj;
            if (hashAndSign.getHash() == cipherSuite.getHash() && hashAndSign.getSign() == cipherSuite.getSignatureAlgorithm()) {
                arrayList.add(obj);
            }
        }
        if (arrayList.isEmpty()) {
            throw new TLSException("No appropriate hash algorithm for suite: " + cipherSuite, null, 2, null);
        }
        List<HashAndSign> hashAndSignAlgorithms = tLSServerHello.getHashAndSignAlgorithms();
        if (hashAndSignAlgorithms.isEmpty()) {
            return;
        }
        if (!arrayList.isEmpty()) {
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                if (hashAndSignAlgorithms.contains((HashAndSign) it.next())) {
                    return;
                }
            }
        }
        throw new TLSException("No sign algorithms in common. \nServer candidates: " + hashAndSignAlgorithms + " \nClient candidates: " + arrayList, null, 2, null);
    }

    public final Object sendClientHello(Continuation<? super Unit> continuation) throws Throwable {
        Object objSendHandshakeRecord = sendHandshakeRecord(TLSHandshakeType.ClientHello, new Function1() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda5
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return TLSClientHandshake.sendClientHello$lambda$0(this.f$0, (Sink) obj);
            }
        }, continuation);
        return objSendHandshakeRecord == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objSendHandshakeRecord : Unit.INSTANCE;
    }

    public static final Unit sendClientHello$lambda$0(TLSClientHandshake tLSClientHandshake, Sink sendHandshakeRecord) throws TLSException {
        Intrinsics.checkNotNullParameter(sendHandshakeRecord, "$this$sendHandshakeRecord");
        RenderKt.writeTLSClientHello(sendHandshakeRecord, TLSVersion.TLS12, tLSClientHandshake.config.getCipherSuites(), tLSClientHandshake.clientSeed, new byte[32], tLSClientHandshake.config.getServerName());
        return Unit.INSTANCE;
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object receiveServerHello(Continuation<? super TLSServerHello> continuation) throws Throwable {
        C00591 c00591;
        if (continuation instanceof C00591) {
            c00591 = (C00591) continuation;
            int i = c00591.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00591.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00591 = new C00591(continuation);
            }
        } else {
            c00591 = new C00591(continuation);
        }
        Object objReceive = c00591.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00591.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objReceive);
            ReceiveChannel<TLSHandshake> receiveChannel = this.handshakes;
            c00591.label = 1;
            objReceive = receiveChannel.receive(c00591);
            if (objReceive == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(objReceive);
        }
        TLSHandshake tLSHandshake = (TLSHandshake) objReceive;
        if (tLSHandshake.getType() != TLSHandshakeType.ServerHello) {
            throw new IllegalStateException(("Expected TLS handshake ServerHello but got " + tLSHandshake.getType()).toString());
        }
        return ParserKt.readTLSServerHello(tLSHandshake.getPacket());
    }

    /* JADX WARN: Code duplicated, block: B:109:0x0270 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:110:0x0276 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:77:0x024f  */
    /* JADX WARN: Code duplicated, block: B:79:0x025b  */
    /* JADX WARN: Code duplicated, block: B:7:0x0017  */
    /* JADX WARN: Code duplicated, block: B:81:0x0261  */
    /* JADX WARN: Code duplicated, block: B:86:0x0272 A[LOOP:2: B:75:0x0249->B:86:0x0272, LOOP_END] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r23v0, types: [io.ktor.network.tls.TLSClientHandshake] */
    /* JADX WARN: Type inference failed for: r3v1, types: [java.lang.Throwable, kotlin.jvm.internal.DefaultConstructorMarker] */
    /* JADX WARN: Type inference failed for: r4v10, types: [T, java.security.cert.X509Certificate] */
    /* JADX WARN: Type inference failed for: r4v16, types: [io.ktor.network.tls.TLSServerHello] */
    /* JADX WARN: Type inference failed for: r4v21 */
    /* JADX WARN: Type inference failed for: r4v25 */
    /* JADX WARN: Type inference failed for: r8v0 */
    /* JADX WARN: Type inference failed for: r8v1 */
    /* JADX WARN: Type inference failed for: r8v14 */
    /* JADX WARN: Type inference failed for: r8v15 */
    /* JADX WARN: Type inference failed for: r8v16 */
    /* JADX WARN: Type inference failed for: r8v17 */
    /* JADX WARN: Type inference failed for: r8v2, types: [java.lang.Throwable, kotlin.jvm.internal.DefaultConstructorMarker] */
    /* JADX WARN: Type inference failed for: r8v5 */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:23:0x009d -> B:24:0x00a6). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    public final java.lang.Object handleCertificatesAndKeys(kotlin.coroutines.Continuation<? super kotlin.Unit> r24) {
        /*
            Method dump skipped, instruction units count: 713
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.network.tls.TLSClientHandshake.handleCertificatesAndKeys(kotlin.coroutines.Continuation):java.lang.Object");
    }

    /* JADX WARN: Code duplicated, block: B:33:0x0143 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:34:0x0144  */
    /* JADX WARN: Code duplicated, block: B:37:0x0155  */
    /* JADX WARN: Code duplicated, block: B:40:0x016e  */
    /* JADX WARN: Code duplicated, block: B:43:0x018d  */
    /* JADX WARN: Code duplicated, block: B:45:0x01c1 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:49:0x01f1 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:52:0x01f6  */
    /* JADX WARN: Code duplicated, block: B:53:0x01fc  */
    /* JADX WARN: Code duplicated, block: B:56:0x022a A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:8:0x001a  */
    public final Object handleServerDone(SecretExchangeType secretExchangeType, Certificate certificate, CertificateInfo certificateInfo, EncryptionInfo encryptionInfo, Continuation<? super Unit> continuation) throws Throwable {
        C00561 c00561;
        SecretExchangeType secretExchangeType2;
        SecretExchangeType secretExchangeType3;
        Certificate certificate2;
        EncryptionInfo encryptionInfo2;
        CertificateAndKey certificateAndKey;
        Certificate certificate3;
        EncryptionInfo encryptionInfo3;
        Object objSendClientCertificate;
        CertificateInfo certificateInfo2;
        byte[] bArrGeneratePreSecret;
        CertificateAndKey certificateAndKey2;
        EncryptionInfo encryptionInfo4;
        Certificate certificate4;
        byte[] bArr;
        CertificateAndKey certificateAndKey3;
        EncryptionInfo encryptionInfo5;
        CertificateInfo certificateInfo3;
        TLSServerHello tLSServerHello;
        TLSServerHello tLSServerHello2;
        SecretExchangeType secretExchangeType4;
        SecretKeySpec secretKeySpec;
        CertificateInfo certificateInfo4 = certificateInfo;
        if (continuation instanceof C00561) {
            c00561 = (C00561) continuation;
            int i = c00561.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00561.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00561 = new C00561(continuation);
            }
        } else {
            c00561 = new C00561(continuation);
        }
        C00561 c00562 = c00561;
        Object obj = c00562.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00562.label;
        SecretKeySpec secretKeySpec2 = null;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            secretExchangeType2 = secretExchangeType;
            if (certificateInfo4 != null) {
                c00562.L$0 = secretExchangeType2;
                certificate3 = certificate;
                c00562.L$1 = certificate3;
                c00562.L$2 = certificateInfo4;
                encryptionInfo3 = encryptionInfo;
                c00562.L$3 = encryptionInfo3;
                c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateInfo);
                c00562.I$0 = 0;
                c00562.label = 1;
                objSendClientCertificate = sendClientCertificate(certificateInfo4, c00562);
                if (objSendClientCertificate == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                secretExchangeType3 = secretExchangeType2;
                certificate2 = certificate;
                encryptionInfo2 = encryptionInfo;
                certificateAndKey = null;
            }
            certificateInfo2 = certificateInfo4;
            bArrGeneratePreSecret = generatePreSecret(encryptionInfo2);
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType3);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate2);
            c00562.L$2 = certificateInfo2;
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo2);
            c00562.L$4 = certificateAndKey;
            c00562.L$5 = bArrGeneratePreSecret;
            c00562.label = 2;
            certificateAndKey2 = certificateAndKey;
            encryptionInfo4 = encryptionInfo2;
            if (sendClientKeyExchange(secretExchangeType3, certificate2, bArrGeneratePreSecret, encryptionInfo2, c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
            certificate4 = certificate2;
            bArr = bArrGeneratePreSecret;
            certificateAndKey3 = certificateAndKey2;
            encryptionInfo5 = encryptionInfo4;
            certificateInfo3 = certificateInfo2;
            tLSServerHello = this.serverHello;
            if (tLSServerHello == null) {
                Intrinsics.throwUninitializedPropertyAccessException("serverHello");
                tLSServerHello = null;
            }
            SecretKeySpec secretKeySpec3 = new SecretKeySpec(bArr, tLSServerHello.getCipherSuite().getHash().getMacName());
            byte[] bArr2 = this.clientSeed;
            tLSServerHello2 = this.serverHello;
            if (tLSServerHello2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("serverHello");
                tLSServerHello2 = null;
            }
            this.masterSecret = KeysKt.masterSecret(secretKeySpec3, bArr2, tLSServerHello2.getServerSeed());
            ArraysKt___ArraysJvmKt.fill$default(bArr, (byte) 0, 0, 0, 6, (Object) null);
            if (certificateAndKey3 != null) {
                c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType3);
                c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
                c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
                c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
                c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
                c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
                c00562.L$6 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
                c00562.I$0 = 0;
                c00562.label = 3;
                if (sendClientCertificateVerify(certificateInfo3, certificateAndKey3, c00562) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            }
            secretExchangeType4 = secretExchangeType3;
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
            c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
            c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
            c00562.L$6 = null;
            c00562.label = 4;
            if (sendChangeCipherSpec(c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
            secretKeySpec = this.masterSecret;
            if (secretKeySpec == null) {
                Intrinsics.throwUninitializedPropertyAccessException("masterSecret");
            } else {
                secretKeySpec2 = secretKeySpec;
            }
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
            c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
            c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
            c00562.label = 5;
            if (sendClientFinished(secretKeySpec2, c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
            return Unit.INSTANCE;
        }
        if (i2 == 1) {
            EncryptionInfo encryptionInfo6 = (EncryptionInfo) c00562.L$3;
            CertificateInfo certificateInfo5 = (CertificateInfo) c00562.L$2;
            Certificate certificate5 = (Certificate) c00562.L$1;
            SecretExchangeType secretExchangeType5 = (SecretExchangeType) c00562.L$0;
            ResultKt.throwOnFailure(obj);
            encryptionInfo3 = encryptionInfo6;
            certificateInfo4 = certificateInfo5;
            certificate3 = certificate5;
            objSendClientCertificate = obj;
            secretExchangeType2 = secretExchangeType5;
        } else if (i2 == 2) {
            bArr = (byte[]) c00562.L$5;
            certificateAndKey3 = (CertificateAndKey) c00562.L$4;
            encryptionInfo5 = (EncryptionInfo) c00562.L$3;
            certificateInfo3 = (CertificateInfo) c00562.L$2;
            certificate4 = (Certificate) c00562.L$1;
            secretExchangeType3 = (SecretExchangeType) c00562.L$0;
            ResultKt.throwOnFailure(obj);
            tLSServerHello = this.serverHello;
            if (tLSServerHello == null) {
                Intrinsics.throwUninitializedPropertyAccessException("serverHello");
                tLSServerHello = null;
            }
            SecretKeySpec secretKeySpec4 = new SecretKeySpec(bArr, tLSServerHello.getCipherSuite().getHash().getMacName());
            byte[] bArr3 = this.clientSeed;
            tLSServerHello2 = this.serverHello;
            if (tLSServerHello2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("serverHello");
                tLSServerHello2 = null;
            }
            this.masterSecret = KeysKt.masterSecret(secretKeySpec4, bArr3, tLSServerHello2.getServerSeed());
            ArraysKt___ArraysJvmKt.fill$default(bArr, (byte) 0, 0, 0, 6, (Object) null);
            if (certificateAndKey3 != null) {
                c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType3);
                c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
                c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
                c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
                c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
                c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
                c00562.L$6 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
                c00562.I$0 = 0;
                c00562.label = 3;
                if (sendClientCertificateVerify(certificateInfo3, certificateAndKey3, c00562) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            }
            secretExchangeType4 = secretExchangeType3;
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
            c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
            c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
            c00562.L$6 = null;
            c00562.label = 4;
            if (sendChangeCipherSpec(c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
            secretKeySpec = this.masterSecret;
            if (secretKeySpec == null) {
                Intrinsics.throwUninitializedPropertyAccessException("masterSecret");
            } else {
                secretKeySpec2 = secretKeySpec;
            }
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
            c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
            c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
            c00562.label = 5;
            if (sendClientFinished(secretKeySpec2, c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else if (i2 == 3) {
            bArr = (byte[]) c00562.L$5;
            certificateAndKey3 = (CertificateAndKey) c00562.L$4;
            encryptionInfo5 = (EncryptionInfo) c00562.L$3;
            certificateInfo3 = (CertificateInfo) c00562.L$2;
            certificate4 = (Certificate) c00562.L$1;
            secretExchangeType4 = (SecretExchangeType) c00562.L$0;
            ResultKt.throwOnFailure(obj);
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
            c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
            c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
            c00562.L$6 = null;
            c00562.label = 4;
            if (sendChangeCipherSpec(c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
            secretKeySpec = this.masterSecret;
            if (secretKeySpec == null) {
                Intrinsics.throwUninitializedPropertyAccessException("masterSecret");
            } else {
                secretKeySpec2 = secretKeySpec;
            }
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
            c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
            c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
            c00562.label = 5;
            if (sendClientFinished(secretKeySpec2, c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else if (i2 == 4) {
            bArr = (byte[]) c00562.L$5;
            certificateAndKey3 = (CertificateAndKey) c00562.L$4;
            encryptionInfo5 = (EncryptionInfo) c00562.L$3;
            certificateInfo3 = (CertificateInfo) c00562.L$2;
            certificate4 = (Certificate) c00562.L$1;
            secretExchangeType4 = (SecretExchangeType) c00562.L$0;
            ResultKt.throwOnFailure(obj);
            secretKeySpec = this.masterSecret;
            if (secretKeySpec == null) {
                Intrinsics.throwUninitializedPropertyAccessException("masterSecret");
            } else {
                secretKeySpec2 = secretKeySpec;
            }
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
            c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
            c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
            c00562.label = 5;
            if (sendClientFinished(secretKeySpec2, c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 5) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
        }
        return Unit.INSTANCE;
        secretExchangeType3 = secretExchangeType2;
        certificate2 = certificate3;
        certificateAndKey = (CertificateAndKey) objSendClientCertificate;
        encryptionInfo2 = encryptionInfo3;
        certificateInfo2 = certificateInfo4;
        bArrGeneratePreSecret = generatePreSecret(encryptionInfo2);
        c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType3);
        c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate2);
        c00562.L$2 = certificateInfo2;
        c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo2);
        c00562.L$4 = certificateAndKey;
        c00562.L$5 = bArrGeneratePreSecret;
        c00562.label = 2;
        certificateAndKey2 = certificateAndKey;
        encryptionInfo4 = encryptionInfo2;
        if (sendClientKeyExchange(secretExchangeType3, certificate2, bArrGeneratePreSecret, encryptionInfo2, c00562) == coroutine_suspended) {
            return coroutine_suspended;
        }
        certificate4 = certificate2;
        bArr = bArrGeneratePreSecret;
        certificateAndKey3 = certificateAndKey2;
        encryptionInfo5 = encryptionInfo4;
        certificateInfo3 = certificateInfo2;
        tLSServerHello = this.serverHello;
        if (tLSServerHello == null) {
            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
            tLSServerHello = null;
        }
        SecretKeySpec secretKeySpec5 = new SecretKeySpec(bArr, tLSServerHello.getCipherSuite().getHash().getMacName());
        byte[] bArr4 = this.clientSeed;
        tLSServerHello2 = this.serverHello;
        if (tLSServerHello2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
            tLSServerHello2 = null;
        }
        this.masterSecret = KeysKt.masterSecret(secretKeySpec5, bArr4, tLSServerHello2.getServerSeed());
        ArraysKt___ArraysJvmKt.fill$default(bArr, (byte) 0, 0, 0, 6, (Object) null);
        if (certificateAndKey3 != null) {
            c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType3);
            c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
            c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
            c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
            c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
            c00562.L$6 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
            c00562.I$0 = 0;
            c00562.label = 3;
            if (sendClientCertificateVerify(certificateInfo3, certificateAndKey3, c00562) == coroutine_suspended) {
                return coroutine_suspended;
            }
        }
        secretExchangeType4 = secretExchangeType3;
        c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
        c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
        c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
        c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
        c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
        c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
        c00562.L$6 = null;
        c00562.label = 4;
        if (sendChangeCipherSpec(c00562) == coroutine_suspended) {
            return coroutine_suspended;
        }
        secretKeySpec = this.masterSecret;
        if (secretKeySpec == null) {
            Intrinsics.throwUninitializedPropertyAccessException("masterSecret");
        } else {
            secretKeySpec2 = secretKeySpec;
        }
        c00562.L$0 = SpillingKt.nullOutSpilledVariable(secretExchangeType4);
        c00562.L$1 = SpillingKt.nullOutSpilledVariable(certificate4);
        c00562.L$2 = SpillingKt.nullOutSpilledVariable(certificateInfo3);
        c00562.L$3 = SpillingKt.nullOutSpilledVariable(encryptionInfo5);
        c00562.L$4 = SpillingKt.nullOutSpilledVariable(certificateAndKey3);
        c00562.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
        c00562.label = 5;
        if (sendClientFinished(secretKeySpec2, c00562) == coroutine_suspended) {
            return coroutine_suspended;
        }
        return Unit.INSTANCE;
    }

    public final byte[] generatePreSecret(EncryptionInfo encryptionInfo) throws NoSuchAlgorithmException, TLSException, InvalidKeyException {
        TLSServerHello tLSServerHello = this.serverHello;
        if (tLSServerHello == null) {
            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
            tLSServerHello = null;
        }
        int i = WhenMappings.$EnumSwitchMapping$0[tLSServerHello.getCipherSuite().getExchangeType().ordinal()];
        if (i != 1) {
            if (i != 2) {
                throw new NoWhenBranchMatchedException();
            }
            byte[] bArr = new byte[48];
            this.config.getRandom().nextBytes(bArr);
            bArr[0] = 3;
            bArr[1] = 3;
            return bArr;
        }
        KeyAgreement keyAgreement = KeyAgreement.getInstance("ECDH");
        Intrinsics.checkNotNull(keyAgreement);
        if (encryptionInfo == null) {
            throw new TLSException("ECDHE_ECDSA: Encryption info should be provided", null, 2, null);
        }
        keyAgreement.init(encryptionInfo.getClientPrivate());
        keyAgreement.doPhase(encryptionInfo.getServerPublic(), true);
        byte[] bArrGenerateSecret = keyAgreement.generateSecret();
        Intrinsics.checkNotNull(bArrGenerateSecret);
        return bArrGenerateSecret;
    }

    public final Object sendClientKeyExchange(SecretExchangeType secretExchangeType, Certificate certificate, byte[] bArr, EncryptionInfo encryptionInfo, Continuation<? super Unit> continuation) throws Throwable {
        final Buffer buffer;
        int i = WhenMappings.$EnumSwitchMapping$0[secretExchangeType.ordinal()];
        if (i == 1) {
            buffer = new Buffer();
            if (encryptionInfo == null) {
                throw new TLSException("ECDHE: Encryption info should be provided", null, 2, null);
            }
            RenderKt.writePublicKeyUncompressed(buffer, encryptionInfo.getClientPublic());
        } else if (i == 2) {
            buffer = new Buffer();
            PublicKey publicKey = certificate.getPublicKey();
            Intrinsics.checkNotNullExpressionValue(publicKey, "getPublicKey(...)");
            RenderKt.writeEncryptedPreMasterSecret(buffer, bArr, publicKey, this.config.getRandom());
        } else {
            throw new NoWhenBranchMatchedException();
        }
        Object objSendHandshakeRecord = sendHandshakeRecord(TLSHandshakeType.ClientKeyExchange, new Function1() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda1
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return TLSClientHandshake.sendClientKeyExchange$lambda$2(buffer, (Sink) obj);
            }
        }, continuation);
        return objSendHandshakeRecord == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objSendHandshakeRecord : Unit.INSTANCE;
    }

    public static final Unit sendClientKeyExchange$lambda$2(Source source, Sink sendHandshakeRecord) {
        Intrinsics.checkNotNullParameter(sendHandshakeRecord, "$this$sendHandshakeRecord");
        BytePacketBuilderKt.writePacket(sendHandshakeRecord, source);
        return Unit.INSTANCE;
    }

    /* JADX WARN: Code duplicated, block: B:50:0x0102  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object sendClientCertificate(CertificateInfo certificateInfo, Continuation<? super CertificateAndKey> continuation) throws Throwable {
        C00611 c00611;
        Object next;
        boolean z;
        boolean zContains;
        boolean z2;
        boolean z3;
        if (continuation instanceof C00611) {
            c00611 = (C00611) continuation;
            int i = c00611.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00611.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00611 = new C00611(continuation);
            }
        } else {
            c00611 = new C00611(continuation);
        }
        Object obj = c00611.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00611.label;
        if (i2 != 0) {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            CertificateAndKey certificateAndKey = (CertificateAndKey) c00611.L$1;
            ResultKt.throwOnFailure(obj);
            return certificateAndKey;
        }
        ResultKt.throwOnFailure(obj);
        Iterator<T> it = this.config.getCertificates().iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            CertificateAndKey certificateAndKey2 = (CertificateAndKey) next;
            X509Certificate x509Certificate = (X509Certificate) ArraysKt___ArraysKt.first(certificateAndKey2.getCertificateChain());
            String algorithm = x509Certificate.getPublicKey().getAlgorithm();
            z = false;
            if (Intrinsics.areEqual(algorithm, "RSA")) {
                zContains = ArraysKt___ArraysKt.contains(certificateInfo.getTypes(), (byte) 1);
            } else {
                zContains = Intrinsics.areEqual(algorithm, "DSS") ? ArraysKt___ArraysKt.contains(certificateInfo.getTypes(), (byte) 2) : false;
            }
            if (zContains) {
                HashAndSign[] hashAndSign = certificateInfo.getHashAndSign();
                int length = hashAndSign.length;
                int i3 = 0;
                while (true) {
                    if (i3 >= length) {
                        z2 = true;
                        break;
                    }
                    if (StringsKt__StringsJVMKt.equals(hashAndSign[i3].getName(), x509Certificate.getSigAlgName(), true)) {
                        z2 = false;
                        break;
                    }
                    i3++;
                }
                if (!z2) {
                    if (certificateInfo.getAuthorities().isEmpty()) {
                        z = true;
                    } else {
                        X509Certificate[] certificateChain = certificateAndKey2.getCertificateChain();
                        ArrayList arrayList = new ArrayList(certificateChain.length);
                        for (X509Certificate x509Certificate2 : certificateChain) {
                            arrayList.add(new X500Principal(x509Certificate2.getIssuerX500Principal().getName()));
                        }
                        if (arrayList.isEmpty()) {
                            z3 = false;
                            break;
                        }
                        Iterator it2 = arrayList.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                z3 = false;
                                break;
                            }
                            if (certificateInfo.getAuthorities().contains((X500Principal) it2.next())) {
                                z3 = true;
                                break;
                            }
                        }
                        if (z3) {
                            z = true;
                        }
                    }
                }
            }
        } while (!z);
        final CertificateAndKey certificateAndKey3 = (CertificateAndKey) next;
        TLSHandshakeType tLSHandshakeType = TLSHandshakeType.Certificate;
        Function1<? super Sink, Unit> function1 = new Function1() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj2) {
                return TLSClientHandshake.sendClientCertificate$lambda$1(certificateAndKey3, (Sink) obj2);
            }
        };
        c00611.L$0 = SpillingKt.nullOutSpilledVariable(certificateInfo);
        c00611.L$1 = certificateAndKey3;
        c00611.label = 1;
        return sendHandshakeRecord(tLSHandshakeType, function1, c00611) == coroutine_suspended ? coroutine_suspended : certificateAndKey3;
    }

    public static final Unit sendClientCertificate$lambda$1(CertificateAndKey certificateAndKey, Sink sendHandshakeRecord) throws CertificateEncodingException {
        X509Certificate[] certificateChain;
        Intrinsics.checkNotNullParameter(sendHandshakeRecord, "$this$sendHandshakeRecord");
        if (certificateAndKey == null || (certificateChain = certificateAndKey.getCertificateChain()) == null) {
            certificateChain = new X509Certificate[0];
        }
        RenderKt.writeTLSCertificates(sendHandshakeRecord, certificateChain);
        return Unit.INSTANCE;
    }

    public final Object sendClientCertificateVerify(CertificateInfo certificateInfo, CertificateAndKey certificateAndKey, Continuation<? super Unit> continuation) throws Throwable {
        final HashAndSign hashAndSign;
        X509Certificate x509Certificate = (X509Certificate) ArraysKt___ArraysKt.first(certificateAndKey.getCertificateChain());
        HashAndSign[] hashAndSign2 = certificateInfo.getHashAndSign();
        int length = hashAndSign2.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                hashAndSign = null;
                break;
            }
            hashAndSign = hashAndSign2[i];
            if (StringsKt__StringsJVMKt.equals(hashAndSign.getName(), x509Certificate.getSigAlgName(), true)) {
                break;
            }
            i++;
        }
        if (hashAndSign == null) {
            return Unit.INSTANCE;
        }
        if (hashAndSign.getSign() == SignatureAlgorithm.DSA) {
            return Unit.INSTANCE;
        }
        final Signature signature = Signature.getInstance(((X509Certificate) ArraysKt___ArraysKt.first(certificateAndKey.getCertificateChain())).getSigAlgName());
        Intrinsics.checkNotNull(signature);
        signature.initSign(certificateAndKey.getKey());
        Object objSendHandshakeRecord = sendHandshakeRecord(TLSHandshakeType.CertificateVerify, new Function1() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda7
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return TLSClientHandshake.sendClientCertificateVerify$lambda$1(hashAndSign, this, signature, (Sink) obj);
            }
        }, continuation);
        return objSendHandshakeRecord == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objSendHandshakeRecord : Unit.INSTANCE;
    }

    public static final Unit sendClientCertificateVerify$lambda$1(HashAndSign hashAndSign, TLSClientHandshake tLSClientHandshake, final Signature signature, Sink sendHandshakeRecord) throws Exception {
        Intrinsics.checkNotNullParameter(sendHandshakeRecord, "$this$sendHandshakeRecord");
        sendHandshakeRecord.writeByte(hashAndSign.getHash().getCode());
        sendHandshakeRecord.writeByte(hashAndSign.getSign().getCode());
        ByteReadPacketKt.preview(tLSClientHandshake.digest, new Function1() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda8
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return TLSClientHandshake.sendClientCertificateVerify$lambda$1$0(signature, (Source) obj);
            }
        });
        byte[] bArrSign = signature.sign();
        Intrinsics.checkNotNull(bArrSign);
        sendHandshakeRecord.writeShort((short) bArrSign.length);
        BytePacketBuilderKt.writeFully$default(sendHandshakeRecord, bArrSign, 0, 0, 6, null);
        return Unit.INSTANCE;
    }

    public static final Unit sendClientCertificateVerify$lambda$1$0(Signature signature, Source it) throws SignatureException {
        Intrinsics.checkNotNullParameter(it, "it");
        signature.update(SourcesKt.readByteArray(it));
        return Unit.INSTANCE;
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object sendChangeCipherSpec(Continuation<? super Unit> continuation) throws Throwable {
        C00601 c00601;
        Source source;
        Throwable th;
        if (continuation instanceof C00601) {
            c00601 = (C00601) continuation;
            int i = c00601.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00601.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00601 = new C00601(continuation);
            }
        } else {
            c00601 = new C00601(continuation);
        }
        Object obj = c00601.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00601.label;
        if (i2 != 0) {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            source = (Source) c00601.L$0;
            try {
                ResultKt.throwOnFailure(obj);
                return Unit.INSTANCE;
            } catch (Throwable th2) {
                th = th2;
                source.close();
                throw th;
            }
        }
        ResultKt.throwOnFailure(obj);
        Buffer buffer = new Buffer();
        buffer.writeByte((byte) 1);
        try {
            SendChannel<TLSRecord> sendChannel = this.output;
            TLSRecord tLSRecord = new TLSRecord(TLSRecordType.ChangeCipherSpec, null, buffer, 2, null);
            c00601.L$0 = buffer;
            c00601.label = 1;
            if (sendChannel.send(tLSRecord, c00601) == coroutine_suspended) {
                return coroutine_suspended;
            }
            return Unit.INSTANCE;
        } catch (Throwable th3) {
            source = buffer;
            th = th3;
            source.close();
            throw th;
        }
    }

    public final Object sendClientFinished(SecretKeySpec secretKeySpec, Continuation<? super Unit> continuation) throws Throwable {
        Sink sink = this.digest;
        TLSServerHello tLSServerHello = this.serverHello;
        if (tLSServerHello == null) {
            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
            tLSServerHello = null;
        }
        final Source sourceFinished = RenderKt.finished(Digest.m8296doHashimpl(sink, tLSServerHello.getCipherSuite().getHash().getOpenSSLName()), secretKeySpec);
        Object objSendHandshakeRecord = sendHandshakeRecord(TLSHandshakeType.Finished, new Function1() { // from class: io.ktor.network.tls.TLSClientHandshake$$ExternalSyntheticLambda6
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return TLSClientHandshake.sendClientFinished$lambda$0(sourceFinished, (Sink) obj);
            }
        }, continuation);
        return objSendHandshakeRecord == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objSendHandshakeRecord : Unit.INSTANCE;
    }

    public static final Unit sendClientFinished$lambda$0(Source source, Sink sendHandshakeRecord) {
        Intrinsics.checkNotNullParameter(sendHandshakeRecord, "$this$sendHandshakeRecord");
        BytePacketBuilderKt.writePacket(sendHandshakeRecord, source);
        return Unit.INSTANCE;
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0017  */
    public final Object receiveServerFinished(Continuation<? super Unit> continuation) throws Throwable {
        C00581 c00581;
        if (continuation instanceof C00581) {
            c00581 = (C00581) continuation;
            int i = c00581.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00581.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00581 = new C00581(continuation);
            }
        } else {
            c00581 = new C00581(continuation);
        }
        Object objReceive = c00581.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00581.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objReceive);
            ReceiveChannel<TLSHandshake> receiveChannel = this.handshakes;
            c00581.label = 1;
            objReceive = receiveChannel.receive(c00581);
            if (objReceive == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(objReceive);
        }
        TLSHandshake tLSHandshake = (TLSHandshake) objReceive;
        if (tLSHandshake.getType() != TLSHandshakeType.Finished) {
            throw new TLSException("Finished handshake expected, received: " + tLSHandshake, null, 2, null);
        }
        byte[] byteArray = SourcesKt.readByteArray(tLSHandshake.getPacket());
        Sink sink = this.digest;
        TLSServerHello tLSServerHello = this.serverHello;
        if (tLSServerHello == null) {
            Intrinsics.throwUninitializedPropertyAccessException("serverHello");
            tLSServerHello = null;
        }
        byte[] bArrM8296doHashimpl = Digest.m8296doHashimpl(sink, tLSServerHello.getCipherSuite().getHash().getOpenSSLName());
        SecretKeySpec secretKeySpec = this.masterSecret;
        if (secretKeySpec == null) {
            Intrinsics.throwUninitializedPropertyAccessException("masterSecret");
            secretKeySpec = null;
        }
        byte[] bArrServerFinished = RenderKt.serverFinished(bArrM8296doHashimpl, secretKeySpec, byteArray.length);
        if (Arrays.equals(byteArray, bArrServerFinished)) {
            return Unit.INSTANCE;
        }
        throw new TLSException(StringsKt__IndentKt.trimMargin$default("Handshake: ServerFinished verification failed:\n                |Expected: " + ArraysKt___ArraysKt.joinToString$default(bArrServerFinished, null, null, null, 0, null, null, 63, null) + "\n                |Actual: " + ArraysKt___ArraysKt.joinToString$default(byteArray, null, null, null, 0, null, null, 63, null) + "\n                ", null, 1, null), null, 2, null);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object sendHandshakeRecord(TLSHandshakeType tLSHandshakeType, Function1<? super Sink, Unit> function1, Continuation<? super Unit> continuation) throws Throwable {
        C00621 c00621;
        TLSRecord tLSRecord;
        if (continuation instanceof C00621) {
            c00621 = (C00621) continuation;
            int i = c00621.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00621.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00621 = new C00621(continuation);
            }
        } else {
            c00621 = new C00621(continuation);
        }
        Object obj = c00621.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00621.label;
        if (i2 != 0) {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            tLSRecord = (TLSRecord) c00621.L$4;
            try {
                ResultKt.throwOnFailure(obj);
                return Unit.INSTANCE;
            } catch (Throwable th) {
                th = th;
                tLSRecord.getPacket().close();
                throw th;
            }
        }
        ResultKt.throwOnFailure(obj);
        Buffer buffer = new Buffer();
        function1.invoke(buffer);
        Buffer buffer2 = new Buffer();
        RenderKt.writeTLSHandshakeType(buffer2, tLSHandshakeType, (int) ByteReadPacketKt.getRemaining(buffer));
        BytePacketBuilderKt.writePacket(buffer2, buffer);
        Digest.m8300updateimpl(this.digest, buffer2);
        TLSRecord tLSRecord2 = new TLSRecord(TLSRecordType.Handshake, null, buffer2, 2, null);
        try {
            SendChannel<TLSRecord> sendChannel = this.output;
            c00621.L$0 = SpillingKt.nullOutSpilledVariable(tLSHandshakeType);
            c00621.L$1 = SpillingKt.nullOutSpilledVariable(function1);
            c00621.L$2 = SpillingKt.nullOutSpilledVariable(buffer);
            c00621.L$3 = SpillingKt.nullOutSpilledVariable(buffer2);
            c00621.L$4 = tLSRecord2;
            c00621.label = 1;
            if (sendChannel.send(tLSRecord2, c00621) == coroutine_suspended) {
                return coroutine_suspended;
            }
            return Unit.INSTANCE;
        } catch (Throwable th2) {
            th = th2;
            tLSRecord = tLSRecord2;
            tLSRecord.getPacket().close();
            throw th;
        }
    }
}
