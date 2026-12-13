package io.ktor.client.engine.cio;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.network.selector.SelectorManager;
import io.ktor.network.sockets.BuildersKt;
import io.ktor.network.sockets.Socket;
import io.ktor.network.sockets.SocketAddress;
import io.ktor.network.sockets.SocketOptions;
import io.ktor.util.collections.ConcurrentMap;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.sync.Semaphore;
import kotlinx.coroutines.sync.SemaphoreKt;

/* JADX INFO: compiled from: ConnectionFactory.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class ConnectionFactory {
    public final int addressConnectionsLimit;
    public final ConcurrentMap<SocketAddress, Semaphore> addressLimit;
    public final Semaphore limit;
    public final SelectorManager selector;

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.ConnectionFactory$connect$1, reason: invalid class name */
    /* JADX INFO: compiled from: ConnectionFactory.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.ConnectionFactory", f = "ConnectionFactory.kt", l = {24, 27, 30}, m = "connect", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ConnectionFactory.this.connect(null, null, this);
        }
    }

    public ConnectionFactory(SelectorManager selector, int i, int i2) {
        Intrinsics.checkNotNullParameter(selector, "selector");
        this.selector = selector;
        this.addressConnectionsLimit = i2;
        this.limit = SemaphoreKt.Semaphore$default(i, 0, 2, null);
        this.addressLimit = new ConcurrentMap<>(0, 1, null);
    }

    /* JADX WARN: Code duplicated, block: B:35:0x00b6 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v3 */
    /* JADX WARN: Type inference failed for: r2v4, types: [io.ktor.network.sockets.SocketAddress, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r2v7 */
    /* JADX WARN: Type inference failed for: r7v0, types: [io.ktor.network.sockets.SocketAddress, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r7v1, types: [kotlinx.coroutines.sync.Semaphore] */
    /* JADX WARN: Type inference failed for: r7v15 */
    /* JADX WARN: Type inference failed for: r7v16 */
    /* JADX WARN: Type inference failed for: r7v18 */
    /* JADX WARN: Type inference failed for: r7v19 */
    /* JADX WARN: Type inference failed for: r7v3, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r7v6 */
    /* JADX WARN: Type inference failed for: r9v9, types: [io.ktor.network.sockets.TcpSocketBuilder] */
    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    public final Object connect(SocketAddress socketAddress, Function1<? super SocketOptions.TCPClientSocketOptions, Unit> function1, Continuation<? super Socket> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        ?? r7;
        ?? r2;
        Semaphore semaphore;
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
        Object objConnect = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = anonymousClass1.label;
        try {
            try {
                if (i2 != 0) {
                    if (i2 == 1) {
                        function1 = (Function1) anonymousClass1.L$1;
                        SocketAddress socketAddress2 = (SocketAddress) anonymousClass1.L$0;
                        ResultKt.throwOnFailure(objConnect);
                        r7 = socketAddress2;
                    } else if (i2 == 2) {
                        Semaphore semaphore2 = (Semaphore) anonymousClass1.L$2;
                        function1 = (Function1) anonymousClass1.L$1;
                        SocketAddress socketAddress3 = (SocketAddress) anonymousClass1.L$0;
                        ResultKt.throwOnFailure(objConnect);
                        r2 = socketAddress3;
                        semaphore = semaphore2;
                        ?? Tcp = BuildersKt.aSocket(this.selector).tcp();
                        anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(r2);
                        anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(function1);
                        anonymousClass1.L$2 = semaphore;
                        anonymousClass1.label = 3;
                        objConnect = Tcp.connect(r2, function1, anonymousClass1);
                        socketAddress = semaphore;
                        if (objConnect == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    } else {
                        if (i2 != 3) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        Semaphore semaphore3 = (Semaphore) anonymousClass1.L$2;
                        ResultKt.throwOnFailure(objConnect);
                        socketAddress = semaphore3;
                    }
                    return (Socket) objConnect;
                }
                ResultKt.throwOnFailure(objConnect);
                Semaphore semaphore4 = this.limit;
                anonymousClass1.L$0 = socketAddress;
                anonymousClass1.L$1 = function1;
                anonymousClass1.label = 1;
                r7 = socketAddress;
                if (semaphore4.acquire(anonymousClass1) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                Semaphore semaphore5 = (Semaphore) this.addressLimit.computeIfAbsent(r7, new Function0() { // from class: io.ktor.client.engine.cio.ConnectionFactory$$ExternalSyntheticLambda0
                    @Override // kotlin.jvm.functions.Function0
                    public final Object invoke() {
                        return ConnectionFactory.connect$lambda$1(this.f$0);
                    }
                });
                anonymousClass1.L$0 = r7;
                anonymousClass1.L$1 = function1;
                anonymousClass1.L$2 = semaphore5;
                anonymousClass1.label = 2;
                if (semaphore5.acquire(anonymousClass1) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                r2 = r7;
                semaphore = semaphore5;
                ?? Tcp2 = BuildersKt.aSocket(this.selector).tcp();
                anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(r2);
                anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(function1);
                anonymousClass1.L$2 = semaphore;
                anonymousClass1.label = 3;
                objConnect = Tcp2.connect(r2, function1, anonymousClass1);
                socketAddress = semaphore;
                if (objConnect == coroutine_suspended) {
                    return coroutine_suspended;
                }
                return (Socket) objConnect;
            } catch (Throwable th) {
                socketAddress.release();
                throw th;
            }
        } catch (Throwable th2) {
            this.limit.release();
            throw th2;
        }
    }

    public static final Semaphore connect$lambda$1(ConnectionFactory connectionFactory) {
        return SemaphoreKt.Semaphore$default(connectionFactory.addressConnectionsLimit, 0, 2, null);
    }

    public final void release(SocketAddress address) {
        Intrinsics.checkNotNullParameter(address, "address");
        Semaphore semaphore = this.addressLimit.get(address);
        if (semaphore != null) {
            semaphore.release();
        }
        this.limit.release();
    }
}
