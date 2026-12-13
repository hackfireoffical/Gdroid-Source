package io.ktor.utils.io;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverLogin;
import io.ktor.utils.io.charsets.TooLongLineException;
import io.ktor.utils.io.core.BuffersKt;
import io.ktor.utils.io.core.BytePacketBuilderKt;
import io.ktor.utils.io.core.ByteReadPacketKt;
import io.ktor.utils.io.core.InputKt;
import java.io.EOFException;
import java.io.IOException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.io.Buffer;
import kotlinx.io.ByteStringsKt;
import kotlinx.io.Sink;
import kotlinx.io.Source;
import kotlinx.io.Utf8Kt;
import kotlinx.io.bytestring.ByteString;
import org.tukaani.xz.common.Util;

/* JADX INFO: compiled from: ByteReadChannelOperations.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class ByteReadChannelOperationsKt {

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$copyAndClose$1, reason: invalid class name */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {132, 133, 142, 142}, m = "copyAndClose", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public long J$0;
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
            return ByteReadChannelOperationsKt.copyAndClose(null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$copyTo$2, reason: invalid class name */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {190, 194, 201, 201}, m = "copyTo", v = 1)
    public static final class AnonymousClass2 extends ContinuationImpl {
        public long J$0;
        public long J$1;
        public long J$2;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass2(Continuation<? super AnonymousClass2> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.copyTo(null, null, 0L, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$discard$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {393}, m = "discard", v = 1)
    public static final class C00691 extends ContinuationImpl {
        public long J$0;
        public long J$1;
        public Object L$0;
        public int label;
        public /* synthetic */ Object result;

        public C00691(Continuation<? super C00691> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.discard(null, 0L, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$peek$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {618}, m = "peek", v = 1)
    public static final class C00701 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public int label;
        public /* synthetic */ Object result;

        public C00701(Continuation<? super C00701> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.peek(null, 0, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$readAvailable$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {259}, m = "readAvailable", v = 1)
    public static final class C00711 extends ContinuationImpl {
        public int I$0;
        public int I$1;
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00711(Continuation<? super C00711> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.readAvailable(null, null, 0, 0, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$readBuffer$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {SteammessagesClientserverLogin.CMsgClientLogon.SUPPORTS_RATE_LIMIT_RESPONSE_FIELD_NUMBER}, m = "readBuffer", v = 1)
    public static final class C00721 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00721(Continuation<? super C00721> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.readBuffer(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$readByte$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {45}, m = "readByte", v = 1)
    public static final class C00731 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00731(Continuation<? super C00731> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.readByte(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$readPacket$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {368}, m = "readPacket", v = 1)
    public static final class C00741 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00741(Continuation<? super C00741> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.readPacket(null, 0, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$readRemaining$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {219}, m = "readRemaining", v = 1)
    public static final class C00751 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00751(Continuation<? super C00751> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.readRemaining(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$skipIfFound$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {598, 599}, m = "skipIfFound", v = 1)
    public static final class C00771 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00771(Continuation<? super C00771> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.skipIfFound(null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$toByteArray$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt", f = "ByteReadChannelOperations.kt", l = {39}, m = "toByteArray", v = 1)
    public static final class C00781 extends ContinuationImpl {
        public Object L$0;
        public int label;
        public /* synthetic */ Object result;

        public C00781(Continuation<? super C00781> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return ByteReadChannelOperationsKt.toByteArray(null, this);
        }
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object toByteArray(ByteReadChannel byteReadChannel, Continuation<? super byte[]> continuation) throws Throwable {
        C00781 c00781;
        if (continuation instanceof C00781) {
            c00781 = (C00781) continuation;
            int i = c00781.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00781.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00781 = new C00781(continuation);
            }
        } else {
            c00781 = new C00781(continuation);
        }
        Object buffer = c00781.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00781.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(buffer);
            c00781.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
            c00781.label = 1;
            buffer = readBuffer(byteReadChannel, c00781);
            if (buffer == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(buffer);
        }
        return BuffersKt.readBytes$default((Buffer) buffer, 0, 1, null);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object readByte(ByteReadChannel byteReadChannel, Continuation<? super Byte> continuation) throws Throwable {
        C00731 c00731;
        Source readBuffer;
        Source source;
        if (continuation instanceof C00731) {
            c00731 = (C00731) continuation;
            int i = c00731.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00731.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00731 = new C00731(continuation);
            }
        } else {
            c00731 = new C00731(continuation);
        }
        Object obj = c00731.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00731.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            readBuffer = byteReadChannel.getReadBuffer();
            if (readBuffer.exhausted()) {
                c00731.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                c00731.L$1 = readBuffer;
                c00731.label = 1;
                Object objAwaitContent$default = ByteReadChannel.awaitContent$default(byteReadChannel, 0, c00731, 1, null);
                if (objAwaitContent$default == coroutine_suspended) {
                    return coroutine_suspended;
                }
                obj = objAwaitContent$default;
                source = readBuffer;
            }
            return Boxing.boxByte(readBuffer.readByte());
        }
        if (i2 != 1) {
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        source = (Source) c00731.L$1;
        ResultKt.throwOnFailure(obj);
        if (!((Boolean) obj).booleanValue()) {
            throw new EOFException("Not enough data available");
        }
        readBuffer = source;
        return Boxing.boxByte(readBuffer.readByte());
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object readBuffer(ByteReadChannel byteReadChannel, Continuation<? super Buffer> continuation) throws Throwable {
        C00721 c00721;
        Buffer buffer;
        if (continuation instanceof C00721) {
            c00721 = (C00721) continuation;
            int i = c00721.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00721.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00721 = new C00721(continuation);
            }
        } else {
            c00721 = new C00721(continuation);
        }
        Object obj = c00721.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00721.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            buffer = new Buffer();
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            Buffer buffer2 = (Buffer) c00721.L$1;
            ByteReadChannel byteReadChannel2 = (ByteReadChannel) c00721.L$0;
            ResultKt.throwOnFailure(obj);
            buffer = buffer2;
            byteReadChannel = byteReadChannel2;
        }
        while (!byteReadChannel.isClosedForRead()) {
            buffer.transferFrom(byteReadChannel.getReadBuffer());
            c00721.L$0 = byteReadChannel;
            c00721.L$1 = buffer;
            c00721.label = 1;
            if (ByteReadChannel.awaitContent$default(byteReadChannel, 0, c00721, 1, null) == coroutine_suspended) {
                return coroutine_suspended;
            }
        }
        Throwable closedCause = byteReadChannel.getClosedCause();
        if (closedCause == null) {
            return buffer;
        }
        throw closedCause;
    }

    /* JADX WARN: Code duplicated, block: B:29:0x0084 A[Catch: all -> 0x00b5, TRY_LEAVE, TryCatch #0 {all -> 0x00b5, blocks: (B:27:0x007e, B:29:0x0084, B:38:0x00bb, B:46:0x00de), top: B:55:0x007e }] */
    /* JADX WARN: Code duplicated, block: B:31:0x009f A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:32:0x00a0  */
    /* JADX WARN: Code duplicated, block: B:35:0x00b4 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r11v0 */
    /* JADX WARN: Type inference failed for: r11v2 */
    /* JADX WARN: Type inference failed for: r13v0, types: [io.ktor.utils.io.ByteReadChannel] */
    /* JADX WARN: Type inference failed for: r13v1 */
    /* JADX WARN: Type inference failed for: r13v11 */
    /* JADX WARN: Type inference failed for: r13v12 */
    /* JADX WARN: Type inference failed for: r13v13 */
    /* JADX WARN: Type inference failed for: r13v14 */
    /* JADX WARN: Type inference failed for: r13v15, types: [long] */
    /* JADX WARN: Type inference failed for: r13v2, types: [long] */
    /* JADX WARN: Type inference failed for: r13v23 */
    /* JADX WARN: Type inference failed for: r13v24 */
    /* JADX WARN: Type inference failed for: r13v25 */
    /* JADX WARN: Type inference failed for: r13v26 */
    /* JADX WARN: Type inference failed for: r13v27 */
    /* JADX WARN: Type inference failed for: r13v5, types: [long] */
    /* JADX WARN: Type inference failed for: r13v6, types: [io.ktor.utils.io.ByteReadChannel, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r13v7 */
    /* JADX WARN: Type inference failed for: r14v1, types: [io.ktor.utils.io.ByteWriteChannel, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r14v2 */
    /* JADX WARN: Type inference failed for: r14v7 */
    /* JADX WARN: Type inference failed for: r2v0, types: [int] */
    /* JADX WARN: Type inference failed for: r2v1 */
    /* JADX WARN: Type inference failed for: r2v12 */
    /* JADX WARN: Type inference failed for: r2v13 */
    /* JADX WARN: Type inference failed for: r2v14 */
    /* JADX WARN: Type inference failed for: r2v2, types: [io.ktor.utils.io.ByteWriteChannel, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r2v3, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r2v4 */
    /* JADX WARN: Type inference failed for: r2v6 */
    /* JADX WARN: Type inference failed for: r2v7 */
    /* JADX WARN: Type inference failed for: r7v1, types: [io.ktor.utils.io.ByteReadChannel, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r7v14 */
    /* JADX WARN: Type inference failed for: r7v15 */
    /* JADX WARN: Type inference failed for: r7v16 */
    /* JADX WARN: Type inference failed for: r7v2 */
    /* JADX WARN: Type inference failed for: r7v3, types: [io.ktor.utils.io.ByteReadChannel, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r7v4, types: [long] */
    /* JADX WARN: Type inference failed for: r7v5 */
    /* JADX WARN: Type inference failed for: r7v7 */
    /* JADX WARN: Type inference failed for: r7v8 */
    /* JADX WARN: Type inference failed for: r7v9 */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:34:0x00b2 -> B:20:0x0063). Please report as a decompilation issue!!! */
    /*  JADX ERROR: StackOverflowError in pass: RegionMakerVisitor
        java.lang.StackOverflowError
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:731)
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:749)
        */
    public static final java.lang.Object copyAndClose(io.ktor.utils.io.ByteReadChannel r13, io.ktor.utils.io.ByteWriteChannel r14, kotlin.coroutines.Continuation<? super java.lang.Long> r15) {
        /*
            Method dump skipped, instruction units count: 258
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.utils.io.ByteReadChannelOperationsKt.copyAndClose(io.ktor.utils.io.ByteReadChannel, io.ktor.utils.io.ByteWriteChannel, kotlin.coroutines.Continuation):java.lang.Object");
    }

    /* JADX WARN: Code duplicated, block: B:29:0x0093  */
    /* JADX WARN: Code duplicated, block: B:41:0x00ec A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:44:0x0105 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:45:0x0106  */
    /* JADX WARN: Code duplicated, block: B:7:0x0015  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v0, types: [int] */
    /* JADX WARN: Type inference failed for: r3v1 */
    /* JADX WARN: Type inference failed for: r3v13 */
    /* JADX WARN: Type inference failed for: r3v14 */
    /* JADX WARN: Type inference failed for: r3v15 */
    /* JADX WARN: Type inference failed for: r3v16 */
    /* JADX WARN: Type inference failed for: r3v17 */
    /* JADX WARN: Type inference failed for: r3v2, types: [io.ktor.utils.io.ByteWriteChannel, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r3v3 */
    /* JADX WARN: Type inference failed for: r3v4, types: [io.ktor.utils.io.ByteWriteChannel, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r3v5, types: [io.ktor.utils.io.ByteWriteChannel, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r3v6 */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:40:0x00ea -> B:20:0x0069). Please report as a decompilation issue!!! */
    public static final Object copyTo(ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, long j, Continuation<? super Long> continuation) throws Throwable {
        AnonymousClass2 anonymousClass2;
        ByteReadChannel byteReadChannel2;
        long j2;
        long j3;
        AnonymousClass2 anonymousClass3;
        ByteReadChannel byteReadChannel3;
        Object objFlush;
        long j4;
        long j5;
        ?? r3;
        if (continuation instanceof AnonymousClass2) {
            anonymousClass2 = (AnonymousClass2) continuation;
            int i = anonymousClass2.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                anonymousClass2.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                anonymousClass2 = new AnonymousClass2(continuation);
            }
        } else {
            anonymousClass2 = new AnonymousClass2(continuation);
        }
        Object obj = anonymousClass2.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        ?? r4 = anonymousClass2.label;
        try {
            if (r4 == 0) {
                ResultKt.throwOnFailure(obj);
                r4 = byteWriteChannel;
                j3 = j;
                j2 = j3;
                anonymousClass3 = anonymousClass2;
                byteReadChannel3 = byteReadChannel;
                if (byteReadChannel3.isClosedForRead()) {
                }
                anonymousClass3.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
                anonymousClass3.L$1 = SpillingKt.nullOutSpilledVariable(r4);
                anonymousClass3.J$0 = j2;
                anonymousClass3.J$1 = j3;
                anonymousClass3.label = 3;
                if (r4.flush(anonymousClass3) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                j4 = j3;
                j5 = j2;
            } else if (r4 == 1) {
                j3 = anonymousClass2.J$1;
                j2 = anonymousClass2.J$0;
                ByteWriteChannel byteWriteChannel2 = (ByteWriteChannel) anonymousClass2.L$1;
                byteReadChannel2 = (ByteReadChannel) anonymousClass2.L$0;
                ResultKt.throwOnFailure(obj);
                r4 = byteWriteChannel2;
                long jMin = Math.min(j3, ByteReadPacketKt.getRemaining(byteReadChannel2.getReadBuffer()));
                byteReadChannel2.getReadBuffer().readTo(r4.getWriteBuffer(), jMin);
                j3 -= jMin;
                anonymousClass2.L$0 = byteReadChannel2;
                anonymousClass2.L$1 = r4;
                anonymousClass2.J$0 = j2;
                anonymousClass2.J$1 = j3;
                anonymousClass2.J$2 = jMin;
                anonymousClass2.label = 2;
                objFlush = r4.flush(anonymousClass2);
                r3 = r4;
                if (objFlush == coroutine_suspended) {
                    return coroutine_suspended;
                }
                ByteReadChannel byteReadChannel4 = byteReadChannel2;
                anonymousClass3 = anonymousClass2;
                byteReadChannel3 = byteReadChannel4;
                r4 = r3;
                if (byteReadChannel3.isClosedForRead()) {
                }
                anonymousClass3.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
                anonymousClass3.L$1 = SpillingKt.nullOutSpilledVariable(r4);
                anonymousClass3.J$0 = j2;
                anonymousClass3.J$1 = j3;
                anonymousClass3.label = 3;
                if (r4.flush(anonymousClass3) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                j4 = j3;
                j5 = j2;
            } else if (r4 == 2) {
                j3 = anonymousClass2.J$1;
                j2 = anonymousClass2.J$0;
                ByteWriteChannel byteWriteChannel3 = (ByteWriteChannel) anonymousClass2.L$1;
                byteReadChannel2 = (ByteReadChannel) anonymousClass2.L$0;
                ResultKt.throwOnFailure(obj);
                r3 = byteWriteChannel3;
                try {
                    ByteReadChannel byteReadChannel5 = byteReadChannel2;
                    anonymousClass3 = anonymousClass2;
                    byteReadChannel3 = byteReadChannel5;
                    r4 = r3;
                    if (byteReadChannel3.isClosedForRead() && j3 > 0) {
                        if (byteReadChannel3.getReadBuffer().exhausted()) {
                            anonymousClass3.L$0 = byteReadChannel3;
                            anonymousClass3.L$1 = r4;
                            anonymousClass3.J$0 = j2;
                            anonymousClass3.J$1 = j3;
                            anonymousClass3.label = 1;
                            if (ByteReadChannel.awaitContent$default(byteReadChannel3, 0, anonymousClass3, 1, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        }
                        AnonymousClass2 anonymousClass4 = anonymousClass3;
                        byteReadChannel2 = byteReadChannel3;
                        anonymousClass2 = anonymousClass4;
                        r4 = r4;
                        long jMin2 = Math.min(j3, ByteReadPacketKt.getRemaining(byteReadChannel2.getReadBuffer()));
                        byteReadChannel2.getReadBuffer().readTo(r4.getWriteBuffer(), jMin2);
                        j3 -= jMin2;
                        anonymousClass2.L$0 = byteReadChannel2;
                        anonymousClass2.L$1 = r4;
                        anonymousClass2.J$0 = j2;
                        anonymousClass2.J$1 = j3;
                        anonymousClass2.J$2 = jMin2;
                        anonymousClass2.label = 2;
                        objFlush = r4.flush(anonymousClass2);
                        r3 = r4;
                        if (objFlush == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        ByteReadChannel byteReadChannel6 = byteReadChannel2;
                        anonymousClass3 = anonymousClass2;
                        byteReadChannel3 = byteReadChannel6;
                        r4 = r3;
                        if (byteReadChannel3.isClosedForRead()) {
                        }
                        anonymousClass3.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
                        anonymousClass3.L$1 = SpillingKt.nullOutSpilledVariable(r4);
                        anonymousClass3.J$0 = j2;
                        anonymousClass3.J$1 = j3;
                        anonymousClass3.label = 3;
                        if (r4.flush(anonymousClass3) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        j4 = j3;
                        j5 = j2;
                    } else {
                        anonymousClass3.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
                        anonymousClass3.L$1 = SpillingKt.nullOutSpilledVariable(r4);
                        anonymousClass3.J$0 = j2;
                        anonymousClass3.J$1 = j3;
                        anonymousClass3.label = 3;
                        if (r4.flush(anonymousClass3) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        j4 = j3;
                        j5 = j2;
                    }
                } catch (Throwable th) {
                    th = th;
                    AnonymousClass2 anonymousClass5 = anonymousClass3;
                    byteReadChannel2 = byteReadChannel3;
                    anonymousClass2 = anonymousClass5;
                    try {
                        byteReadChannel2.cancel(th);
                        ByteWriteChannelOperationsKt.close(r4, th);
                        throw th;
                    } catch (Throwable th2) {
                        anonymousClass2.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
                        anonymousClass2.L$1 = SpillingKt.nullOutSpilledVariable(r4);
                        anonymousClass2.L$2 = th2;
                        anonymousClass2.J$0 = j2;
                        anonymousClass2.J$1 = j3;
                        anonymousClass2.label = 4;
                        if (r4.flush(anonymousClass2) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        throw th2;
                    }
                }
            } else {
                if (r4 != 3) {
                    if (r4 != 4) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    Throwable th3 = (Throwable) anonymousClass2.L$2;
                    ResultKt.throwOnFailure(obj);
                    throw th3;
                }
                j4 = anonymousClass2.J$1;
                j5 = anonymousClass2.J$0;
                ResultKt.throwOnFailure(obj);
            }
            return Boxing.boxLong(j5 - j4);
        } catch (Throwable th4) {
            th = th4;
        }
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object readRemaining(ByteReadChannel byteReadChannel, Continuation<? super Source> continuation) throws Throwable {
        C00751 c00751;
        Sink sinkBytePacketBuilder;
        if (continuation instanceof C00751) {
            c00751 = (C00751) continuation;
            int i = c00751.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00751.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00751 = new C00751(continuation);
            }
        } else {
            c00751 = new C00751(continuation);
        }
        Object obj = c00751.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00751.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            sinkBytePacketBuilder = BytePacketBuilderKt.BytePacketBuilder();
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            Sink sink = (Sink) c00751.L$1;
            ByteReadChannel byteReadChannel2 = (ByteReadChannel) c00751.L$0;
            ResultKt.throwOnFailure(obj);
            sinkBytePacketBuilder = sink;
            byteReadChannel = byteReadChannel2;
        }
        while (!byteReadChannel.isClosedForRead()) {
            sinkBytePacketBuilder.transferFrom(byteReadChannel.getReadBuffer());
            c00751.L$0 = byteReadChannel;
            c00751.L$1 = sinkBytePacketBuilder;
            c00751.label = 1;
            if (ByteReadChannel.awaitContent$default(byteReadChannel, 0, c00751, 1, null) == coroutine_suspended) {
                return coroutine_suspended;
            }
        }
        rethrowCloseCauseIfNeeded(byteReadChannel);
        return sinkBytePacketBuilder.getBuffer();
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object readAvailable(ByteReadChannel byteReadChannel, byte[] bArr, int i, int i2, Continuation<? super Integer> continuation) throws Throwable {
        C00711 c00711;
        if (continuation instanceof C00711) {
            c00711 = (C00711) continuation;
            int i3 = c00711.label;
            if ((i3 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00711.label = i3 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00711 = new C00711(continuation);
            }
        } else {
            c00711 = new C00711(continuation);
        }
        Object obj = c00711.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i4 = c00711.label;
        if (i4 == 0) {
            ResultKt.throwOnFailure(obj);
            if (byteReadChannel.isClosedForRead()) {
                return Boxing.boxInt(-1);
            }
            if (byteReadChannel.getReadBuffer().exhausted()) {
                c00711.L$0 = byteReadChannel;
                c00711.L$1 = bArr;
                c00711.I$0 = i;
                c00711.I$1 = i2;
                c00711.label = 1;
                if (ByteReadChannel.awaitContent$default(byteReadChannel, 0, c00711, 1, null) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            }
        } else {
            if (i4 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            i2 = c00711.I$1;
            i = c00711.I$0;
            bArr = (byte[]) c00711.L$1;
            byteReadChannel = (ByteReadChannel) c00711.L$0;
            ResultKt.throwOnFailure(obj);
        }
        return byteReadChannel.isClosedForRead() ? Boxing.boxInt(-1) : Boxing.boxInt(InputKt.readAvailable(byteReadChannel.getReadBuffer(), bArr, i, i2));
    }

    public static /* synthetic */ Object readAvailable$default(ByteReadChannel byteReadChannel, byte[] bArr, int i, int i2, Continuation continuation, int i3, Object obj) {
        if ((i3 & 2) != 0) {
            i = 0;
        }
        if ((i3 & 4) != 0) {
            i2 = bArr.length - i;
        }
        return readAvailable(byteReadChannel, bArr, i, i2, continuation);
    }

    public static final ReaderJob reader(CoroutineScope coroutineScope, CoroutineContext coroutineContext, boolean z, Function2<? super ReaderScope, ? super Continuation<? super Unit>, ? extends Object> block) {
        Intrinsics.checkNotNullParameter(coroutineScope, "<this>");
        Intrinsics.checkNotNullParameter(coroutineContext, "coroutineContext");
        Intrinsics.checkNotNullParameter(block, "block");
        return reader(coroutineScope, coroutineContext, new ByteChannel(false, 1, null), block);
    }

    public static final ReaderJob reader(CoroutineScope coroutineScope, CoroutineContext coroutineContext, final ByteChannel channel, Function2<? super ReaderScope, ? super Continuation<? super Unit>, ? extends Object> block) {
        Intrinsics.checkNotNullParameter(coroutineScope, "<this>");
        Intrinsics.checkNotNullParameter(coroutineContext, "coroutineContext");
        Intrinsics.checkNotNullParameter(channel, "channel");
        Intrinsics.checkNotNullParameter(block, "block");
        Job jobLaunch$default = BuildersKt__Builders_commonKt.launch$default(coroutineScope, coroutineContext, null, new ByteReadChannelOperationsKt$reader$job$1(block, channel, null), 2, null);
        jobLaunch$default.invokeOnCompletion(new Function1() { // from class: io.ktor.utils.io.ByteReadChannelOperationsKt$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return ByteReadChannelOperationsKt.reader$lambda$0$0(channel, (Throwable) obj);
            }
        });
        return new ReaderJob(CloseHookByteWriteChannelKt.onClose(channel, new C00761(jobLaunch$default, null)), jobLaunch$default);
    }

    public static final Unit reader$lambda$0$0(ByteChannel byteChannel, Throwable th) {
        if (th != null && !byteChannel.isClosedForRead()) {
            byteChannel.cancel(th);
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: io.ktor.utils.io.ByteReadChannelOperationsKt$reader$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: ByteReadChannelOperations.kt */
    @DebugMetadata(c = "io.ktor.utils.io.ByteReadChannelOperationsKt$reader$1", f = "ByteReadChannelOperations.kt", l = {353}, m = "invokeSuspend", v = 1)
    public static final class C00761 extends SuspendLambda implements Function1<Continuation<? super Unit>, Object> {
        public final /* synthetic */ Job $job;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public C00761(Job job, Continuation<? super C00761> continuation) {
            super(1, continuation);
            this.$job = job;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Continuation<?> continuation) {
            return new C00761(this.$job, continuation);
        }

        @Override // kotlin.jvm.functions.Function1
        public final Object invoke(Continuation<? super Unit> continuation) {
            return ((C00761) create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                Job job = this.$job;
                this.label = 1;
                if (job.join(this) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            return Unit.INSTANCE;
        }
    }

    /* JADX WARN: Code duplicated, block: B:17:0x004f  */
    /* JADX WARN: Code duplicated, block: B:19:0x0059  */
    /* JADX WARN: Code duplicated, block: B:21:0x0069 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:22:0x006a  */
    /* JADX WARN: Code duplicated, block: B:24:0x006e A[PHI: r11 r12 r13
      0x006e: PHI (r11v5 io.ktor.utils.io.ByteReadChannel) = (r11v3 io.ktor.utils.io.ByteReadChannel), (r11v7 io.ktor.utils.io.ByteReadChannel) binds: [B:18:0x0057, B:23:0x006c] A[DONT_GENERATE, DONT_INLINE]
      0x006e: PHI (r12v7 kotlinx.io.Buffer) = (r12v6 kotlinx.io.Buffer), (r12v8 kotlinx.io.Buffer) binds: [B:18:0x0057, B:23:0x006c] A[DONT_GENERATE, DONT_INLINE]
      0x006e: PHI (r13v7 int) = (r13v6 int), (r13v8 int) binds: [B:18:0x0057, B:23:0x006c] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:26:0x0074  */
    /* JADX WARN: Code duplicated, block: B:28:0x0087  */
    /* JADX WARN: Code duplicated, block: B:29:0x0094  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:18:0x0057 -> B:24:0x006e). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:22:0x006a -> B:23:0x006c). Please report as a decompilation issue!!! */
    /*  JADX ERROR: StackOverflowError in pass: RegionMakerVisitor
        java.lang.StackOverflowError
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:731)
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:749)
        */
    public static final java.lang.Object readPacket(io.ktor.utils.io.ByteReadChannel r11, int r12, kotlin.coroutines.Continuation<? super kotlinx.io.Source> r13) {
        /*
            Method dump skipped, instruction units count: 210
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.utils.io.ByteReadChannelOperationsKt.readPacket(io.ktor.utils.io.ByteReadChannel, int, kotlin.coroutines.Continuation):java.lang.Object");
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0043  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:20:0x004d -> B:26:0x0066). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:24:0x0060 -> B:25:0x0063). Please report as a decompilation issue!!! */
    public static final Object discard(ByteReadChannel byteReadChannel, long j, Continuation<? super Long> continuation) throws Throwable {
        C00691 c00691;
        long j2;
        ByteReadChannel byteReadChannel2;
        long j3;
        if (continuation instanceof C00691) {
            c00691 = (C00691) continuation;
            int i = c00691.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00691.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00691 = new C00691(continuation);
            }
        } else {
            c00691 = new C00691(continuation);
        }
        Object obj = c00691.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00691.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            j2 = j;
            if (j <= 0 && !byteReadChannel.isClosedForRead()) {
                if (getAvailableForRead(byteReadChannel) == 0) {
                    c00691.L$0 = byteReadChannel;
                    c00691.J$0 = j2;
                    c00691.J$1 = j;
                    c00691.label = 1;
                    if (ByteReadChannel.awaitContent$default(byteReadChannel, 0, c00691, 1, null) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    byteReadChannel2 = byteReadChannel;
                    j3 = j;
                }
                long jMin = Math.min(j, ByteReadPacketKt.getRemaining(byteReadChannel.getReadBuffer()));
                ByteReadPacketKt.discard(byteReadChannel.getReadBuffer(), jMin);
                j -= jMin;
                if (j <= 0) {
                }
                return Boxing.boxLong(j2 - j);
            }
            return Boxing.boxLong(j2 - j);
        }
        if (i2 != 1) {
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        j3 = c00691.J$1;
        j2 = c00691.J$0;
        byteReadChannel2 = (ByteReadChannel) c00691.L$0;
        ResultKt.throwOnFailure(obj);
        long j4 = j3;
        byteReadChannel = byteReadChannel2;
        j = j4;
        long jMin2 = Math.min(j, ByteReadPacketKt.getRemaining(byteReadChannel.getReadBuffer()));
        ByteReadPacketKt.discard(byteReadChannel.getReadBuffer(), jMin2);
        j -= jMin2;
        if (j <= 0) {
        }
        return Boxing.boxLong(j2 - j);
    }

    public static /* synthetic */ Object discard$default(ByteReadChannel byteReadChannel, long j, Continuation continuation, int i, Object obj) {
        if ((i & 1) != 0) {
            j = Util.VLI_MAX;
        }
        return discard(byteReadChannel, j, continuation);
    }

    /* JADX WARN: Code duplicated, block: B:37:0x00cb A[Catch: all -> 0x004d, LOOP:1: B:37:0x00cb->B:61:0x016a, LOOP_START, TryCatch #0 {all -> 0x004d, blocks: (B:14:0x0047, B:35:0x00c5, B:37:0x00cb, B:39:0x00d5, B:41:0x00e1, B:43:0x00eb, B:48:0x010c, B:50:0x011e, B:52:0x013e, B:51:0x0135, B:57:0x0151, B:61:0x016a, B:62:0x016f, B:64:0x017a, B:67:0x0192, B:68:0x01ad, B:69:0x01ae, B:72:0x01b9, B:74:0x01c3, B:21:0x006c), top: B:81:0x0029 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x00d5 A[Catch: all -> 0x004d, TryCatch #0 {all -> 0x004d, blocks: (B:14:0x0047, B:35:0x00c5, B:37:0x00cb, B:39:0x00d5, B:41:0x00e1, B:43:0x00eb, B:48:0x010c, B:50:0x011e, B:52:0x013e, B:51:0x0135, B:57:0x0151, B:61:0x016a, B:62:0x016f, B:64:0x017a, B:67:0x0192, B:68:0x01ad, B:69:0x01ae, B:72:0x01b9, B:74:0x01c3, B:21:0x006c), top: B:81:0x0029 }] */
    /* JADX WARN: Code duplicated, block: B:43:0x00eb A[Catch: all -> 0x004d, TryCatch #0 {all -> 0x004d, blocks: (B:14:0x0047, B:35:0x00c5, B:37:0x00cb, B:39:0x00d5, B:41:0x00e1, B:43:0x00eb, B:48:0x010c, B:50:0x011e, B:52:0x013e, B:51:0x0135, B:57:0x0151, B:61:0x016a, B:62:0x016f, B:64:0x017a, B:67:0x0192, B:68:0x01ad, B:69:0x01ae, B:72:0x01b9, B:74:0x01c3, B:21:0x006c), top: B:81:0x0029 }] */
    /* JADX WARN: Code duplicated, block: B:45:0x0103 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:46:0x0104  */
    /* JADX WARN: Code duplicated, block: B:50:0x011e A[Catch: all -> 0x004d, TryCatch #0 {all -> 0x004d, blocks: (B:14:0x0047, B:35:0x00c5, B:37:0x00cb, B:39:0x00d5, B:41:0x00e1, B:43:0x00eb, B:48:0x010c, B:50:0x011e, B:52:0x013e, B:51:0x0135, B:57:0x0151, B:61:0x016a, B:62:0x016f, B:64:0x017a, B:67:0x0192, B:68:0x01ad, B:69:0x01ae, B:72:0x01b9, B:74:0x01c3, B:21:0x006c), top: B:81:0x0029 }] */
    /* JADX WARN: Code duplicated, block: B:51:0x0135 A[Catch: all -> 0x004d, TryCatch #0 {all -> 0x004d, blocks: (B:14:0x0047, B:35:0x00c5, B:37:0x00cb, B:39:0x00d5, B:41:0x00e1, B:43:0x00eb, B:48:0x010c, B:50:0x011e, B:52:0x013e, B:51:0x0135, B:57:0x0151, B:61:0x016a, B:62:0x016f, B:64:0x017a, B:67:0x0192, B:68:0x01ad, B:69:0x01ae, B:72:0x01b9, B:74:0x01c3, B:21:0x006c), top: B:81:0x0029 }] */
    /* JADX WARN: Code duplicated, block: B:55:0x014d  */
    /* JADX WARN: Code duplicated, block: B:60:0x0169  */
    /* JADX WARN: Code duplicated, block: B:64:0x017a A[Catch: all -> 0x004d, TryCatch #0 {all -> 0x004d, blocks: (B:14:0x0047, B:35:0x00c5, B:37:0x00cb, B:39:0x00d5, B:41:0x00e1, B:43:0x00eb, B:48:0x010c, B:50:0x011e, B:52:0x013e, B:51:0x0135, B:57:0x0151, B:61:0x016a, B:62:0x016f, B:64:0x017a, B:67:0x0192, B:68:0x01ad, B:69:0x01ae, B:72:0x01b9, B:74:0x01c3, B:21:0x006c), top: B:81:0x0029 }] */
    /* JADX WARN: Code duplicated, block: B:71:0x01b8  */
    /* JADX WARN: Code duplicated, block: B:74:0x01c3 A[Catch: all -> 0x004d, TRY_LEAVE, TryCatch #0 {all -> 0x004d, blocks: (B:14:0x0047, B:35:0x00c5, B:37:0x00cb, B:39:0x00d5, B:41:0x00e1, B:43:0x00eb, B:48:0x010c, B:50:0x011e, B:52:0x013e, B:51:0x0135, B:57:0x0151, B:61:0x016a, B:62:0x016f, B:64:0x017a, B:67:0x0192, B:68:0x01ad, B:69:0x01ae, B:72:0x01b9, B:74:0x01c3, B:21:0x006c), top: B:81:0x0029 }] */
    /* JADX WARN: Code duplicated, block: B:7:0x0017  */
    /* JADX WARN: Code duplicated, block: B:85:0x01ae A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:86:0x00e1 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:87:0x0151 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:88:0x0192 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:91:0x016f A[SYNTHETIC] */
    /* JADX WARN: Not initialized variable reg: 15, insn: 0x01d1: INVOKE (r15 I:java.lang.AutoCloseable), (r1 I:java.lang.Throwable) STATIC call: kotlin.jdk7.AutoCloseableKt.closeFinally(java.lang.AutoCloseable, java.lang.Throwable):void A[MD:(java.lang.AutoCloseable, java.lang.Throwable):void throws java.lang.Exception (m)], block:B:79:0x01d0 */
    /* JADX INFO: renamed from: readUTF8LineTo-RRvyBJ8, reason: not valid java name */
    public static final Object m8313readUTF8LineToRRvyBJ8(ByteReadChannel byteReadChannel, Appendable appendable, int i, int i2, Continuation<? super Boolean> continuation) throws Exception {
        ByteReadChannelOperationsKt$readUTF8LineTo$2 byteReadChannelOperationsKt$readUTF8LineTo$2;
        AutoCloseable autoCloseableCloseFinally;
        Appendable appendable2;
        int i3;
        int i4;
        int i5;
        int i6;
        Buffer buffer;
        AutoCloseable autoCloseable;
        ByteReadChannel byteReadChannel2;
        Appendable appendable3;
        int i7;
        Appendable appendable4;
        Buffer buffer2;
        ByteReadChannel byteReadChannel3;
        int i8;
        Boolean boolBoxBoolean;
        byte b;
        ByteReadChannel byteReadChannel4 = byteReadChannel;
        if (continuation instanceof ByteReadChannelOperationsKt$readUTF8LineTo$2) {
            byteReadChannelOperationsKt$readUTF8LineTo$2 = (ByteReadChannelOperationsKt$readUTF8LineTo$2) continuation;
            int i9 = byteReadChannelOperationsKt$readUTF8LineTo$2.label;
            if ((i9 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                byteReadChannelOperationsKt$readUTF8LineTo$2.label = i9 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                byteReadChannelOperationsKt$readUTF8LineTo$2 = new ByteReadChannelOperationsKt$readUTF8LineTo$2(continuation);
            }
        } else {
            byteReadChannelOperationsKt$readUTF8LineTo$2 = new ByteReadChannelOperationsKt$readUTF8LineTo$2(continuation);
        }
        Object obj = byteReadChannelOperationsKt$readUTF8LineTo$2.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i10 = byteReadChannelOperationsKt$readUTF8LineTo$2.label;
        try {
            if (i10 != 0) {
                if (i10 == 1) {
                    int i11 = byteReadChannelOperationsKt$readUTF8LineTo$2.I$1;
                    i3 = byteReadChannelOperationsKt$readUTF8LineTo$2.I$0;
                    Appendable appendable5 = (Appendable) byteReadChannelOperationsKt$readUTF8LineTo$2.L$1;
                    ByteReadChannel byteReadChannel5 = (ByteReadChannel) byteReadChannelOperationsKt$readUTF8LineTo$2.L$0;
                    ResultKt.throwOnFailure(obj);
                    appendable2 = appendable5;
                    i4 = i11;
                    byteReadChannel4 = byteReadChannel5;
                } else {
                    if (i10 != 2) {
                        if (i10 != 3) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        i7 = byteReadChannelOperationsKt$readUTF8LineTo$2.I$2;
                        i6 = byteReadChannelOperationsKt$readUTF8LineTo$2.I$1;
                        i5 = byteReadChannelOperationsKt$readUTF8LineTo$2.I$0;
                        buffer = (Buffer) byteReadChannelOperationsKt$readUTF8LineTo$2.L$3;
                        autoCloseable = (AutoCloseable) byteReadChannelOperationsKt$readUTF8LineTo$2.L$2;
                        appendable3 = (Appendable) byteReadChannelOperationsKt$readUTF8LineTo$2.L$1;
                        byteReadChannel2 = (ByteReadChannel) byteReadChannelOperationsKt$readUTF8LineTo$2.L$0;
                        ResultKt.throwOnFailure(obj);
                        do {
                            if (!byteReadChannel2.isClosedForRead()) {
                                boolBoxBoolean = Boxing.boxBoolean(buffer.getSize() > 0);
                                if (boolBoxBoolean.booleanValue()) {
                                    appendable3.append(Utf8Kt.readString(buffer));
                                }
                                AutoCloseableKt.closeFinally(autoCloseable, null);
                                return boolBoxBoolean;
                            }
                            while (true) {
                                if (!byteReadChannel2.getReadBuffer().exhausted()) {
                                    b = byteReadChannel2.getReadBuffer().readByte();
                                    if (b == 13) {
                                        if (byteReadChannel2.getReadBuffer().exhausted()) {
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.L$0 = byteReadChannel2;
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.L$1 = appendable3;
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.L$2 = autoCloseable;
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.L$3 = buffer;
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.I$0 = i5;
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.I$1 = i6;
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.I$2 = i7;
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.B$0 = b;
                                            byteReadChannelOperationsKt$readUTF8LineTo$2.label = 2;
                                            if (ByteReadChannel.awaitContent$default(byteReadChannel2, 0, byteReadChannelOperationsKt$readUTF8LineTo$2, 1, null) == coroutine_suspended) {
                                                return coroutine_suspended;
                                            }
                                            i8 = i6;
                                            byteReadChannel3 = byteReadChannel2;
                                            appendable4 = appendable3;
                                            buffer2 = buffer;
                                        }
                                        if (byteReadChannel2.getReadBuffer().getBuffer().get(0L) == 10) {
                                            readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(i6, LineEndingMode.Companion.m8324getCRLFf0jXZW8());
                                            Boxing.boxLong(ByteReadPacketKt.discard(byteReadChannel2.getReadBuffer(), 1L));
                                        } else {
                                            readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(i6, LineEndingMode.Companion.m8323getCRf0jXZW8());
                                        }
                                        appendable3.append(Utf8Kt.readString(buffer));
                                        Boolean boolBoxBoolean2 = Boxing.boxBoolean(true);
                                        AutoCloseableKt.closeFinally(autoCloseable, null);
                                        return boolBoxBoolean2;
                                    }
                                    if (b == 10) {
                                        readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(i6, LineEndingMode.Companion.m8325getLFf0jXZW8());
                                        appendable3.append(Utf8Kt.readString(buffer));
                                        Boolean boolBoxBoolean3 = Boxing.boxBoolean(true);
                                        AutoCloseableKt.closeFinally(autoCloseable, null);
                                        return boolBoxBoolean3;
                                    }
                                    buffer.writeByte(b);
                                } else {
                                    if (buffer.getSize() < i5) {
                                        throw new TooLongLineException("Line exceeds limit of " + i5 + " characters");
                                    }
                                    byteReadChannelOperationsKt$readUTF8LineTo$2.L$0 = byteReadChannel2;
                                    byteReadChannelOperationsKt$readUTF8LineTo$2.L$1 = appendable3;
                                    byteReadChannelOperationsKt$readUTF8LineTo$2.L$2 = autoCloseable;
                                    byteReadChannelOperationsKt$readUTF8LineTo$2.L$3 = buffer;
                                    byteReadChannelOperationsKt$readUTF8LineTo$2.I$0 = i5;
                                    byteReadChannelOperationsKt$readUTF8LineTo$2.I$1 = i6;
                                    byteReadChannelOperationsKt$readUTF8LineTo$2.I$2 = i7;
                                    byteReadChannelOperationsKt$readUTF8LineTo$2.label = 3;
                                }
                            }
                        } while (ByteReadChannel.awaitContent$default(byteReadChannel2, 0, byteReadChannelOperationsKt$readUTF8LineTo$2, 1, null) != coroutine_suspended);
                        return coroutine_suspended;
                    }
                    i8 = byteReadChannelOperationsKt$readUTF8LineTo$2.I$1;
                    buffer2 = (Buffer) byteReadChannelOperationsKt$readUTF8LineTo$2.L$3;
                    autoCloseable = (AutoCloseable) byteReadChannelOperationsKt$readUTF8LineTo$2.L$2;
                    appendable4 = (Appendable) byteReadChannelOperationsKt$readUTF8LineTo$2.L$1;
                    byteReadChannel3 = (ByteReadChannel) byteReadChannelOperationsKt$readUTF8LineTo$2.L$0;
                    ResultKt.throwOnFailure(obj);
                }
                byteReadChannel2 = byteReadChannel3;
                buffer = buffer2;
                appendable3 = appendable4;
                i6 = i8;
                if (byteReadChannel2.getReadBuffer().getBuffer().get(0L) == 10) {
                    readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(i6, LineEndingMode.Companion.m8324getCRLFf0jXZW8());
                    Boxing.boxLong(ByteReadPacketKt.discard(byteReadChannel2.getReadBuffer(), 1L));
                } else {
                    readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(i6, LineEndingMode.Companion.m8323getCRf0jXZW8());
                }
                appendable3.append(Utf8Kt.readString(buffer));
                Boolean boolBoxBoolean4 = Boxing.boxBoolean(true);
                AutoCloseableKt.closeFinally(autoCloseable, null);
                return boolBoxBoolean4;
            }
            ResultKt.throwOnFailure(obj);
            if (byteReadChannel.getReadBuffer().exhausted()) {
                byteReadChannelOperationsKt$readUTF8LineTo$2.L$0 = byteReadChannel4;
                appendable2 = appendable;
                byteReadChannelOperationsKt$readUTF8LineTo$2.L$1 = appendable2;
                i3 = i;
                byteReadChannelOperationsKt$readUTF8LineTo$2.I$0 = i3;
                i4 = i2;
                byteReadChannelOperationsKt$readUTF8LineTo$2.I$1 = i4;
                byteReadChannelOperationsKt$readUTF8LineTo$2.label = 1;
                if (ByteReadChannel.awaitContent$default(byteReadChannel4, 0, byteReadChannelOperationsKt$readUTF8LineTo$2, 1, null) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                appendable2 = appendable;
                i3 = i;
                i4 = i2;
            }
            if (byteReadChannel4.isClosedForRead()) {
                return Boxing.boxBoolean(false);
            }
            i5 = i3;
            i6 = i4;
            buffer = new Buffer();
            autoCloseable = buffer;
            byteReadChannel2 = byteReadChannel4;
            appendable3 = appendable2;
            i7 = 0;
            do {
                if (!byteReadChannel2.isClosedForRead()) {
                    boolBoxBoolean = Boxing.boxBoolean(buffer.getSize() > 0);
                    if (boolBoxBoolean.booleanValue()) {
                        appendable3.append(Utf8Kt.readString(buffer));
                    }
                    AutoCloseableKt.closeFinally(autoCloseable, null);
                    return boolBoxBoolean;
                }
                while (true) {
                    if (!byteReadChannel2.getReadBuffer().exhausted()) {
                        b = byteReadChannel2.getReadBuffer().readByte();
                        if (b == 13) {
                            if (byteReadChannel2.getReadBuffer().exhausted()) {
                                byteReadChannelOperationsKt$readUTF8LineTo$2.L$0 = byteReadChannel2;
                                byteReadChannelOperationsKt$readUTF8LineTo$2.L$1 = appendable3;
                                byteReadChannelOperationsKt$readUTF8LineTo$2.L$2 = autoCloseable;
                                byteReadChannelOperationsKt$readUTF8LineTo$2.L$3 = buffer;
                                byteReadChannelOperationsKt$readUTF8LineTo$2.I$0 = i5;
                                byteReadChannelOperationsKt$readUTF8LineTo$2.I$1 = i6;
                                byteReadChannelOperationsKt$readUTF8LineTo$2.I$2 = i7;
                                byteReadChannelOperationsKt$readUTF8LineTo$2.B$0 = b;
                                byteReadChannelOperationsKt$readUTF8LineTo$2.label = 2;
                                if (ByteReadChannel.awaitContent$default(byteReadChannel2, 0, byteReadChannelOperationsKt$readUTF8LineTo$2, 1, null) == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                i8 = i6;
                                byteReadChannel3 = byteReadChannel2;
                                appendable4 = appendable3;
                                buffer2 = buffer;
                                byteReadChannel2 = byteReadChannel3;
                                buffer = buffer2;
                                appendable3 = appendable4;
                                i6 = i8;
                            }
                            if (byteReadChannel2.getReadBuffer().getBuffer().get(0L) == 10) {
                                readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(i6, LineEndingMode.Companion.m8324getCRLFf0jXZW8());
                                Boxing.boxLong(ByteReadPacketKt.discard(byteReadChannel2.getReadBuffer(), 1L));
                            } else {
                                readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(i6, LineEndingMode.Companion.m8323getCRf0jXZW8());
                            }
                            appendable3.append(Utf8Kt.readString(buffer));
                            Boolean boolBoxBoolean5 = Boxing.boxBoolean(true);
                            AutoCloseableKt.closeFinally(autoCloseable, null);
                            return boolBoxBoolean5;
                        }
                        if (b == 10) {
                            readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(i6, LineEndingMode.Companion.m8325getLFf0jXZW8());
                            appendable3.append(Utf8Kt.readString(buffer));
                            Boolean boolBoxBoolean6 = Boxing.boxBoolean(true);
                            AutoCloseableKt.closeFinally(autoCloseable, null);
                            return boolBoxBoolean6;
                        }
                        buffer.writeByte(b);
                    } else {
                        if (buffer.getSize() < i5) {
                            throw new TooLongLineException("Line exceeds limit of " + i5 + " characters");
                        }
                        byteReadChannelOperationsKt$readUTF8LineTo$2.L$0 = byteReadChannel2;
                        byteReadChannelOperationsKt$readUTF8LineTo$2.L$1 = appendable3;
                        byteReadChannelOperationsKt$readUTF8LineTo$2.L$2 = autoCloseable;
                        byteReadChannelOperationsKt$readUTF8LineTo$2.L$3 = buffer;
                        byteReadChannelOperationsKt$readUTF8LineTo$2.I$0 = i5;
                        byteReadChannelOperationsKt$readUTF8LineTo$2.I$1 = i6;
                        byteReadChannelOperationsKt$readUTF8LineTo$2.I$2 = i7;
                        byteReadChannelOperationsKt$readUTF8LineTo$2.label = 3;
                    }
                }
            } while (ByteReadChannel.awaitContent$default(byteReadChannel2, 0, byteReadChannelOperationsKt$readUTF8LineTo$2, 1, null) != coroutine_suspended);
            return coroutine_suspended;
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                AutoCloseableKt.closeFinally(autoCloseableCloseFinally, th);
                throw th2;
            }
        }
    }

    public static final void readUTF8LineTo_RRvyBJ8$checkLineEndingAllowed(int i, int i2) throws IOException {
        if (LineEndingMode.m8316containslTjpP64(i, i2)) {
            return;
        }
        throw new IOException("Unexpected line ending " + ((Object) LineEndingMode.m8321toStringimpl(i2)) + ", while expected " + ((Object) LineEndingMode.m8321toStringimpl(i)));
    }

    public static final int getAvailableForRead(ByteReadChannel byteReadChannel) {
        Intrinsics.checkNotNullParameter(byteReadChannel, "<this>");
        return (int) byteReadChannel.getReadBuffer().getBuffer().getSize();
    }

    public static final void rethrowCloseCauseIfNeeded(ByteReadChannel byteReadChannel) throws Throwable {
        Intrinsics.checkNotNullParameter(byteReadChannel, "<this>");
        Throwable closedCause = byteReadChannel.getClosedCause();
        if (closedCause != null) {
            throw closedCause;
        }
    }

    public static final void rethrowCloseCauseIfNeeded(ByteWriteChannel byteWriteChannel) {
        Intrinsics.checkNotNullParameter(byteWriteChannel, "<this>");
        Throwable closedCause = byteWriteChannel.getClosedCause();
        if (closedCause != null) {
            throw closedCause;
        }
    }

    public static final void rethrowCloseCauseIfNeeded(ByteChannel byteChannel) {
        Intrinsics.checkNotNullParameter(byteChannel, "<this>");
        Throwable closedCause = byteChannel.getClosedCause();
        if (closedCause != null) {
            throw closedCause;
        }
    }

    public static final Object readUntil(ByteReadChannel byteReadChannel, ByteString byteString, ByteWriteChannel byteWriteChannel, long j, boolean z, Continuation<? super Long> continuation) {
        return new ByteChannelScanner(byteReadChannel, byteString, byteWriteChannel, j).findNext$ktor_io(z, continuation);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object skipIfFound(ByteReadChannel byteReadChannel, ByteString byteString, Continuation<? super Boolean> continuation) throws Throwable {
        C00771 c00771;
        if (continuation instanceof C00771) {
            c00771 = (C00771) continuation;
            int i = c00771.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00771.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00771 = new C00771(continuation);
            }
        } else {
            c00771 = new C00771(continuation);
        }
        Object objPeek = c00771.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00771.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objPeek);
            int size = byteString.getSize();
            c00771.L$0 = byteReadChannel;
            c00771.L$1 = byteString;
            c00771.label = 1;
            objPeek = peek(byteReadChannel, size, c00771);
            if (objPeek == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 == 1) {
                byteString = (ByteString) c00771.L$1;
                byteReadChannel = (ByteReadChannel) c00771.L$0;
                ResultKt.throwOnFailure(objPeek);
            } else {
                if (i2 != 2) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(objPeek);
            }
            return Boxing.boxBoolean(true);
        }
        if (Intrinsics.areEqual(objPeek, byteString)) {
            long size2 = byteString.getSize();
            c00771.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
            c00771.L$1 = SpillingKt.nullOutSpilledVariable(byteString);
            c00771.label = 2;
            if (discard(byteReadChannel, size2, c00771) == coroutine_suspended) {
                return coroutine_suspended;
            }
            return Boxing.boxBoolean(true);
        }
        return Boxing.boxBoolean(false);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object peek(ByteReadChannel byteReadChannel, int i, Continuation<? super ByteString> continuation) throws Throwable {
        C00701 c00701;
        if (continuation instanceof C00701) {
            c00701 = (C00701) continuation;
            int i2 = c00701.label;
            if ((i2 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00701.label = i2 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00701 = new C00701(continuation);
            }
        } else {
            c00701 = new C00701(continuation);
        }
        Object objAwaitContent = c00701.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i3 = c00701.label;
        if (i3 == 0) {
            ResultKt.throwOnFailure(objAwaitContent);
            if (byteReadChannel.isClosedForRead()) {
                return null;
            }
            c00701.L$0 = byteReadChannel;
            c00701.I$0 = i;
            c00701.label = 1;
            objAwaitContent = byteReadChannel.awaitContent(i, c00701);
            if (objAwaitContent == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i3 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            i = c00701.I$0;
            byteReadChannel = (ByteReadChannel) c00701.L$0;
            ResultKt.throwOnFailure(objAwaitContent);
        }
        if (((Boolean) objAwaitContent).booleanValue()) {
            return ByteStringsKt.readByteString(byteReadChannel.getReadBuffer().peek(), i);
        }
        return null;
    }
}
