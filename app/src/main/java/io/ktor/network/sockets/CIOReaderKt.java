package io.ktor.network.sockets;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverLogin;
import io.ktor.network.selector.SelectInterest;
import io.ktor.network.selector.Selectable;
import io.ktor.network.selector.SelectorManager;
import io.ktor.utils.io.ByteChannel;
import io.ktor.utils.io.ByteWriteChannel;
import io.ktor.utils.io.ByteWriteChannelOperationsKt;
import io.ktor.utils.io.ByteWriteChannelOperations_jvmKt;
import io.ktor.utils.io.WriterJob;
import io.ktor.utils.io.WriterScope;
import io.ktor.utils.io.pool.ObjectPool;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref$IntRef;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: CIOReader.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class CIOReaderKt {

    /* JADX INFO: renamed from: io.ktor.network.sockets.CIOReaderKt$readFrom$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: CIOReader.kt */
    @DebugMetadata(c = "io.ktor.network.sockets.CIOReaderKt", f = "CIOReader.kt", l = {133}, m = "readFrom", v = 1)
    public static final class C00531 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public C00531(Continuation<? super C00531> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return CIOReaderKt.readFrom(null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.network.sockets.CIOReaderKt$attachForReadingImpl$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: CIOReader.kt */
    @DebugMetadata(c = "io.ktor.network.sockets.CIOReaderKt$attachForReadingImpl$1", f = "CIOReader.kt", l = {42, 44, 42, 44, 55}, m = "invokeSuspend", v = 1)
    public static final class C00521 extends SuspendLambda implements Function2<WriterScope, Continuation<? super Unit>, Object> {
        public final /* synthetic */ ByteBuffer $buffer;
        public final /* synthetic */ ByteChannel $channel;
        public final /* synthetic */ ReadableByteChannel $nioChannel;
        public final /* synthetic */ ObjectPool<ByteBuffer> $pool;
        public final /* synthetic */ Selectable $selectable;
        public final /* synthetic */ SelectorManager $selector;
        public final /* synthetic */ SocketOptions.TCPClientSocketOptions $socketOptions;
        public int I$0;
        public int I$1;
        public /* synthetic */ Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public Object L$6;
        public Object L$7;
        public Object L$8;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public C00521(SocketOptions.TCPClientSocketOptions tCPClientSocketOptions, ByteChannel byteChannel, Selectable selectable, ByteBuffer byteBuffer, ObjectPool<ByteBuffer> objectPool, ReadableByteChannel readableByteChannel, SelectorManager selectorManager, Continuation<? super C00521> continuation) {
            super(2, continuation);
            this.$socketOptions = tCPClientSocketOptions;
            this.$channel = byteChannel;
            this.$selectable = selectable;
            this.$buffer = byteBuffer;
            this.$pool = objectPool;
            this.$nioChannel = readableByteChannel;
            this.$selector = selectorManager;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            C00521 c00521 = new C00521(this.$socketOptions, this.$channel, this.$selectable, this.$buffer, this.$pool, this.$nioChannel, this.$selector, continuation);
            c00521.L$0 = obj;
            return c00521;
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(WriterScope writerScope, Continuation<? super Unit> continuation) {
            return ((C00521) create(writerScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:60:0x01d2 A[Catch: all -> 0x0068, TryCatch #2 {all -> 0x0068, blocks: (B:58:0x01ca, B:60:0x01d2, B:64:0x0208, B:69:0x0246, B:71:0x024a, B:17:0x0062, B:22:0x008f), top: B:103:0x0012, outer: #0 }] */
        /* JADX WARN: Code duplicated, block: B:62:0x01f5 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:63:0x01f6  */
        /* JADX WARN: Code duplicated, block: B:66:0x0231 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:68:0x0245  */
        /* JADX WARN: Code duplicated, block: B:71:0x024a A[Catch: all -> 0x0068, TRY_LEAVE, TryCatch #2 {all -> 0x0068, blocks: (B:58:0x01ca, B:60:0x01d2, B:64:0x0208, B:69:0x0246, B:71:0x024a, B:17:0x0062, B:22:0x008f), top: B:103:0x0012, outer: #0 }] */
        /* JADX WARN: Code duplicated, block: B:91:0x02c7  */
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r11v0 */
        /* JADX WARN: Type inference failed for: r11v13 */
        /* JADX WARN: Type inference failed for: r11v23 */
        /* JADX WARN: Type inference failed for: r11v26 */
        /* JADX WARN: Type inference failed for: r11v27 */
        /* JADX WARN: Type inference failed for: r11v4 */
        /* JADX WARN: Type inference failed for: r11v6, types: [java.lang.Object] */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:55:0x01c1 -> B:41:0x0133). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:87:0x02ba -> B:89:0x02bd). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:91:0x02c7 -> B:58:0x01ca). Please report as a decompilation issue!!! */
        /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
            jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
            	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
            	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
            	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
            */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final java.lang.Object invokeSuspend(java.lang.Object r23) {
            /*
                Method dump skipped, instruction units count: 760
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: io.ktor.network.sockets.CIOReaderKt.C00521.invokeSuspend(java.lang.Object):java.lang.Object");
        }
    }

    public static final WriterJob attachForReadingImpl(CoroutineScope coroutineScope, ByteChannel channel, ReadableByteChannel nioChannel, Selectable selectable, SelectorManager selector, ObjectPool<ByteBuffer> pool, SocketOptions.TCPClientSocketOptions tCPClientSocketOptions) {
        Intrinsics.checkNotNullParameter(coroutineScope, "<this>");
        Intrinsics.checkNotNullParameter(channel, "channel");
        Intrinsics.checkNotNullParameter(nioChannel, "nioChannel");
        Intrinsics.checkNotNullParameter(selectable, "selectable");
        Intrinsics.checkNotNullParameter(selector, "selector");
        Intrinsics.checkNotNullParameter(pool, "pool");
        return ByteWriteChannelOperationsKt.writer(coroutineScope, Dispatchers.getIO().plus(new CoroutineName("cio-from-nio-reader")), channel, new C00521(tCPClientSocketOptions, channel, selectable, pool.borrow(), pool, nioChannel, selector, null));
    }

    /* JADX INFO: renamed from: io.ktor.network.sockets.CIOReaderKt$attachForReadingDirectImpl$1, reason: invalid class name */
    /* JADX INFO: compiled from: CIOReader.kt */
    @DebugMetadata(c = "io.ktor.network.sockets.CIOReaderKt$attachForReadingDirectImpl$1", f = "CIOReader.kt", l = {96, SteammessagesClientserverLogin.CMsgClientLogon.EMBEDDED_CLIENT_SECRET_FIELD_NUMBER, SteammessagesClientserverLogin.CMsgClientLogon.ACCESS_TOKEN_FIELD_NUMBER, SteammessagesClientserverLogin.CMsgClientLogon.IS_CHROME_OS_FIELD_NUMBER, 96, SteammessagesClientserverLogin.CMsgClientLogon.EMBEDDED_CLIENT_SECRET_FIELD_NUMBER, SteammessagesClientserverLogin.CMsgClientLogon.ACCESS_TOKEN_FIELD_NUMBER, SteammessagesClientserverLogin.CMsgClientLogon.IS_CHROME_OS_FIELD_NUMBER}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass1 extends SuspendLambda implements Function2<WriterScope, Continuation<? super Unit>, Object> {
        public final /* synthetic */ ByteChannel $channel;
        public final /* synthetic */ ReadableByteChannel $nioChannel;
        public final /* synthetic */ Selectable $selectable;
        public final /* synthetic */ SelectorManager $selector;
        public final /* synthetic */ SocketOptions.TCPClientSocketOptions $socketOptions;
        public int I$0;
        public int I$1;
        public int I$2;
        public /* synthetic */ Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public Object L$6;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass1(Selectable selectable, SocketOptions.TCPClientSocketOptions tCPClientSocketOptions, ByteChannel byteChannel, ReadableByteChannel readableByteChannel, SelectorManager selectorManager, Continuation<? super AnonymousClass1> continuation) {
            super(2, continuation);
            this.$selectable = selectable;
            this.$socketOptions = tCPClientSocketOptions;
            this.$channel = byteChannel;
            this.$nioChannel = readableByteChannel;
            this.$selector = selectorManager;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            AnonymousClass1 anonymousClass1 = new AnonymousClass1(this.$selectable, this.$socketOptions, this.$channel, this.$nioChannel, this.$selector, continuation);
            anonymousClass1.L$0 = obj;
            return anonymousClass1;
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(WriterScope writerScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) create(writerScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:57:0x01e7 A[Catch: all -> 0x00cf, PHI: r1 r2 r3 r4 r5 r6 r7 r8 r12
          0x01e7: PHI (r1v16 int) = (r1v7 int), (r1v14 int), (r1v17 int) binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE]
          0x01e7: PHI (r2v14 int) = (r2v4 int), (r2v12 int), (r2v15 int) binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE]
          0x01e7: PHI (r3v15 int) = (r3v4 int), (r3v13 int), (r3v16 int) binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE]
          0x01e7: PHI (r4v19 io.ktor.network.selector.SelectorManager) = 
          (r4v4 io.ktor.network.selector.SelectorManager)
          (r4v17 io.ktor.network.selector.SelectorManager)
          (r4v20 io.ktor.network.selector.SelectorManager)
         binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE]
          0x01e7: PHI (r5v20 io.ktor.network.selector.Selectable) = 
          (r5v5 io.ktor.network.selector.Selectable)
          (r5v18 io.ktor.network.selector.Selectable)
          (r5v21 io.ktor.network.selector.Selectable)
         binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE]
          0x01e7: PHI (r6v20 java.nio.channels.ReadableByteChannel) = 
          (r6v5 java.nio.channels.ReadableByteChannel)
          (r6v18 java.nio.channels.ReadableByteChannel)
          (r6v21 java.nio.channels.ReadableByteChannel)
         binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE]
          0x01e7: PHI (r7v21 io.ktor.utils.io.ByteChannel) = (r7v5 io.ktor.utils.io.ByteChannel), (r7v19 io.ktor.utils.io.ByteChannel), (r7v22 io.ktor.utils.io.ByteChannel) binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE]
          0x01e7: PHI (r8v21 io.ktor.network.util.Timeout) = (r8v7 io.ktor.network.util.Timeout), (r8v19 io.ktor.network.util.Timeout), (r8v22 io.ktor.network.util.Timeout) binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE]
          0x01e7: PHI (r12v15 io.ktor.network.util.Timeout) = (r12v2 io.ktor.network.util.Timeout), (r12v13 io.ktor.network.util.Timeout), (r12v16 io.ktor.network.util.Timeout) binds: [B:29:0x0113, B:64:0x0239, B:55:0x01e4] A[DONT_GENERATE, DONT_INLINE], TryCatch #3 {all -> 0x00cf, blocks: (B:87:0x02e7, B:42:0x0174, B:44:0x017c, B:46:0x0186, B:50:0x01b2, B:52:0x01ba, B:54:0x01c1, B:57:0x01e7, B:60:0x020d, B:63:0x0233, B:66:0x023d, B:92:0x02f3, B:93:0x02f6, B:95:0x02fe, B:104:0x0325, B:89:0x02ed, B:90:0x02f0, B:21:0x00ca, B:26:0x00f0, B:29:0x0113, B:32:0x0134, B:35:0x0144, B:37:0x0150, B:40:0x015c, B:7:0x0035, B:84:0x02dd, B:78:0x0298, B:81:0x02ba, B:86:0x02e5, B:67:0x0240, B:71:0x0268, B:73:0x0270, B:75:0x0276, B:12:0x005b, B:15:0x007e, B:18:0x00a0), top: B:117:0x000c, inners: #1 }] */
        /* JADX WARN: Code duplicated, block: B:59:0x020c A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:62:0x0232 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:65:0x023b  */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:52:0x01ba -> B:88:0x02ea). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:53:0x01bf -> B:88:0x02ea). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:64:0x0239 -> B:57:0x01e7). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:65:0x023b -> B:88:0x02ea). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:73:0x0270 -> B:86:0x02e5). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:74:0x0274 -> B:86:0x02e5). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:82:0x02da -> B:84:0x02dd). Please report as a decompilation issue!!! */
        /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
            jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
            	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
            	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
            	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
            */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final java.lang.Object invokeSuspend(java.lang.Object r14) {
            /*
                Method dump skipped, instruction units count: 860
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: io.ktor.network.sockets.CIOReaderKt.AnonymousClass1.invokeSuspend(java.lang.Object):java.lang.Object");
        }
    }

    public static final WriterJob attachForReadingDirectImpl(CoroutineScope coroutineScope, ByteChannel channel, ReadableByteChannel nioChannel, Selectable selectable, SelectorManager selector, SocketOptions.TCPClientSocketOptions tCPClientSocketOptions) {
        Intrinsics.checkNotNullParameter(coroutineScope, "<this>");
        Intrinsics.checkNotNullParameter(channel, "channel");
        Intrinsics.checkNotNullParameter(nioChannel, "nioChannel");
        Intrinsics.checkNotNullParameter(selectable, "selectable");
        Intrinsics.checkNotNullParameter(selector, "selector");
        return ByteWriteChannelOperationsKt.writer(coroutineScope, Dispatchers.getIO().plus(new CoroutineName("cio-from-nio-reader")), channel, new AnonymousClass1(selectable, tCPClientSocketOptions, channel, nioChannel, selector, null));
    }

    /* JADX WARN: Code duplicated, block: B:8:0x0014  */
    public static final Object readFrom(ByteWriteChannel byteWriteChannel, final ReadableByteChannel readableByteChannel, Continuation<? super Integer> continuation) throws Throwable {
        C00531 c00531;
        Ref$IntRef ref$IntRef;
        if (continuation instanceof C00531) {
            c00531 = (C00531) continuation;
            int i = c00531.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00531.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00531 = new C00531(continuation);
            }
        } else {
            c00531 = new C00531(continuation);
        }
        C00531 c00532 = c00531;
        Object obj = c00532.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00532.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            final Ref$IntRef ref$IntRef2 = new Ref$IntRef();
            Function1 function1 = new Function1() { // from class: io.ktor.network.sockets.CIOReaderKt$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj2) {
                    return CIOReaderKt.readFrom$lambda$0(ref$IntRef2, readableByteChannel, (ByteBuffer) obj2);
                }
            };
            c00532.L$0 = SpillingKt.nullOutSpilledVariable(byteWriteChannel);
            c00532.L$1 = SpillingKt.nullOutSpilledVariable(readableByteChannel);
            c00532.L$2 = ref$IntRef2;
            c00532.label = 1;
            if (ByteWriteChannelOperations_jvmKt.write$default(byteWriteChannel, 0, function1, c00532, 1, null) == coroutine_suspended) {
                return coroutine_suspended;
            }
            ref$IntRef = ref$IntRef2;
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ref$IntRef = (Ref$IntRef) c00532.L$2;
            ResultKt.throwOnFailure(obj);
        }
        return Boxing.boxInt(ref$IntRef.element);
    }

    public static final Unit readFrom$lambda$0(Ref$IntRef ref$IntRef, ReadableByteChannel readableByteChannel, ByteBuffer buffer) {
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        ref$IntRef.element = readableByteChannel.read(buffer);
        return Unit.INSTANCE;
    }

    public static final Object selectForRead(Selectable selectable, SelectorManager selectorManager, Continuation<? super Unit> continuation) {
        SelectInterest selectInterest = SelectInterest.READ;
        selectable.interestOp(selectInterest, true);
        Object objSelect = selectorManager.select(selectable, selectInterest, continuation);
        return objSelect == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objSelect : Unit.INSTANCE;
    }
}
