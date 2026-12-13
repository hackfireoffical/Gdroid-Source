package io.ktor.websocket;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.util.cio.ChannelIOException;
import io.ktor.util.logging.LoggerJvmKt;
import io.ktor.utils.io.core.BytePacketBuilderKt;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt___CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CompletableDeferredKt;
import kotlinx.coroutines.CompletableJob;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.ExceptionsKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;
import kotlinx.coroutines.channels.Channel;
import kotlinx.coroutines.channels.ChannelKt;
import kotlinx.coroutines.channels.ChannelResult;
import kotlinx.coroutines.channels.ClosedReceiveChannelException;
import kotlinx.coroutines.channels.ClosedSendChannelException;
import kotlinx.coroutines.channels.ReceiveChannel;
import kotlinx.coroutines.channels.SendChannel;
import kotlinx.io.Sink;
import org.slf4j.Logger;

/* JADX INFO: compiled from: DefaultWebSocketSession.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class DefaultWebSocketSessionImpl implements DefaultWebSocketSession, WebSocketSession {
    public final List<WebSocketExtension<?>> _extensions;
    public final Deferred<CloseReason> closeReason;
    public final CompletableDeferred<CloseReason> closeReasonRef;
    private volatile /* synthetic */ int closed;
    public final CompletableJob context;
    public final CoroutineContext coroutineContext;
    public final Channel<Frame> filtered;
    public final Channel<Frame> outgoingToBeProcessed;
    public long pingIntervalMillis;
    volatile /* synthetic */ Object pinger;
    public final WebSocketSession raw;
    private volatile /* synthetic */ int started;
    public long timeoutMillis;
    public static final Companion Companion = new Companion(null);
    public static final Frame.Pong EmptyPong = new Frame.Pong(new byte[0], NonDisposableHandle.INSTANCE);
    public static final /* synthetic */ AtomicReferenceFieldUpdater pinger$FU = AtomicReferenceFieldUpdater.newUpdater(DefaultWebSocketSessionImpl.class, Object.class, "pinger");
    public static final /* synthetic */ AtomicIntegerFieldUpdater closed$FU = AtomicIntegerFieldUpdater.newUpdater(DefaultWebSocketSessionImpl.class, "closed");
    public static final /* synthetic */ AtomicIntegerFieldUpdater started$FU = AtomicIntegerFieldUpdater.newUpdater(DefaultWebSocketSessionImpl.class, "started");

    /* JADX INFO: renamed from: io.ktor.websocket.DefaultWebSocketSessionImpl$checkMaxFrameSize$1, reason: invalid class name */
    /* JADX INFO: compiled from: DefaultWebSocketSession.kt */
    @DebugMetadata(c = "io.ktor.websocket.DefaultWebSocketSessionImpl", f = "DefaultWebSocketSession.kt", l = {361}, m = "checkMaxFrameSize", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return DefaultWebSocketSessionImpl.this.checkMaxFrameSize(null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.websocket.DefaultWebSocketSessionImpl$outgoingProcessorLoop$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: DefaultWebSocketSession.kt */
    @DebugMetadata(c = "io.ktor.websocket.DefaultWebSocketSessionImpl", f = "DefaultWebSocketSession.kt", l = {286, 290, 300}, m = "outgoingProcessorLoop", v = 1)
    public static final class C00791 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public C00791(Continuation<? super C00791> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return DefaultWebSocketSessionImpl.this.outgoingProcessorLoop(this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.websocket.DefaultWebSocketSessionImpl$sendCloseSequence$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: DefaultWebSocketSession.kt */
    @DebugMetadata(c = "io.ktor.websocket.DefaultWebSocketSessionImpl", f = "DefaultWebSocketSession.kt", l = {315}, m = "sendCloseSequence", v = 1)
    public static final class C00821 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;
        public /* synthetic */ Object result;

        public C00821(Continuation<? super C00821> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return DefaultWebSocketSessionImpl.this.sendCloseSequence(null, null, this);
        }
    }

    public DefaultWebSocketSessionImpl(WebSocketSession raw, long j, long j2) {
        Intrinsics.checkNotNullParameter(raw, "raw");
        this.raw = raw;
        this.pinger = null;
        CompletableDeferred<CloseReason> completableDeferredCompletableDeferred$default = CompletableDeferredKt.CompletableDeferred$default(null, 1, null);
        this.closeReasonRef = completableDeferredCompletableDeferred$default;
        this.filtered = ChannelKt.Channel$default(8, null, null, 6, null);
        this.outgoingToBeProcessed = ChannelKt.Channel$default(UtilsKt.getOUTGOING_CHANNEL_CAPACITY(), null, null, 6, null);
        this.closed = 0;
        CompletableJob completableJobJob = JobKt.Job((Job) raw.getCoroutineContext().get(Job.Key));
        this.context = completableJobJob;
        this._extensions = new ArrayList();
        this.started = 0;
        this.coroutineContext = raw.getCoroutineContext().plus(completableJobJob).plus(new CoroutineName("ws-default"));
        this.pingIntervalMillis = j;
        this.timeoutMillis = j2;
        this.closeReason = completableDeferredCompletableDeferred$default;
    }

    @Override // io.ktor.websocket.WebSocketSession
    public /* bridge */ Object send(Frame frame, Continuation<? super Unit> continuation) {
        return super.send(frame, continuation);
    }

    @Override // io.ktor.websocket.WebSocketSession
    public ReceiveChannel<Frame> getIncoming() {
        return this.filtered;
    }

    @Override // io.ktor.websocket.WebSocketSession
    public SendChannel<Frame> getOutgoing() {
        return this.outgoingToBeProcessed;
    }

    public List<WebSocketExtension<?>> getExtensions() {
        return this._extensions;
    }

    @Override // kotlinx.coroutines.CoroutineScope
    public CoroutineContext getCoroutineContext() {
        return this.coroutineContext;
    }

    @Override // io.ktor.websocket.WebSocketSession
    public long getMaxFrameSize() {
        return this.raw.getMaxFrameSize();
    }

    @Override // io.ktor.websocket.WebSocketSession
    public void setMaxFrameSize(long j) {
        this.raw.setMaxFrameSize(j);
    }

    public long getPingIntervalMillis() {
        return this.pingIntervalMillis;
    }

    public long getTimeoutMillis() {
        return this.timeoutMillis;
    }

    @Override // io.ktor.websocket.DefaultWebSocketSession
    public void start(List<? extends WebSocketExtension<?>> negotiatedExtensions) {
        Intrinsics.checkNotNullParameter(negotiatedExtensions, "negotiatedExtensions");
        if (!started$FU.compareAndSet(this, 0, 1)) {
            throw new IllegalStateException(("WebSocket session " + this + " is already started.").toString());
        }
        Logger logger = DefaultWebSocketSessionKt.getLOGGER();
        if (LoggerJvmKt.isTraceEnabled(logger)) {
            logger.trace("Starting default WebSocketSession(" + this + ") with negotiated extensions: " + CollectionsKt___CollectionsKt.joinToString$default(negotiatedExtensions, null, null, null, 0, null, null, 63, null));
        }
        this._extensions.addAll(negotiatedExtensions);
        runOrCancelPinger();
        BuildersKt__Builders_commonKt.launch$default(this, null, null, new AnonymousClass2(runIncomingProcessor(PingPongKt.ponger(this, getOutgoing())), runOutgoingProcessor(), this, null), 3, null);
    }

    /* JADX INFO: renamed from: io.ktor.websocket.DefaultWebSocketSessionImpl$start$2, reason: invalid class name */
    /* JADX INFO: compiled from: DefaultWebSocketSession.kt */
    @DebugMetadata(c = "io.ktor.websocket.DefaultWebSocketSessionImpl$start$2", f = "DefaultWebSocketSession.kt", l = {165, 166}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        public final /* synthetic */ Job $incomingJob;
        public final /* synthetic */ Job $outgoingJob;
        public int label;
        public final /* synthetic */ DefaultWebSocketSessionImpl this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass2(Job job, Job job2, DefaultWebSocketSessionImpl defaultWebSocketSessionImpl, Continuation<? super AnonymousClass2> continuation) {
            super(2, continuation);
            this.$incomingJob = job;
            this.$outgoingJob = job2;
            this.this$0 = defaultWebSocketSessionImpl;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return new AnonymousClass2(this.$incomingJob, this.$outgoingJob, this.this$0, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass2) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i != 0) {
                if (i == 1) {
                    ResultKt.throwOnFailure(obj);
                } else {
                    if (i != 2) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                Job.DefaultImpls.cancel$default(this.this$0.context, null, 1, null);
                return Unit.INSTANCE;
            }
            ResultKt.throwOnFailure(obj);
            Job job = this.$incomingJob;
            this.label = 1;
            if (job.join(this) == coroutine_suspended) {
                return coroutine_suspended;
            }
            Job job2 = this.$outgoingJob;
            this.label = 2;
            if (job2.join(this) == coroutine_suspended) {
                return coroutine_suspended;
            }
            Job.DefaultImpls.cancel$default(this.this$0.context, null, 1, null);
            return Unit.INSTANCE;
        }
    }

    @Override // io.ktor.websocket.WebSocketSession
    public Object flush(Continuation<? super Unit> continuation) {
        Object objFlush = this.raw.flush(continuation);
        return objFlush == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objFlush : Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: io.ktor.websocket.DefaultWebSocketSessionImpl$runIncomingProcessor$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: DefaultWebSocketSession.kt */
    @DebugMetadata(c = "io.ktor.websocket.DefaultWebSocketSessionImpl$runIncomingProcessor$1", f = "DefaultWebSocketSession.kt", l = {406, 207, 260, 213, 214, 216, 231, 246, 260, 260, 260, 260}, m = "invokeSuspend", v = 1)
    public static final class C00801 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        public final /* synthetic */ SendChannel<Frame.Ping> $ponger;
        public int I$0;
        public int I$1;
        public int I$2;
        public int I$3;
        public /* synthetic */ Object L$0;
        public Object L$1;
        public Object L$10;
        public Object L$11;
        public Object L$12;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public Object L$6;
        public Object L$7;
        public Object L$8;
        public Object L$9;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Multi-variable type inference failed */
        public C00801(SendChannel<? super Frame.Ping> sendChannel, Continuation<? super C00801> continuation) {
            super(2, continuation);
            this.$ponger = sendChannel;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            C00801 c00801 = DefaultWebSocketSessionImpl.this.new C00801(this.$ponger, continuation);
            c00801.L$0 = obj;
            return c00801;
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00801) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:101:0x0437  */
        /* JADX WARN: Code duplicated, block: B:106:0x0445 A[Catch: all -> 0x04ae, TRY_LEAVE, TryCatch #16 {all -> 0x04ae, blocks: (B:104:0x043f, B:106:0x0445), top: B:335:0x043f }] */
        /* JADX WARN: Code duplicated, block: B:112:0x0487 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:113:0x0488  */
        /* JADX WARN: Code duplicated, block: B:329:0x02f9 A[EXC_TOP_SPLITTER, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:331:0x02ef A[EXC_TOP_SPLITTER, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:335:0x043f A[EXC_TOP_SPLITTER, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:337:0x02a5 A[EXC_TOP_SPLITTER, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:396:? A[RETURN, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:46:0x0290 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:47:0x0291  */
        /* JADX WARN: Code duplicated, block: B:54:0x02ba  */
        /* JADX WARN: Code duplicated, block: B:59:0x02e7  */
        /* JADX WARN: Code duplicated, block: B:66:0x0308 A[Catch: all -> 0x02db, TRY_ENTER, TRY_LEAVE, TryCatch #41 {all -> 0x02db, blocks: (B:55:0x02bc, B:66:0x0308), top: B:378:0x02bc }] */
        /* JADX WARN: Code duplicated, block: B:70:0x0352 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:71:0x0353  */
        /* JADX WARN: Code duplicated, block: B:77:0x0377  */
        /* JADX WARN: Code duplicated, block: B:83:0x03a0  */
        /* JADX WARN: Code duplicated, block: B:86:0x03b0  */
        /* JADX WARN: Code duplicated, block: B:88:0x040e A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:89:0x040f  */
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Not initialized variable reg: 13, insn: 0x00c6: MOVE (r4 I:??[OBJECT, ARRAY]) = (r13 I:??[OBJECT, ARRAY]), block:B:19:0x00c5 */
        /* JADX WARN: Not initialized variable reg: 14, insn: 0x00c7: MOVE (r6 I:??[OBJECT, ARRAY]) = (r14 I:??[OBJECT, ARRAY]), block:B:19:0x00c5 */
        /* JADX WARN: Not initialized variable reg: 15, insn: 0x00c8: MOVE (r7 I:??[OBJECT, ARRAY]) = (r15 I:??[OBJECT, ARRAY]), block:B:19:0x00c5 */
        /* JADX WARN: Type inference failed for: r2v55, types: [T, kotlinx.io.Sink] */
        /* JADX WARN: Type inference failed for: r8v36, types: [T, io.ktor.websocket.Frame, java.lang.Object] */
        /* JADX WARN: Type inference failed for: r8v52 */
        /* JADX WARN: Type inference failed for: r8v68 */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:126:0x04b4 -> B:205:0x073d). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:172:0x05d1 -> B:206:0x0745). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:202:0x0726 -> B:362:0x072c). Please report as a decompilation issue!!! */
        /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
            jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
            	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
            	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
            	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
            */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final java.lang.Object invokeSuspend(java.lang.Object r39) {
            /*
                Method dump skipped, instruction units count: 2490
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: io.ktor.websocket.DefaultWebSocketSessionImpl.C00801.invokeSuspend(java.lang.Object):java.lang.Object");
        }
    }

    public final Job runIncomingProcessor(SendChannel<? super Frame.Ping> sendChannel) {
        return BuildersKt__Builders_commonKt.launch$default(this, DefaultWebSocketSessionKt.IncomingProcessorCoroutineName.plus(Dispatchers.getUnconfined()), null, new C00801(sendChannel, null), 2, null);
    }

    public final Job runOutgoingProcessor() {
        return BuildersKt.launch(this, DefaultWebSocketSessionKt.OutgoingProcessorCoroutineName.plus(Dispatchers.getUnconfined()), CoroutineStart.UNDISPATCHED, new C00811(null));
    }

    /* JADX INFO: renamed from: io.ktor.websocket.DefaultWebSocketSessionImpl$runOutgoingProcessor$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: DefaultWebSocketSession.kt */
    @DebugMetadata(c = "io.ktor.websocket.DefaultWebSocketSessionImpl$runOutgoingProcessor$1", f = "DefaultWebSocketSession.kt", l = {270, 281, 281, 281, 274, 281, 281, 278, 281, 281}, m = "invokeSuspend", v = 1)
    public static final class C00811 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        public Object L$0;
        public int label;

        public C00811(Continuation<? super C00811> continuation) {
            super(2, continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return DefaultWebSocketSessionImpl.this.new C00811(continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00811) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:28:0x0064 A[RETURN] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            WebSocketSession webSocketSession;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                try {
                    switch (this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            DefaultWebSocketSessionImpl defaultWebSocketSessionImpl = DefaultWebSocketSessionImpl.this;
                            this.label = 1;
                            if (defaultWebSocketSessionImpl.outgoingProcessorLoop(this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            ReceiveChannel.DefaultImpls.cancel$default(DefaultWebSocketSessionImpl.this.outgoingToBeProcessed, null, 1, null);
                            webSocketSession = DefaultWebSocketSessionImpl.this.raw;
                            this.label = 2;
                            if (WebSocketSessionKt.close$default(webSocketSession, null, this, 1, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            return Unit.INSTANCE;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            ReceiveChannel.DefaultImpls.cancel$default(DefaultWebSocketSessionImpl.this.outgoingToBeProcessed, null, 1, null);
                            webSocketSession = DefaultWebSocketSessionImpl.this.raw;
                            this.label = 2;
                            if (WebSocketSessionKt.close$default(webSocketSession, null, this, 1, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            return Unit.INSTANCE;
                        case 2:
                        case 3:
                        case 4:
                        case 6:
                        case 7:
                        case 9:
                            ResultKt.throwOnFailure(obj);
                            return Unit.INSTANCE;
                        case 5:
                            ResultKt.throwOnFailure(obj);
                            ReceiveChannel.DefaultImpls.cancel$default(DefaultWebSocketSessionImpl.this.outgoingToBeProcessed, null, 1, null);
                            WebSocketSession webSocketSession2 = DefaultWebSocketSessionImpl.this.raw;
                            this.L$0 = null;
                            this.label = 6;
                            if (WebSocketSessionKt.close$default(webSocketSession2, null, this, 1, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            return Unit.INSTANCE;
                        case 8:
                            ResultKt.throwOnFailure(obj);
                            ReceiveChannel.DefaultImpls.cancel$default(DefaultWebSocketSessionImpl.this.outgoingToBeProcessed, null, 1, null);
                            WebSocketSession webSocketSession3 = DefaultWebSocketSessionImpl.this.raw;
                            this.L$0 = null;
                            this.label = 9;
                            if (WebSocketSessionKt.close$default(webSocketSession3, null, this, 1, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            return Unit.INSTANCE;
                        case 10:
                            Throwable th = (Throwable) this.L$0;
                            ResultKt.throwOnFailure(obj);
                            throw th;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                } catch (ChannelIOException unused) {
                    ReceiveChannel.DefaultImpls.cancel$default(DefaultWebSocketSessionImpl.this.outgoingToBeProcessed, null, 1, null);
                    WebSocketSession webSocketSession4 = DefaultWebSocketSessionImpl.this.raw;
                    this.label = 7;
                    if (WebSocketSessionKt.close$default(webSocketSession4, null, this, 1, null) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } catch (CancellationException e) {
                    DefaultWebSocketSessionImpl defaultWebSocketSessionImpl2 = DefaultWebSocketSessionImpl.this;
                    CloseReason closeReason = new CloseReason(CloseReason.Codes.NORMAL, "");
                    this.L$0 = SpillingKt.nullOutSpilledVariable(e);
                    this.label = 5;
                    if (DefaultWebSocketSessionImpl.sendCloseSequence$default(defaultWebSocketSessionImpl2, closeReason, null, this, 2, null) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } catch (ClosedReceiveChannelException unused2) {
                    ReceiveChannel.DefaultImpls.cancel$default(DefaultWebSocketSessionImpl.this.outgoingToBeProcessed, null, 1, null);
                    WebSocketSession webSocketSession5 = DefaultWebSocketSessionImpl.this.raw;
                    this.label = 4;
                    if (WebSocketSessionKt.close$default(webSocketSession5, null, this, 1, null) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } catch (ClosedSendChannelException unused3) {
                    ReceiveChannel.DefaultImpls.cancel$default(DefaultWebSocketSessionImpl.this.outgoingToBeProcessed, null, 1, null);
                    WebSocketSession webSocketSession6 = DefaultWebSocketSessionImpl.this.raw;
                    this.label = 3;
                    if (WebSocketSessionKt.close$default(webSocketSession6, null, this, 1, null) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } catch (Throwable th2) {
                    DefaultWebSocketSessionImpl.this.outgoingToBeProcessed.cancel(ExceptionsKt.CancellationException("Failed to send frame", th2));
                    WebSocketSession webSocketSession7 = DefaultWebSocketSessionImpl.this.raw;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(th2);
                    this.label = 8;
                    if (WebSocketSessionKt.closeExceptionally(webSocketSession7, th2, this) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
            } catch (Throwable th3) {
                ReceiveChannel.DefaultImpls.cancel$default(DefaultWebSocketSessionImpl.this.outgoingToBeProcessed, null, 1, null);
                WebSocketSession webSocketSession8 = DefaultWebSocketSessionImpl.this.raw;
                this.L$0 = th3;
                this.label = 10;
                if (WebSocketSessionKt.close$default(webSocketSession8, null, this, 1, null) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                throw th3;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:21:0x006e A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:22:0x006f  */
    /* JADX WARN: Code duplicated, block: B:25:0x007b  */
    /* JADX WARN: Code duplicated, block: B:27:0x008b  */
    /* JADX WARN: Code duplicated, block: B:33:0x00c5  */
    /* JADX WARN: Code duplicated, block: B:35:0x00c9  */
    /* JADX WARN: Code duplicated, block: B:39:0x00d0  */
    /* JADX WARN: Code duplicated, block: B:42:0x00f0 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:43:0x00f1  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:43:0x00f1 -> B:19:0x005f). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    public final java.lang.Object outgoingProcessorLoop(kotlin.coroutines.Continuation<? super kotlin.Unit> r14) {
        /*
            Method dump skipped, instruction units count: 248
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.websocket.DefaultWebSocketSessionImpl.outgoingProcessorLoop(kotlin.coroutines.Continuation):java.lang.Object");
    }

    public static /* synthetic */ Object sendCloseSequence$default(DefaultWebSocketSessionImpl defaultWebSocketSessionImpl, CloseReason closeReason, Throwable th, Continuation continuation, int i, Object obj) {
        if ((i & 2) != 0) {
            th = null;
        }
        return defaultWebSocketSessionImpl.sendCloseSequence(closeReason, th, continuation);
    }

    /* JADX WARN: Code duplicated, block: B:45:0x00dd  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object sendCloseSequence(CloseReason closeReason, Throwable th, Continuation<? super Unit> continuation) throws Throwable {
        C00821 c00821;
        CloseReason closeReason2;
        Throwable th2;
        CloseReason closeReason3;
        if (continuation instanceof C00821) {
            c00821 = (C00821) continuation;
            int i = c00821.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00821.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00821 = new C00821(continuation);
            }
        } else {
            c00821 = new C00821(continuation);
        }
        Object obj = c00821.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00821.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            if (!tryClose()) {
                return Unit.INSTANCE;
            }
            Logger logger = DefaultWebSocketSessionKt.getLOGGER();
            if (LoggerJvmKt.isTraceEnabled(logger)) {
                logger.trace("Sending Close Sequence for session " + this + " with reason " + closeReason + " and exception " + th);
            }
            this.context.complete();
            closeReason2 = closeReason == null ? new CloseReason(CloseReason.Codes.NORMAL, "") : closeReason;
            try {
                runOrCancelPinger();
                if (closeReason2.getCode() != CloseReason.Codes.CLOSED_ABNORMALLY.getCode()) {
                    SendChannel<Frame> outgoing = this.raw.getOutgoing();
                    Frame.Close close = new Frame.Close(closeReason2);
                    c00821.L$0 = SpillingKt.nullOutSpilledVariable(closeReason);
                    c00821.L$1 = th;
                    c00821.L$2 = closeReason2;
                    c00821.label = 1;
                    if (outgoing.send(close, c00821) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    closeReason3 = closeReason2;
                    closeReason2 = closeReason3;
                }
            } catch (Throwable th3) {
                CloseReason closeReason4 = closeReason2;
                th2 = th3;
                closeReason3 = closeReason4;
                this.closeReasonRef.complete(closeReason3);
                if (th != null) {
                    this.outgoingToBeProcessed.close(th);
                    this.filtered.close(th);
                }
                throw th2;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            closeReason3 = (CloseReason) c00821.L$2;
            th = (Throwable) c00821.L$1;
            try {
                ResultKt.throwOnFailure(obj);
                closeReason2 = closeReason3;
            } catch (Throwable th4) {
                th2 = th4;
                this.closeReasonRef.complete(closeReason3);
                if (th != null) {
                    this.outgoingToBeProcessed.close(th);
                    this.filtered.close(th);
                }
                throw th2;
            }
        }
        this.closeReasonRef.complete(closeReason2);
        if (th != null) {
            this.outgoingToBeProcessed.close(th);
            this.filtered.close(th);
        }
        return Unit.INSTANCE;
    }

    public final boolean tryClose() {
        return closed$FU.compareAndSet(this, 0, 1);
    }

    public final void runOrCancelPinger() {
        long pingIntervalMillis = getPingIntervalMillis();
        SendChannel<Frame.Pong> sendChannelPinger = (this.closed == 0 && pingIntervalMillis > 0) ? PingPongKt.pinger(this, this.raw.getOutgoing(), pingIntervalMillis, getTimeoutMillis(), new DefaultWebSocketSessionImpl$runOrCancelPinger$newPinger$1(this, null)) : null;
        SendChannel sendChannel = (SendChannel) pinger$FU.getAndSet(this, sendChannelPinger);
        if (sendChannel != null) {
            SendChannel.DefaultImpls.close$default(sendChannel, null, 1, null);
        }
        if (sendChannelPinger != null) {
            ChannelResult.m8449isSuccessimpl(sendChannelPinger.mo8439trySendJP2dKIU(EmptyPong));
        }
        if (this.closed == 0 || sendChannelPinger == null) {
            return;
        }
        runOrCancelPinger();
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object checkMaxFrameSize(Sink sink, Frame frame, Continuation<? super Unit> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        int i;
        if (continuation instanceof AnonymousClass1) {
            anonymousClass1 = (AnonymousClass1) continuation;
            int i2 = anonymousClass1.label;
            if ((i2 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                anonymousClass1.label = i2 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                anonymousClass1 = new AnonymousClass1(continuation);
            }
        } else {
            anonymousClass1 = new AnonymousClass1(continuation);
        }
        Object obj = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i3 = anonymousClass1.label;
        if (i3 == 0) {
            ResultKt.throwOnFailure(obj);
            int length = frame.getData().length + (sink != null ? BytePacketBuilderKt.getSize(sink) : 0);
            if (length > getMaxFrameSize()) {
                if (sink != null) {
                    sink.close();
                }
                CloseReason closeReason = new CloseReason(CloseReason.Codes.TOO_BIG, "Frame is too big: " + length + ". Max size is " + getMaxFrameSize());
                anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(sink);
                anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(frame);
                anonymousClass1.I$0 = length;
                anonymousClass1.label = 1;
                if (WebSocketSessionKt.close(this, closeReason, anonymousClass1) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                i = length;
            } else {
                return Unit.INSTANCE;
            }
        } else {
            if (i3 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            i = anonymousClass1.I$0;
            ResultKt.throwOnFailure(obj);
        }
        throw new FrameTooBigException(i);
    }

    public final Frame processIncomingExtensions(Frame frame) {
        Iterator<T> it = getExtensions().iterator();
        while (it.hasNext()) {
            frame = ((WebSocketExtension) it.next()).processIncomingFrame(frame);
        }
        return frame;
    }

    public final Frame processOutgoingExtensions(Frame frame) {
        Iterator<T> it = getExtensions().iterator();
        while (it.hasNext()) {
            frame = ((WebSocketExtension) it.next()).processOutgoingFrame(frame);
        }
        return frame;
    }

    /* JADX INFO: compiled from: DefaultWebSocketSession.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }
    }
}
