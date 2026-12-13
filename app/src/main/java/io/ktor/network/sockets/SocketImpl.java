package io.ktor.network.sockets;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.network.selector.SelectInterest;
import io.ktor.network.selector.SelectorManager;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.channels.SocketChannel;
import kotlin.ResultKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SocketImpl.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class SocketImpl<S extends SocketChannel> extends NIOSocketImpl<S> implements Socket {
    public final S channel;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SocketImpl(S channel, SelectorManager selector, SocketOptions.TCPClientSocketOptions tCPClientSocketOptions) {
        super(channel, selector, null, tCPClientSocketOptions);
        Intrinsics.checkNotNullParameter(channel, "channel");
        Intrinsics.checkNotNullParameter(selector, "selector");
        this.channel = channel;
        if (getChannel().isBlocking()) {
            throw new IllegalArgumentException("Channel need to be configured as non-blocking.");
        }
    }

    @Override // io.ktor.network.sockets.NIOSocketImpl, io.ktor.network.selector.Selectable
    public S getChannel() {
        return this.channel;
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object connect$ktor_network(java.net.SocketAddress socketAddress, Continuation<? super Socket> continuation) throws Throwable {
        SocketImpl$connect$1 socketImpl$connect$1;
        if (continuation instanceof SocketImpl$connect$1) {
            socketImpl$connect$1 = (SocketImpl$connect$1) continuation;
            int i = socketImpl$connect$1.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                socketImpl$connect$1.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                socketImpl$connect$1 = new SocketImpl$connect$1(this, continuation);
            }
        } else {
            socketImpl$connect$1 = new SocketImpl$connect$1(this, continuation);
        }
        Object obj = socketImpl$connect$1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = socketImpl$connect$1.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            if (getChannel().connect(socketAddress)) {
                return this;
            }
            wantConnect(true);
            SelectorManager selector = getSelector();
            SelectInterest selectInterest = SelectInterest.CONNECT;
            socketImpl$connect$1.L$0 = SpillingKt.nullOutSpilledVariable(socketAddress);
            socketImpl$connect$1.label = 1;
            if (selector.select(this, selectInterest, socketImpl$connect$1) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 1 && i2 != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            socketAddress = (java.net.SocketAddress) socketImpl$connect$1.L$0;
            ResultKt.throwOnFailure(obj);
        }
        while (true) {
            if (getChannel().finishConnect()) {
                if (inetSelfConnect()) {
                    if (JavaSocketOptionsKt.getJava7NetworkApisAvailable()) {
                        getChannel().close();
                    } else {
                        getChannel().socket().close();
                    }
                } else {
                    wantConnect(false);
                    return this;
                }
            } else {
                wantConnect(true);
                SelectorManager selector2 = getSelector();
                SelectInterest selectInterest2 = SelectInterest.CONNECT;
                socketImpl$connect$1.L$0 = SpillingKt.nullOutSpilledVariable(socketAddress);
                socketImpl$connect$1.label = 2;
                if (selector2.select(this, selectInterest2, socketImpl$connect$1) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            }
        }
    }

    public final void wantConnect(boolean z) {
        interestOp(SelectInterest.CONNECT, z);
    }

    public final boolean inetSelfConnect() throws IOException {
        java.net.SocketAddress localSocketAddress;
        java.net.SocketAddress remoteSocketAddress;
        String hostAddress;
        InetAddress address;
        InetAddress address2;
        String hostAddress2;
        InetAddress address3;
        if (JavaSocketOptionsKt.getJava7NetworkApisAvailable()) {
            localSocketAddress = getChannel().getLocalAddress();
        } else {
            localSocketAddress = getChannel().socket().getLocalSocketAddress();
        }
        if (JavaSocketOptionsKt.getJava7NetworkApisAvailable()) {
            remoteSocketAddress = getChannel().getRemoteAddress();
        } else {
            remoteSocketAddress = getChannel().socket().getRemoteSocketAddress();
        }
        if (localSocketAddress == null || remoteSocketAddress == null) {
            throw new IllegalStateException("localAddress and remoteAddress should not be null.");
        }
        java.net.InetSocketAddress inetSocketAddress = localSocketAddress instanceof java.net.InetSocketAddress ? (java.net.InetSocketAddress) localSocketAddress : null;
        java.net.InetSocketAddress inetSocketAddress2 = remoteSocketAddress instanceof java.net.InetSocketAddress ? (java.net.InetSocketAddress) remoteSocketAddress : null;
        if (inetSocketAddress == null && inetSocketAddress2 == null) {
            return false;
        }
        String str = "";
        if (inetSocketAddress == null || (address3 = inetSocketAddress.getAddress()) == null || (hostAddress = address3.getHostAddress()) == null) {
            hostAddress = "";
        }
        if (inetSocketAddress2 != null && (address2 = inetSocketAddress2.getAddress()) != null && (hostAddress2 = address2.getHostAddress()) != null) {
            str = hostAddress2;
        }
        boolean zIsAnyLocalAddress = (inetSocketAddress2 == null || (address = inetSocketAddress2.getAddress()) == null) ? false : address.isAnyLocalAddress();
        if (Intrinsics.areEqual(inetSocketAddress != null ? Integer.valueOf(inetSocketAddress.getPort()) : null, inetSocketAddress2 != null ? Integer.valueOf(inetSocketAddress2.getPort()) : null)) {
            return zIsAnyLocalAddress || Intrinsics.areEqual(hostAddress, str);
        }
        return false;
    }
}
