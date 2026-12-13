package io.ktor.network.tls;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.network.sockets.Socket;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteWriteChannel;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.channels.ClosedSendChannelException;

/* JADX INFO: compiled from: TLSClientSessionJvm.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class TLSClientSessionJvmKt {

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSClientSessionJvmKt$openTLSSession$1, reason: invalid class name */
    /* JADX INFO: compiled from: TLSClientSessionJvm.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSClientSessionJvmKt", f = "TLSClientSessionJvm.kt", l = {28, 31}, m = "openTLSSession", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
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

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSClientSessionJvmKt.openTLSSession(null, null, null, null, null, this);
        }
    }

    /* JADX WARN: Code duplicated, block: B:39:0x0100 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:40:0x0101  */
    /* JADX WARN: Code duplicated, block: B:48:0x011b  */
    /* JADX WARN: Code duplicated, block: B:50:0x0123  */
    /* JADX WARN: Code duplicated, block: B:7:0x0015  */
    public static final Object openTLSSession(Socket socket, ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, TLSConfig tLSConfig, CoroutineContext coroutineContext, Continuation<? super Socket> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        TLSClientHandshake tLSClientHandshake;
        Socket socket2;
        CoroutineContext coroutineContext2;
        ByteReadChannel byteReadChannel2;
        TLSClientHandshake tLSClientHandshake2;
        CoroutineContext coroutineContext3;
        ByteWriteChannel byteWriteChannel2;
        Throwable th;
        TLSConfig tLSConfig2;
        Throwable th2;
        Job jobClose;
        Socket socket3;
        if (continuation instanceof AnonymousClass1) {
            anonymousClass1 = (AnonymousClass1) continuation;
            int i = anonymousClass1.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                anonymousClass1.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                anonymousClass1 = new AnonymousClass1(continuation);
            }
        } else {
            anonymousClass1 = new AnonymousClass1(continuation);
        }
        Object obj = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = anonymousClass1.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            tLSClientHandshake = new TLSClientHandshake(byteReadChannel, byteWriteChannel, tLSConfig, coroutineContext, null, 16, null);
            socket2 = socket;
            try {
                anonymousClass1.L$0 = socket2;
                anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(byteWriteChannel);
                anonymousClass1.L$3 = SpillingKt.nullOutSpilledVariable(tLSConfig);
                coroutineContext2 = coroutineContext;
                try {
                    anonymousClass1.L$4 = coroutineContext2;
                    anonymousClass1.L$5 = tLSClientHandshake;
                    anonymousClass1.label = 1;
                    if (tLSClientHandshake.negotiate(anonymousClass1) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    coroutineContext3 = coroutineContext2;
                    return new TLSSocket(tLSClientHandshake, socket2, coroutineContext3);
                } catch (Throwable th3) {
                    th = th3;
                    byteReadChannel2 = byteReadChannel;
                    tLSClientHandshake2 = tLSClientHandshake;
                    coroutineContext3 = coroutineContext2;
                    byteWriteChannel2 = byteWriteChannel;
                    th = th;
                    tLSConfig2 = tLSConfig;
                    Result.Companion companion = Result.Companion;
                    jobClose = tLSClientHandshake2.close();
                    anonymousClass1.L$0 = socket2;
                    anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
                    anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(byteWriteChannel2);
                    anonymousClass1.L$3 = SpillingKt.nullOutSpilledVariable(tLSConfig2);
                    anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(coroutineContext3);
                    anonymousClass1.L$5 = SpillingKt.nullOutSpilledVariable(tLSClientHandshake2);
                    anonymousClass1.L$6 = th;
                    anonymousClass1.I$0 = 0;
                    anonymousClass1.label = 2;
                    if (jobClose.join(anonymousClass1) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    th2 = th;
                    socket3 = socket2;
                    socket3.close();
                    Result.m8326constructorimpl(Unit.INSTANCE);
                    if (th2 instanceof ClosedSendChannelException) {
                        throw new TLSException("Negotiation failed due to EOS", th2);
                    }
                    throw th2;
                }
            } catch (Throwable th4) {
                th = th4;
                coroutineContext2 = coroutineContext;
            }
        } else if (i2 == 1) {
            tLSClientHandshake = (TLSClientHandshake) anonymousClass1.L$5;
            coroutineContext3 = (CoroutineContext) anonymousClass1.L$4;
            TLSConfig tLSConfig3 = (TLSConfig) anonymousClass1.L$3;
            byteWriteChannel2 = (ByteWriteChannel) anonymousClass1.L$2;
            byteReadChannel2 = (ByteReadChannel) anonymousClass1.L$1;
            Socket socket4 = (Socket) anonymousClass1.L$0;
            try {
                ResultKt.throwOnFailure(obj);
                socket2 = socket4;
                return new TLSSocket(tLSClientHandshake, socket2, coroutineContext3);
            } catch (Throwable th5) {
                th = th5;
                tLSConfig2 = tLSConfig3;
                socket2 = socket4;
                tLSClientHandshake2 = tLSClientHandshake;
                try {
                    Result.Companion companion2 = Result.Companion;
                    jobClose = tLSClientHandshake2.close();
                    anonymousClass1.L$0 = socket2;
                    anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
                    anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(byteWriteChannel2);
                    anonymousClass1.L$3 = SpillingKt.nullOutSpilledVariable(tLSConfig2);
                    anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(coroutineContext3);
                    anonymousClass1.L$5 = SpillingKt.nullOutSpilledVariable(tLSClientHandshake2);
                    anonymousClass1.L$6 = th;
                    anonymousClass1.I$0 = 0;
                    anonymousClass1.label = 2;
                    if (jobClose.join(anonymousClass1) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    th2 = th;
                    socket3 = socket2;
                    socket3.close();
                    Result.m8326constructorimpl(Unit.INSTANCE);
                    if (th2 instanceof ClosedSendChannelException) {
                        throw new TLSException("Negotiation failed due to EOS", th2);
                    }
                    throw th2;
                } catch (Throwable th6) {
                    th = th6;
                    th2 = th;
                    Result.Companion companion3 = Result.Companion;
                    Result.m8326constructorimpl(ResultKt.createFailure(th));
                }
            }
        } else {
            if (i2 != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            th2 = (Throwable) anonymousClass1.L$6;
            socket3 = (Socket) anonymousClass1.L$0;
            try {
                ResultKt.throwOnFailure(obj);
                socket3.close();
                Result.m8326constructorimpl(Unit.INSTANCE);
            } catch (Throwable th7) {
                th = th7;
                Result.Companion companion4 = Result.Companion;
                Result.m8326constructorimpl(ResultKt.createFailure(th));
            }
        }
        if (th2 instanceof ClosedSendChannelException) {
            throw new TLSException("Negotiation failed due to EOS", th2);
        }
        throw th2;
    }
}
