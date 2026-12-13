package io.ktor.network.sockets;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.network.selector.SelectorManager;
import java.io.Closeable;
import java.lang.reflect.InvocationTargetException;
import java.net.ProtocolFamily;
import java.net.StandardProtocolFamily;
import java.nio.channels.SocketChannel;
import java.nio.channels.spi.SelectorProvider;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ConnectUtilsJvm.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class ConnectUtilsJvmKt {

    /* JADX INFO: renamed from: io.ktor.network.sockets.ConnectUtilsJvmKt$tcpConnect$1, reason: invalid class name */
    /* JADX INFO: compiled from: ConnectUtilsJvm.kt */
    @DebugMetadata(c = "io.ktor.network.sockets.ConnectUtilsJvmKt", f = "ConnectUtilsJvm.kt", l = {21}, m = "tcpConnect", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public int I$0;
        public int I$1;
        public int I$2;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public Object L$6;
        public Object L$7;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ConnectUtilsJvmKt.tcpConnect(null, null, null, this);
        }
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object tcpConnect(SelectorManager selectorManager, SocketAddress socketAddress, SocketOptions.TCPClientSocketOptions tCPClientSocketOptions, Continuation<? super Socket> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        Closeable closeable;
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
            SocketChannel socketChannelOpenSocketChannelFor = openSocketChannelFor(selectorManager.getProvider(), socketAddress);
            try {
                if (socketAddress instanceof InetSocketAddress) {
                    Intrinsics.checkNotNull(socketChannelOpenSocketChannelFor);
                    JavaSocketOptionsKt.assignOptions(socketChannelOpenSocketChannelFor, tCPClientSocketOptions);
                }
                Intrinsics.checkNotNull(socketChannelOpenSocketChannelFor);
                JavaSocketOptionsKt.nonBlocking(socketChannelOpenSocketChannelFor);
                SocketImpl socketImpl = new SocketImpl(socketChannelOpenSocketChannelFor, selectorManager, tCPClientSocketOptions);
                java.net.SocketAddress javaAddress = JavaSocketAddressUtilsKt.toJavaAddress(socketAddress);
                anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(selectorManager);
                anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(socketAddress);
                anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(tCPClientSocketOptions);
                anonymousClass1.L$3 = SpillingKt.nullOutSpilledVariable(selectorManager);
                anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(socketChannelOpenSocketChannelFor);
                anonymousClass1.L$5 = socketChannelOpenSocketChannelFor;
                anonymousClass1.L$6 = socketImpl;
                anonymousClass1.L$7 = SpillingKt.nullOutSpilledVariable(socketImpl);
                anonymousClass1.I$0 = 0;
                anonymousClass1.I$1 = 0;
                anonymousClass1.I$2 = 0;
                anonymousClass1.label = 1;
                return socketImpl.connect$ktor_network(javaAddress, anonymousClass1) == coroutine_suspended ? coroutine_suspended : socketImpl;
            } catch (Throwable th) {
                th = th;
                closeable = socketChannelOpenSocketChannelFor;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            SocketImpl socketImpl2 = (SocketImpl) anonymousClass1.L$6;
            closeable = (Closeable) anonymousClass1.L$5;
            try {
                ResultKt.throwOnFailure(obj);
                return socketImpl2;
            } catch (Throwable th2) {
                th = th2;
            }
        }
        closeable.close();
        throw th;
    }

    public static final SocketChannel openSocketChannelFor(SelectorProvider selectorProvider, SocketAddress address) throws IllegalAccessException, InvocationTargetException {
        Intrinsics.checkNotNullParameter(selectorProvider, "<this>");
        Intrinsics.checkNotNullParameter(address, "address");
        if (address instanceof InetSocketAddress) {
            return selectorProvider.openSocketChannel();
        }
        if (!(address instanceof UnixSocketAddress)) {
            throw new NoWhenBranchMatchedException();
        }
        Object objInvoke = SelectorProvider.class.getMethod("openSocketChannel", ProtocolFamily.class).invoke(selectorProvider, StandardProtocolFamily.valueOf("UNIX"));
        Intrinsics.checkNotNull(objInvoke, "null cannot be cast to non-null type java.nio.channels.SocketChannel");
        return (SocketChannel) objInvoke;
    }
}
