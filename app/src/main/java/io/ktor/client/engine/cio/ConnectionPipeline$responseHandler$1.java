package io.ktor.client.engine.cio;

import io.ktor.http.HeadersBuilder;
import io.ktor.http.cio.CIOHeaders;
import io.ktor.http.cio.Response;
import io.ktor.network.sockets.Connection;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteReadChannelKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;

/* JADX INFO: compiled from: ConnectionPipeline.kt */
/* JADX INFO: loaded from: classes2.dex */
@DebugMetadata(c = "io.ktor.client.engine.cio.ConnectionPipeline$responseHandler$1", f = "ConnectionPipeline.kt", l = {72, 75, 125, 135, 140, 145, 145}, m = "invokeSuspend", v = 1)
public final class ConnectionPipeline$responseHandler$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
    public final /* synthetic */ Connection $connection;
    public int I$0;
    public int I$1;
    public int I$2;
    public int I$3;
    public long J$0;
    public /* synthetic */ Object L$0;
    public Object L$1;
    public Object L$10;
    public Object L$11;
    public Object L$12;
    public Object L$13;
    public Object L$14;
    public Object L$15;
    public Object L$16;
    public Object L$17;
    public Object L$18;
    public Object L$2;
    public Object L$3;
    public Object L$4;
    public Object L$5;
    public Object L$6;
    public Object L$7;
    public Object L$8;
    public Object L$9;
    public boolean Z$0;
    public int label;
    public final /* synthetic */ ConnectionPipeline this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ConnectionPipeline$responseHandler$1(ConnectionPipeline connectionPipeline, Connection connection, Continuation<? super ConnectionPipeline$responseHandler$1> continuation) {
        super(2, continuation);
        this.this$0 = connectionPipeline;
        this.$connection = connection;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        ConnectionPipeline$responseHandler$1 connectionPipeline$responseHandler$1 = new ConnectionPipeline$responseHandler$1(this.this$0, this.$connection, continuation);
        connectionPipeline$responseHandler$1.L$0 = obj;
        return connectionPipeline$responseHandler$1;
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
        return ((ConnectionPipeline$responseHandler$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    /* JADX WARN: Code duplicated, block: B:100:0x02f9 A[Catch: all -> 0x0444, TRY_ENTER, TryCatch #12 {all -> 0x0444, blocks: (B:101:0x0301, B:103:0x0339, B:100:0x02f9), top: B:224:0x0301 }] */
    /* JADX WARN: Code duplicated, block: B:103:0x0339 A[Catch: all -> 0x0444, TRY_LEAVE, TryCatch #12 {all -> 0x0444, blocks: (B:101:0x0301, B:103:0x0339, B:100:0x02f9), top: B:224:0x0301 }] */
    /* JADX WARN: Code duplicated, block: B:115:0x03dc A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:116:0x03dd  */
    /* JADX WARN: Code duplicated, block: B:143:0x0456  */
    /* JADX WARN: Code duplicated, block: B:149:0x0504 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:150:0x0505  */
    /* JADX WARN: Code duplicated, block: B:157:0x0517  */
    /* JADX WARN: Code duplicated, block: B:171:0x054e  */
    /* JADX WARN: Code duplicated, block: B:179:0x057c A[Catch: all -> 0x05bf, TryCatch #11 {all -> 0x05bf, blocks: (B:182:0x05b7, B:177:0x056e, B:179:0x057c, B:176:0x0564), top: B:222:0x05b7 }] */
    /* JADX WARN: Code duplicated, block: B:181:0x05b6 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:183:0x05b9 A[PHI: r0 r1 r5
      0x05b9: PHI (r0v79 int) = (r0v14 int), (r0v81 int) binds: [B:178:0x057a, B:182:0x05b7] A[DONT_GENERATE, DONT_INLINE]
      0x05b9: PHI (r1v39 kotlinx.coroutines.channels.ChannelIterator) = (r1v12 kotlinx.coroutines.channels.ChannelIterator), (r1v41 kotlinx.coroutines.channels.ChannelIterator) binds: [B:178:0x057a, B:182:0x05b7] A[DONT_GENERATE, DONT_INLINE]
      0x05b9: PHI (r5v41 java.lang.Object) = (r5v8 java.lang.Object), (r5v42 java.lang.Object) binds: [B:178:0x057a, B:182:0x05b7] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:188:0x05c4  */
    /* JADX WARN: Code duplicated, block: B:189:0x05c7  */
    /* JADX WARN: Code duplicated, block: B:204:0x025d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:214:0x0298 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:239:0x0492 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:241:0x0202 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:243:0x02c0 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:245:0x028c A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:34:0x018a A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:35:0x018b  */
    /* JADX WARN: Code duplicated, block: B:38:0x0194 A[Catch: all -> 0x003a, TRY_LEAVE, TryCatch #8 {all -> 0x003a, blocks: (B:9:0x0034, B:32:0x0158, B:36:0x018c, B:38:0x0194, B:28:0x0142, B:31:0x014d), top: B:216:0x000d }] */
    /* JADX WARN: Code duplicated, block: B:41:0x01c4 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:44:0x01c9 A[Catch: all -> 0x0545, TRY_LEAVE, TryCatch #13 {all -> 0x0545, blocks: (B:42:0x01c5, B:44:0x01c9, B:55:0x021c), top: B:226:0x01c5 }] */
    /* JADX WARN: Code duplicated, block: B:48:0x0208 A[Catch: all -> 0x0213, TryCatch #21 {all -> 0x0213, blocks: (B:46:0x0202, B:48:0x0208, B:50:0x020e), top: B:241:0x0202 }] */
    /* JADX WARN: Code duplicated, block: B:75:0x0286 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:82:0x02b2 A[Catch: all -> 0x02ba, TRY_LEAVE, TryCatch #7 {all -> 0x02ba, blocks: (B:80:0x0298, B:82:0x02b2), top: B:214:0x0298 }] */
    /* JADX WARN: Code duplicated, block: B:96:0x02e2  */
    /* JADX WARN: Code duplicated, block: B:98:0x02ee A[Catch: all -> 0x02d0, TRY_LEAVE, TryCatch #17 {all -> 0x02d0, blocks: (B:91:0x02cb, B:98:0x02ee), top: B:233:0x02cb }] */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:178:0x057a -> B:183:0x05b9). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:180:0x05b4 -> B:222:0x05b7). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final java.lang.Object invokeSuspend(java.lang.Object r36) {
        /*
            Method dump skipped, instruction units count: 1640
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.client.engine.cio.ConnectionPipeline$responseHandler$1.invokeSuspend(java.lang.Object):java.lang.Object");
    }

    public static final Unit invokeSuspend$lambda$0(Response response, HeadersBuilder headersBuilder) {
        headersBuilder.appendAll(new CIOHeaders(response.getHeaders()));
        response.getHeaders().release();
        return Unit.INSTANCE;
    }

    public static final Unit invokeSuspend$lambda$1(ByteReadChannel byteReadChannel, Throwable th) {
        ByteReadChannelKt.cancel(byteReadChannel);
        return Unit.INSTANCE;
    }
}
