package io.ktor.network.tls;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.network.sockets.Connection;
import io.ktor.network.sockets.Socket;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteWriteChannel;
import io.ktor.utils.io.ByteWriteChannelOperationsKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function1;

/* JADX INFO: compiled from: TLSCommon.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class TLSCommonKt {

    /* JADX INFO: renamed from: io.ktor.network.tls.TLSCommonKt$tls$3, reason: invalid class name */
    /* JADX INFO: compiled from: TLSCommon.kt */
    @DebugMetadata(c = "io.ktor.network.tls.TLSCommonKt", f = "TLSCommon.kt", l = {47}, m = "tls", v = 1)
    public static final class AnonymousClass3 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass3(Continuation<? super AnonymousClass3> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return TLSCommonKt.tls((Connection) null, (CoroutineContext) null, (TLSConfig) null, this);
        }
    }

    /* JADX WARN: Code duplicated, block: B:8:0x0014  */
    public static final Object tls(Connection connection, CoroutineContext coroutineContext, TLSConfig tLSConfig, Continuation<? super Socket> continuation) throws Throwable {
        AnonymousClass3 anonymousClass3;
        if (continuation instanceof AnonymousClass3) {
            anonymousClass3 = (AnonymousClass3) continuation;
            int i = anonymousClass3.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                anonymousClass3.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                anonymousClass3 = new AnonymousClass3(continuation);
            }
        } else {
            anonymousClass3 = new AnonymousClass3(continuation);
        }
        AnonymousClass3 anonymousClass4 = anonymousClass3;
        Object objOpenTLSSession = anonymousClass4.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = anonymousClass4.label;
        try {
            if (i2 == 0) {
                ResultKt.throwOnFailure(objOpenTLSSession);
                Socket socket = connection.getSocket();
                ByteReadChannel input = connection.getInput();
                ByteWriteChannel output = connection.getOutput();
                anonymousClass4.L$0 = connection;
                anonymousClass4.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext);
                anonymousClass4.L$2 = SpillingKt.nullOutSpilledVariable(tLSConfig);
                anonymousClass4.label = 1;
                objOpenTLSSession = TLSClientSessionJvmKt.openTLSSession(socket, input, output, tLSConfig, coroutineContext, anonymousClass4);
                if (objOpenTLSSession == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i2 != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                connection = (Connection) anonymousClass4.L$0;
                ResultKt.throwOnFailure(objOpenTLSSession);
            }
            return (Socket) objOpenTLSSession;
        } catch (Throwable th) {
            connection.getInput().cancel(th);
            ByteWriteChannelOperationsKt.close(connection.getOutput(), th);
            connection.getSocket().close();
            throw th;
        }
    }

    public static final Object tls(Connection connection, CoroutineContext coroutineContext, Function1<? super TLSConfigBuilder, Unit> function1, Continuation<? super Socket> continuation) {
        TLSConfigBuilder tLSConfigBuilder = new TLSConfigBuilder();
        function1.invoke(tLSConfigBuilder);
        return tls(connection, coroutineContext, tLSConfigBuilder.build(), continuation);
    }
}
