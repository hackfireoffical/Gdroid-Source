package io.ktor.websocket;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesPublishedfileSteamclient;
import io.ktor.utils.io.ByteWriteChannel;
import io.ktor.utils.io.pool.ObjectPool;
import java.nio.ByteBuffer;
import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CompletableJob;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;
import kotlinx.coroutines.channels.Channel;
import kotlinx.coroutines.channels.ChannelKt;
import kotlinx.coroutines.channels.ChannelResult;
import kotlinx.coroutines.channels.ClosedSendChannelException;
import kotlinx.coroutines.channels.SendChannel;

/* JADX INFO: compiled from: WebSocketWriter.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class WebSocketWriter implements CoroutineScope {
    public final CoroutineContext coroutineContext;
    public boolean masking;
    public final ObjectPool<ByteBuffer> pool;
    public final Channel<Object> queue;
    public final Serializer serializer;
    public final ByteWriteChannel writeChannel;
    public final Job writeLoopJob;

    /* JADX INFO: renamed from: io.ktor.websocket.WebSocketWriter$drainQueueAndSerialize$1, reason: invalid class name */
    /* JADX INFO: compiled from: WebSocketWriter.kt */
    @DebugMetadata(c = "io.ktor.websocket.WebSocketWriter", f = "WebSocketWriter.kt", l = {125, 129, 143}, m = "drainQueueAndSerialize", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public int I$0;
        public int I$1;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return WebSocketWriter.this.drainQueueAndSerialize(null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.websocket.WebSocketWriter$flush$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: WebSocketWriter.kt */
    @DebugMetadata(c = "io.ktor.websocket.WebSocketWriter", f = "WebSocketWriter.kt", l = {163, 166, 171}, m = "flush", v = 1)
    public static final class C00861 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public C00861(Continuation<? super C00861> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return WebSocketWriter.this.flush(this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.websocket.WebSocketWriter$writeLoop$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: WebSocketWriter.kt */
    @DebugMetadata(c = "io.ktor.websocket.WebSocketWriter", f = "WebSocketWriter.kt", l = {50, 52, SteammessagesPublishedfileSteamclient.PublishedFileDetails.REVISION_CHANGE_NUMBER_FIELD_NUMBER, SteammessagesPublishedfileSteamclient.PublishedFileDetails.REVISION_CHANGE_NUMBER_FIELD_NUMBER, SteammessagesPublishedfileSteamclient.PublishedFileDetails.REVISION_CHANGE_NUMBER_FIELD_NUMBER, SteammessagesPublishedfileSteamclient.PublishedFileDetails.REVISION_CHANGE_NUMBER_FIELD_NUMBER}, m = "writeLoop", v = 1)
    public static final class C00871 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public C00871(Continuation<? super C00871> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return WebSocketWriter.this.writeLoop(null, this);
        }
    }

    public WebSocketWriter(ByteWriteChannel writeChannel, CoroutineContext coroutineContext, boolean z, ObjectPool<ByteBuffer> pool) {
        Intrinsics.checkNotNullParameter(writeChannel, "writeChannel");
        Intrinsics.checkNotNullParameter(coroutineContext, "coroutineContext");
        Intrinsics.checkNotNullParameter(pool, "pool");
        this.writeChannel = writeChannel;
        this.coroutineContext = coroutineContext;
        this.masking = z;
        this.pool = pool;
        this.queue = ChannelKt.Channel$default(8, null, null, 6, null);
        this.serializer = new Serializer();
        this.writeLoopJob = BuildersKt.launch(this, new CoroutineName("ws-writer"), CoroutineStart.ATOMIC, new WebSocketWriter$writeLoopJob$1(this, null));
    }

    @Override // kotlinx.coroutines.CoroutineScope
    public CoroutineContext getCoroutineContext() {
        return this.coroutineContext;
    }

    public final void setMasking(boolean z) {
        this.masking = z;
    }

    public final ObjectPool<ByteBuffer> getPool() {
        return this.pool;
    }

    public final SendChannel<Frame> getOutgoing() {
        return this.queue;
    }

    /* JADX WARN: Code duplicated, block: B:29:0x0085 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:30:0x0086  */
    /* JADX WARN: Code duplicated, block: B:33:0x0092 A[Catch: all -> 0x00bd, ChannelWriteException -> 0x00c2, TryCatch #6 {ChannelWriteException -> 0x00c2, all -> 0x00bd, blocks: (B:38:0x00b1, B:31:0x008a, B:33:0x0092, B:35:0x009a, B:48:0x00c7, B:50:0x00cb, B:51:0x00d5, B:52:0x00eb), top: B:79:0x00b1 }] */
    /* JADX WARN: Code duplicated, block: B:48:0x00c7 A[Catch: all -> 0x00bd, ChannelWriteException -> 0x00c2, TryCatch #6 {ChannelWriteException -> 0x00c2, all -> 0x00bd, blocks: (B:38:0x00b1, B:31:0x008a, B:33:0x0092, B:35:0x009a, B:48:0x00c7, B:50:0x00cb, B:51:0x00d5, B:52:0x00eb), top: B:79:0x00b1 }] */
    /* JADX WARN: Code duplicated, block: B:50:0x00cb A[Catch: all -> 0x00bd, ChannelWriteException -> 0x00c2, TryCatch #6 {ChannelWriteException -> 0x00c2, all -> 0x00bd, blocks: (B:38:0x00b1, B:31:0x008a, B:33:0x0092, B:35:0x009a, B:48:0x00c7, B:50:0x00cb, B:51:0x00d5, B:52:0x00eb), top: B:79:0x00b1 }] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v0, types: [int] */
    /* JADX WARN: Type inference failed for: r2v11 */
    /* JADX WARN: Type inference failed for: r2v12 */
    /* JADX WARN: Type inference failed for: r2v22 */
    /* JADX WARN: Type inference failed for: r2v23 */
    /* JADX WARN: Type inference failed for: r2v5 */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:36:0x00ae -> B:79:0x00b1). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:50:0x00cb -> B:41:0x00ba). Please report as a decompilation issue!!! */
    /*  JADX ERROR: StackOverflowError in pass: RegionMakerVisitor
        java.lang.StackOverflowError
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:731)
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:749)
        */
    public final java.lang.Object writeLoop(java.nio.ByteBuffer r9, kotlin.coroutines.Continuation<? super kotlin.Unit> r10) {
        /*
            Method dump skipped, instruction units count: 408
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.websocket.WebSocketWriter.writeLoop(java.nio.ByteBuffer, kotlin.coroutines.Continuation):java.lang.Object");
    }

    public final void drainQueueAndDiscard() {
        SendChannel.DefaultImpls.close$default(this.queue, null, 1, null);
        while (true) {
            try {
                Object objM8446getOrNullimpl = ChannelResult.m8446getOrNullimpl(this.queue.mo8438tryReceivePtdJZtk());
                if (objM8446getOrNullimpl == null) {
                    return;
                }
                if (!(objM8446getOrNullimpl instanceof Frame.Close) && !(objM8446getOrNullimpl instanceof Frame.Ping) && !(objM8446getOrNullimpl instanceof Frame.Pong)) {
                    if (objM8446getOrNullimpl instanceof FlushRequest) {
                        ((FlushRequest) objM8446getOrNullimpl).complete();
                    } else if (!(objM8446getOrNullimpl instanceof Frame.Text) && !(objM8446getOrNullimpl instanceof Frame.Binary)) {
                        throw new IllegalArgumentException("unknown message " + objM8446getOrNullimpl);
                    }
                }
            } catch (CancellationException unused) {
                return;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:59:0x0147 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:60:0x0148  */
    /* JADX WARN: Code duplicated, block: B:63:0x0154  */
    /* JADX WARN: Code duplicated, block: B:65:0x015a  */
    /* JADX WARN: Code duplicated, block: B:67:0x0160  */
    /* JADX WARN: Code duplicated, block: B:69:0x017a A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r12v1, types: [int] */
    /* JADX WARN: Type inference failed for: r12v10 */
    /* JADX WARN: Type inference failed for: r12v12 */
    /* JADX WARN: Type inference failed for: r12v19 */
    /* JADX WARN: Type inference failed for: r12v20 */
    /* JADX WARN: Type inference failed for: r12v21 */
    /* JADX WARN: Type inference failed for: r12v22 */
    /* JADX WARN: Type inference failed for: r12v23 */
    /* JADX WARN: Type inference failed for: r12v24 */
    /* JADX WARN: Type inference failed for: r12v25 */
    /* JADX WARN: Type inference failed for: r12v3 */
    /* JADX WARN: Type inference failed for: r13v9, types: [java.lang.StringBuilder] */
    /* JADX WARN: Type inference failed for: r2v10 */
    /* JADX WARN: Type inference failed for: r2v12 */
    /* JADX WARN: Type inference failed for: r2v21 */
    /* JADX WARN: Type inference failed for: r2v22 */
    /* JADX WARN: Type inference failed for: r2v23 */
    /* JADX WARN: Type inference failed for: r2v24 */
    /* JADX WARN: Type inference failed for: r2v4, types: [int] */
    /* JADX WARN: Type inference failed for: r2v6 */
    /* JADX WARN: Type inference failed for: r2v7 */
    /* JADX WARN: Type inference failed for: r2v8 */
    /* JADX WARN: Type inference failed for: r8v15, types: [T, java.lang.Object] */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:62:0x0152 -> B:71:0x0180). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:64:0x0158 -> B:71:0x0180). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:66:0x015e -> B:71:0x0180). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:68:0x0178 -> B:70:0x017b). Please report as a decompilation issue!!! */
    /*  JADX ERROR: StackOverflowError in pass: RegionMakerVisitor
        java.lang.StackOverflowError
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:731)
        	at jadx.core.utils.BlockUtils.traverseSuccessorsUntil(BlockUtils.java:749)
        */
    public final java.lang.Object drainQueueAndSerialize(io.ktor.websocket.Frame r12, java.nio.ByteBuffer r13, kotlin.coroutines.Continuation<? super java.lang.Boolean> r14) {
        /*
            Method dump skipped, instruction units count: 405
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.websocket.WebSocketWriter.drainQueueAndSerialize(io.ktor.websocket.Frame, java.nio.ByteBuffer, kotlin.coroutines.Continuation):java.lang.Object");
    }

    /* JADX WARN: Code duplicated, block: B:37:0x00b3 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object flush(Continuation<? super Unit> continuation) throws Throwable {
        C00861 c00861;
        FlushRequest flushRequest;
        Throwable th;
        FlushRequest flushRequest2;
        ClosedSendChannelException e;
        int i;
        FlushRequest flushRequest3;
        FlushRequest flushRequest4;
        Job job;
        if (continuation instanceof C00861) {
            c00861 = (C00861) continuation;
            int i2 = c00861.label;
            if ((i2 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00861.label = i2 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00861 = new C00861(continuation);
            }
        } else {
            c00861 = new C00861(continuation);
        }
        Object obj = c00861.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i3 = c00861.label;
        if (i3 != 0) {
            if (i3 == 1) {
                int i4 = c00861.I$0;
                flushRequest = (FlushRequest) c00861.L$1;
                flushRequest4 = (FlushRequest) c00861.L$0;
                try {
                    ResultKt.throwOnFailure(obj);
                } catch (ClosedSendChannelException e2) {
                    e = e2;
                    i = i4;
                    flushRequest3 = flushRequest4;
                    flushRequest2 = flushRequest;
                    flushRequest2.complete();
                    job = this.writeLoopJob;
                    c00861.L$0 = flushRequest3;
                    c00861.L$1 = SpillingKt.nullOutSpilledVariable(flushRequest2);
                    c00861.L$2 = SpillingKt.nullOutSpilledVariable(e);
                    c00861.I$0 = i;
                    c00861.label = 2;
                    if (job.join(c00861) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    flushRequest4 = flushRequest3;
                } catch (Throwable th2) {
                    th = th2;
                    flushRequest.complete();
                    throw th;
                }
            } else if (i3 == 2) {
                flushRequest3 = (FlushRequest) c00861.L$0;
                ResultKt.throwOnFailure(obj);
                flushRequest4 = flushRequest3;
            } else {
                if (i3 != 3) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            return Unit.INSTANCE;
        }
        ResultKt.throwOnFailure(obj);
        FlushRequest flushRequest5 = new FlushRequest((Job) getCoroutineContext().get(Job.Key));
        try {
            Channel<Object> channel = this.queue;
            c00861.L$0 = flushRequest5;
            c00861.L$1 = flushRequest5;
            c00861.I$0 = 0;
            c00861.label = 1;
            if (channel.send(flushRequest5, c00861) == coroutine_suspended) {
                return coroutine_suspended;
            }
            flushRequest4 = flushRequest5;
        } catch (ClosedSendChannelException e3) {
            flushRequest2 = flushRequest5;
            e = e3;
            i = 0;
            flushRequest3 = flushRequest2;
            flushRequest2.complete();
            job = this.writeLoopJob;
            c00861.L$0 = flushRequest3;
            c00861.L$1 = SpillingKt.nullOutSpilledVariable(flushRequest2);
            c00861.L$2 = SpillingKt.nullOutSpilledVariable(e);
            c00861.I$0 = i;
            c00861.label = 2;
            if (job.join(c00861) == coroutine_suspended) {
                return coroutine_suspended;
            }
            flushRequest4 = flushRequest3;
        } catch (Throwable th3) {
            flushRequest = flushRequest5;
            th = th3;
            flushRequest.complete();
            throw th;
        }
        c00861.L$0 = null;
        c00861.L$1 = null;
        c00861.L$2 = null;
        c00861.label = 3;
        if (flushRequest4.await(c00861) == coroutine_suspended) {
            return coroutine_suspended;
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: compiled from: WebSocketWriter.kt */
    public static final class FlushRequest {
        public final CompletableJob done;

        public FlushRequest(Job job) {
            this.done = JobKt.Job(job);
        }

        public final boolean complete() {
            return this.done.complete();
        }

        public final Object await(Continuation<? super Unit> continuation) {
            Object objJoin = this.done.join(continuation);
            return objJoin == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objJoin : Unit.INSTANCE;
        }
    }
}
