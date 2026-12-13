package io.ktor.client.engine.cio;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverLogin;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesPublishedfileSteamclient;
import io.ktor.client.plugins.HttpTimeoutCapability;
import io.ktor.client.plugins.HttpTimeoutConfig;
import io.ktor.client.plugins.HttpTimeoutKt;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestData;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.HttpResponseData;
import io.ktor.client.request.UnixSocketSettings;
import io.ktor.client.utils.ExceptionUtilsJvmKt;
import io.ktor.http.HttpHeaders;
import io.ktor.http.HttpStatusCode;
import io.ktor.network.sockets.Connection;
import io.ktor.network.sockets.InetSocketAddress;
import io.ktor.network.sockets.SocketAddress;
import io.ktor.network.tls.TLSConfigBuilder;
import io.ktor.network.tls.TLSConfigBuilderKt;
import io.ktor.util.date.DateJvmKt;
import io.ktor.util.date.GMTDate;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteWriteChannel;
import io.ktor.utils.io.ByteWriteChannelOperationsKt;
import java.io.Closeable;
import java.net.Proxy;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CompletableDeferredKt;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.TimeoutKt;
import kotlinx.coroutines.channels.Channel;
import kotlinx.coroutines.channels.ChannelKt;
import kotlinx.coroutines.channels.ChannelResult;

/* JADX INFO: compiled from: Endpoint.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class Endpoint implements CoroutineScope, Closeable {
    public static final Companion Companion = new Companion(null);
    public static final /* synthetic */ AtomicIntegerFieldUpdater connections$FU = AtomicIntegerFieldUpdater.newUpdater(Endpoint.class, "connections");
    public final CIOEngineConfig config;
    public final ConnectionFactory connectionFactory;
    private volatile /* synthetic */ int connections;
    public final CoroutineContext coroutineContext;
    public final Channel<RequestTask> deliveryPoint;
    public final String host;
    volatile /* synthetic */ long lastActivity;
    public final long maxEndpointIdleTime;
    public final Function0<Unit> onDone;
    public final int port;
    public final Proxy proxy;
    public final boolean secure;
    public final Job timeout;
    public final UnixSocketSettings unixSocket;

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.Endpoint$connect$1, reason: invalid class name */
    /* JADX INFO: compiled from: Endpoint.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.Endpoint", f = "Endpoint.kt", l = {221, 223, 237, 251}, m = "connect", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public int I$0;
        public int I$1;
        public int I$2;
        public int I$3;
        public long J$0;
        public long J$1;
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
            return Endpoint.this.connect(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.Endpoint$createPipeline$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Endpoint.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.Endpoint", f = "Endpoint.kt", l = {184}, m = "createPipeline", v = 1)
    public static final class C00341 extends ContinuationImpl {
        public Object L$0;
        public int label;
        public /* synthetic */ Object result;

        public C00341(Continuation<? super C00341> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return Endpoint.this.createPipeline(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.Endpoint$execute$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Endpoint.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.Endpoint", f = "Endpoint.kt", l = {SteammessagesPublishedfileSteamclient.PublishedFileDetails.REVISION_CHANGE_NUMBER_FIELD_NUMBER, 73, 74}, m = "execute", v = 1)
    public static final class C00351 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public int label;
        public /* synthetic */ Object result;

        public C00351(Continuation<? super C00351> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return Endpoint.this.execute(null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.Endpoint$makeDedicatedRequest$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Endpoint.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.Endpoint", f = "Endpoint.kt", l = {SteammessagesClientserverLogin.CMsgClientLogon.SUPPORTS_RATE_LIMIT_RESPONSE_FIELD_NUMBER, 131, 133, 134}, m = "makeDedicatedRequest", v = 1)
    public static final class C00361 extends ContinuationImpl {
        public int I$0;
        public long J$0;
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

        public C00361(Continuation<? super C00361> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return Endpoint.this.makeDedicatedRequest(null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.Endpoint$makePipelineRequest$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Endpoint.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.Endpoint", f = "Endpoint.kt", l = {SteammessagesClientserverLogin.CMsgClientLogon.OTP_IDENTIFIER_FIELD_NUMBER, SteammessagesClientserverLogin.CMsgClientLogon.GAME_SERVER_APP_ID_FIELD_NUMBER}, m = "makePipelineRequest", v = 1)
    public static final class C00371 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public int label;
        public /* synthetic */ Object result;

        public C00371(Continuation<? super C00371> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return Endpoint.this.makePipelineRequest(null, this);
        }
    }

    public Endpoint(String host, int i, Proxy proxy, boolean z, CIOEngineConfig config, ConnectionFactory connectionFactory, CoroutineContext coroutineContext, Function0<Unit> onDone, UnixSocketSettings unixSocketSettings) {
        Intrinsics.checkNotNullParameter(host, "host");
        Intrinsics.checkNotNullParameter(config, "config");
        Intrinsics.checkNotNullParameter(connectionFactory, "connectionFactory");
        Intrinsics.checkNotNullParameter(coroutineContext, "coroutineContext");
        Intrinsics.checkNotNullParameter(onDone, "onDone");
        this.host = host;
        this.port = i;
        this.proxy = proxy;
        this.secure = z;
        this.config = config;
        this.connectionFactory = connectionFactory;
        this.coroutineContext = coroutineContext;
        this.onDone = onDone;
        this.unixSocket = unixSocketSettings;
        this.lastActivity = DateJvmKt.getTimeMillis();
        this.connections = 0;
        this.deliveryPoint = ChannelKt.Channel$default(0, null, null, 7, null);
        this.maxEndpointIdleTime = ((long) 2) * config.getEndpoint().getConnectTimeout();
        this.timeout = BuildersKt__Builders_commonKt.launch$default(this, getCoroutineContext().plus(new CoroutineName("cio-endpoint-timeout")), null, new Endpoint$timeout$1(this, null), 2, null);
    }

    @Override // kotlinx.coroutines.CoroutineScope
    public CoroutineContext getCoroutineContext() {
        return this.coroutineContext;
    }

    /* JADX WARN: Code duplicated, block: B:36:0x00c9 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r10v3 */
    public final Object execute(HttpRequestData httpRequestData, CoroutineContext coroutineContext, Continuation<? super HttpResponseData> continuation) throws Throwable {
        C00351 c00351;
        RequestTask requestTask;
        CoroutineContext coroutineContext2;
        CompletableDeferred completableDeferred;
        Throwable th;
        Object obj;
        if (continuation instanceof C00351) {
            c00351 = (C00351) continuation;
            int i = c00351.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00351.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00351 = new C00351(continuation);
            }
        } else {
            c00351 = new C00351(continuation);
        }
        Object objMakeDedicatedRequest = c00351.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00351.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objMakeDedicatedRequest);
            this.lastActivity = DateJvmKt.getTimeMillis();
            if (!this.config.getPipelining() || EngineTasksKt.requiresDedicatedConnection(httpRequestData)) {
                c00351.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                c00351.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext);
                c00351.label = 1;
                objMakeDedicatedRequest = makeDedicatedRequest(httpRequestData, coroutineContext, c00351);
                return objMakeDedicatedRequest == coroutine_suspended ? coroutine_suspended : objMakeDedicatedRequest;
            }
            CompletableDeferred completableDeferredCompletableDeferred$default = CompletableDeferredKt.CompletableDeferred$default(null, 1, null);
            requestTask = new RequestTask(httpRequestData, completableDeferredCompletableDeferred$default, coroutineContext);
            try {
                c00351.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                c00351.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext);
                c00351.L$2 = completableDeferredCompletableDeferred$default;
                c00351.L$3 = requestTask;
                c00351.label = 2;
                if (makePipelineRequest(requestTask, c00351) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                coroutineContext2 = coroutineContext;
                completableDeferred = completableDeferredCompletableDeferred$default;
                obj = httpRequestData;
                c00351.L$0 = SpillingKt.nullOutSpilledVariable(obj);
                c00351.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext2);
                c00351.L$2 = SpillingKt.nullOutSpilledVariable(completableDeferred);
                c00351.L$3 = requestTask;
                c00351.label = 3;
                objMakeDedicatedRequest = completableDeferred.await(c00351);
                if (objMakeDedicatedRequest == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } catch (Throwable th2) {
                th = th2;
                httpRequestData = requestTask;
                httpRequestData.getResponse().completeExceptionally(th);
                throw th;
            }
        } else {
            if (i2 == 1) {
                ResultKt.throwOnFailure(objMakeDedicatedRequest);
            }
            try {
                if (i2 == 2) {
                    RequestTask requestTask2 = (RequestTask) c00351.L$3;
                    completableDeferred = (CompletableDeferred) c00351.L$2;
                    CoroutineContext coroutineContext3 = (CoroutineContext) c00351.L$1;
                    Object obj2 = (HttpRequestData) c00351.L$0;
                    ResultKt.throwOnFailure(objMakeDedicatedRequest);
                    coroutineContext2 = coroutineContext3;
                    requestTask = requestTask2;
                    obj = obj2;
                    c00351.L$0 = SpillingKt.nullOutSpilledVariable(obj);
                    c00351.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext2);
                    c00351.L$2 = SpillingKt.nullOutSpilledVariable(completableDeferred);
                    c00351.L$3 = requestTask;
                    c00351.label = 3;
                    objMakeDedicatedRequest = completableDeferred.await(c00351);
                    if (objMakeDedicatedRequest == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i2 != 3) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(objMakeDedicatedRequest);
                }
            } catch (Throwable th3) {
                th = th3;
                httpRequestData.getResponse().completeExceptionally(th);
                throw th;
            }
        }
        return objMakeDedicatedRequest;
    }

    /* JADX WARN: Code duplicated, block: B:35:0x0094 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object makePipelineRequest(RequestTask requestTask, Continuation<? super Unit> continuation) throws Throwable {
        C00371 c00371;
        int i;
        RequestTask requestTask2;
        Throwable th;
        Channel<RequestTask> channel;
        if (continuation instanceof C00371) {
            c00371 = (C00371) continuation;
            int i2 = c00371.label;
            if ((i2 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00371.label = i2 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00371 = new C00371(continuation);
            }
        } else {
            c00371 = new C00371(continuation);
        }
        Object obj = c00371.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i3 = c00371.label;
        if (i3 == 0) {
            ResultKt.throwOnFailure(obj);
            if (ChannelResult.m8449isSuccessimpl(this.deliveryPoint.mo8439trySendJP2dKIU(requestTask))) {
                return Unit.INSTANCE;
            }
            i = this.connections;
            if (i < this.config.getEndpoint().getMaxConnectionsPerRoute()) {
                try {
                    HttpRequestData request = requestTask.getRequest();
                    c00371.L$0 = requestTask;
                    c00371.I$0 = i;
                    c00371.label = 1;
                    if (createPipeline(request, c00371) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } catch (Throwable th2) {
                    requestTask2 = requestTask;
                    th = th2;
                    requestTask2.getResponse().completeExceptionally(th);
                    throw th;
                }
            }
            channel = this.deliveryPoint;
            c00371.L$0 = SpillingKt.nullOutSpilledVariable(requestTask);
            c00371.I$0 = i;
            c00371.label = 2;
            if (channel.send(requestTask, c00371) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else if (i3 == 1) {
            int i4 = c00371.I$0;
            requestTask2 = (RequestTask) c00371.L$0;
            try {
                ResultKt.throwOnFailure(obj);
                i = i4;
                requestTask = requestTask2;
                channel = this.deliveryPoint;
                c00371.L$0 = SpillingKt.nullOutSpilledVariable(requestTask);
                c00371.I$0 = i;
                c00371.label = 2;
                if (channel.send(requestTask, c00371) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } catch (Throwable th3) {
                th = th3;
                requestTask2.getResponse().completeExceptionally(th);
                throw th;
            }
        } else {
            if (i3 != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
        }
        return Unit.INSTANCE;
    }

    /* JADX WARN: Code duplicated, block: B:58:0x0232 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:8:0x001a  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Not initialized variable reg: 14, insn: 0x009e: MOVE (r9 I:??[OBJECT, ARRAY]) = (r14 I:??[OBJECT, ARRAY]), block:B:26:0x009e */
    /* JADX WARN: Type inference failed for: r24v0, types: [io.ktor.client.engine.cio.Endpoint] */
    /* JADX WARN: Type inference failed for: r8v13 */
    /* JADX WARN: Type inference failed for: r8v5, types: [int] */
    /* JADX WARN: Type inference failed for: r8v9 */
    public final Object makeDedicatedRequest(HttpRequestData httpRequestData, CoroutineContext coroutineContext, Continuation<? super HttpResponseData> continuation) throws Throwable {
        C00361 c00361;
        HttpRequestData httpRequestData2;
        HttpRequestData httpRequestData3;
        HttpRequestData httpRequestData4;
        CoroutineContext coroutineContext2;
        ByteWriteChannel byteWriteChannelHandleHalfClosed;
        Object obj;
        HttpRequestData httpRequestData5;
        SocketAddress socketAddress;
        Connection connection;
        ByteReadChannel byteReadChannel;
        long j;
        GMTDate gMTDate;
        CoroutineContext coroutineContext3;
        ByteWriteChannel byteWriteChannel;
        ?? r8;
        if (continuation instanceof C00361) {
            c00361 = (C00361) continuation;
            int i = c00361.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00361.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00361 = new C00361(continuation);
            }
        } else {
            c00361 = new C00361(continuation);
        }
        C00361 c00362 = c00361;
        Object objProcessExpectContinue = c00362.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00362.label;
        try {
            try {
                if (i2 == 0) {
                    ResultKt.throwOnFailure(objProcessExpectContinue);
                    c00362.L$0 = httpRequestData;
                    c00362.L$1 = coroutineContext;
                    c00362.label = 1;
                    Object objConnect = connect(httpRequestData, c00362);
                    if (objConnect == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    httpRequestData4 = httpRequestData;
                    coroutineContext2 = coroutineContext;
                    objProcessExpectContinue = objConnect;
                } else {
                    if (i2 != 1) {
                        if (i2 == 2) {
                            ResultKt.throwOnFailure(objProcessExpectContinue);
                            return (HttpResponseData) objProcessExpectContinue;
                        }
                        if (i2 == 3) {
                            int i3 = c00362.I$0;
                            long j2 = c00362.J$0;
                            GMTDate gMTDate2 = (GMTDate) c00362.L$7;
                            ByteWriteChannel byteWriteChannel2 = (ByteWriteChannel) c00362.L$6;
                            ByteWriteChannel byteWriteChannel3 = (ByteWriteChannel) c00362.L$5;
                            byteReadChannel = (ByteReadChannel) c00362.L$4;
                            connection = (Connection) c00362.L$3;
                            socketAddress = (SocketAddress) c00362.L$2;
                            CoroutineContext coroutineContext4 = (CoroutineContext) c00362.L$1;
                            httpRequestData5 = (HttpRequestData) c00362.L$0;
                            ResultKt.throwOnFailure(objProcessExpectContinue);
                            byteWriteChannelHandleHalfClosed = byteWriteChannel2;
                            byteWriteChannel = byteWriteChannel3;
                            coroutineContext3 = coroutineContext4;
                            r8 = i3;
                            obj = coroutine_suspended;
                            gMTDate = gMTDate2;
                            j = j2;
                            c00362.L$0 = httpRequestData5;
                            c00362.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext3);
                            c00362.L$2 = SpillingKt.nullOutSpilledVariable(socketAddress);
                            c00362.L$3 = SpillingKt.nullOutSpilledVariable(connection);
                            c00362.L$4 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                            c00362.L$5 = SpillingKt.nullOutSpilledVariable(byteWriteChannel);
                            c00362.L$6 = SpillingKt.nullOutSpilledVariable(byteWriteChannelHandleHalfClosed);
                            c00362.L$7 = SpillingKt.nullOutSpilledVariable(gMTDate);
                            c00362.J$0 = j;
                            c00362.I$0 = r8;
                            c00362.label = 4;
                            objProcessExpectContinue = UtilsKt.readResponse(gMTDate, httpRequestData5, byteReadChannel, byteWriteChannel, coroutineContext3, c00362);
                            if (objProcessExpectContinue == obj) {
                                return obj;
                            }
                        } else {
                            if (i2 != 4) {
                                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                            }
                            ResultKt.throwOnFailure(objProcessExpectContinue);
                        }
                        return (HttpResponseData) objProcessExpectContinue;
                    }
                    CoroutineContext coroutineContext5 = (CoroutineContext) c00362.L$1;
                    HttpRequestData httpRequestData6 = (HttpRequestData) c00362.L$0;
                    try {
                        ResultKt.throwOnFailure(objProcessExpectContinue);
                        coroutineContext2 = coroutineContext5;
                        httpRequestData4 = httpRequestData6;
                    } catch (Throwable th) {
                        th = th;
                        httpRequestData2 = httpRequestData6;
                        throw ExceptionsKt.mapToKtor(th, httpRequestData2);
                    }
                }
                Pair pair = (Pair) objProcessExpectContinue;
                final SocketAddress socketAddress2 = (SocketAddress) pair.component1();
                final Connection connection2 = (Connection) pair.component2();
                final ByteReadChannel input = connection2.getInput();
                final ByteWriteChannel output = connection2.getOutput();
                byteWriteChannelHandleHalfClosed = UtilsKt.handleHalfClosed(output, coroutineContext2, this.config.getEndpoint().getAllowHalfClose());
                CoroutineContext.Element element = coroutineContext2.get(Job.Key);
                Intrinsics.checkNotNull(element);
                ((Job) element).invokeOnCompletion(new Function1() { // from class: io.ktor.client.engine.cio.Endpoint$$ExternalSyntheticLambda1
                    @Override // kotlin.jvm.functions.Function1
                    public final Object invoke(Object obj2) {
                        return Endpoint.makeDedicatedRequest$lambda$0(input, output, connection2, this, socketAddress2, (Throwable) obj2);
                    }
                });
                long requestTimeout = EndpointKt.getRequestTimeout(httpRequestData4, this.config);
                EndpointKt.setupTimeout(coroutineContext2, httpRequestData4, requestTimeout);
                GMTDate gMTDateGMTDate$default = DateJvmKt.GMTDate$default(null, 1, null);
                boolean z = this.proxy != null;
                if (UtilsKt.expectContinue(httpRequestData4.getHeaders().get(HttpHeaders.INSTANCE.getExpect()), httpRequestData4.getBody())) {
                    c00362.L$0 = httpRequestData4;
                    c00362.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext2);
                    c00362.L$2 = SpillingKt.nullOutSpilledVariable(socketAddress2);
                    c00362.L$3 = SpillingKt.nullOutSpilledVariable(connection2);
                    c00362.L$4 = SpillingKt.nullOutSpilledVariable(input);
                    c00362.L$5 = SpillingKt.nullOutSpilledVariable(output);
                    c00362.L$6 = SpillingKt.nullOutSpilledVariable(byteWriteChannelHandleHalfClosed);
                    c00362.L$7 = SpillingKt.nullOutSpilledVariable(gMTDateGMTDate$default);
                    c00362.J$0 = requestTimeout;
                    c00362.I$0 = z ? 1 : 0;
                    c00362.label = 2;
                    objProcessExpectContinue = processExpectContinue(httpRequestData4, input, byteWriteChannelHandleHalfClosed, output, coroutineContext2, gMTDateGMTDate$default, z, c00362);
                    if (objProcessExpectContinue == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return (HttpResponseData) objProcessExpectContinue;
                }
                c00362.L$0 = httpRequestData4;
                c00362.L$1 = coroutineContext2;
                c00362.L$2 = SpillingKt.nullOutSpilledVariable(socketAddress2);
                c00362.L$3 = SpillingKt.nullOutSpilledVariable(connection2);
                c00362.L$4 = input;
                c00362.L$5 = output;
                c00362.L$6 = SpillingKt.nullOutSpilledVariable(byteWriteChannelHandleHalfClosed);
                c00362.L$7 = gMTDateGMTDate$default;
                c00362.J$0 = requestTimeout;
                c00362.I$0 = z ? 1 : 0;
                c00362.label = 3;
                CoroutineContext coroutineContext6 = coroutineContext2;
                httpRequestData2 = httpRequestData4;
                obj = coroutine_suspended;
                try {
                    if (UtilsKt.writeRequest$default(httpRequestData4, byteWriteChannelHandleHalfClosed, coroutineContext2, z ? 1 : 0, false, c00362, 16, null) == obj) {
                        return obj;
                    }
                    httpRequestData5 = httpRequestData2;
                    socketAddress = socketAddress2;
                    connection = connection2;
                    byteReadChannel = input;
                    j = requestTimeout;
                    gMTDate = gMTDateGMTDate$default;
                    coroutineContext3 = coroutineContext6;
                    byteWriteChannel = output;
                    r8 = z;
                    c00362.L$0 = httpRequestData5;
                    c00362.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext3);
                    c00362.L$2 = SpillingKt.nullOutSpilledVariable(socketAddress);
                    c00362.L$3 = SpillingKt.nullOutSpilledVariable(connection);
                    c00362.L$4 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                    c00362.L$5 = SpillingKt.nullOutSpilledVariable(byteWriteChannel);
                    c00362.L$6 = SpillingKt.nullOutSpilledVariable(byteWriteChannelHandleHalfClosed);
                    c00362.L$7 = SpillingKt.nullOutSpilledVariable(gMTDate);
                    c00362.J$0 = j;
                    c00362.I$0 = r8;
                    c00362.label = 4;
                    objProcessExpectContinue = UtilsKt.readResponse(gMTDate, httpRequestData5, byteReadChannel, byteWriteChannel, coroutineContext3, c00362);
                    if (objProcessExpectContinue == obj) {
                        return obj;
                    }
                    return (HttpResponseData) objProcessExpectContinue;
                } catch (Throwable th2) {
                    th = th2;
                    throw ExceptionsKt.mapToKtor(th, httpRequestData2);
                }
            } catch (Throwable th3) {
                th = th3;
                httpRequestData2 = httpRequestData3;
            }
        } catch (Throwable th4) {
            th = th4;
            httpRequestData2 = httpRequestData;
        }
    }

    public static final Unit makeDedicatedRequest$lambda$0(ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, Connection connection, Endpoint endpoint, SocketAddress socketAddress, Throwable th) {
        Throwable thUnwrapCancellationException = th != null ? ExceptionUtilsJvmKt.unwrapCancellationException(th) : null;
        try {
            byteReadChannel.cancel(thUnwrapCancellationException);
            ByteWriteChannelOperationsKt.close(byteWriteChannel, thUnwrapCancellationException);
            connection.getSocket().close();
        } catch (Throwable th2) {
            try {
                EndpointKt.LOGGER.debug("An error occurred while closing connection", th2);
            } finally {
                endpoint.releaseConnection(socketAddress);
            }
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.Endpoint$processExpectContinue$2, reason: invalid class name */
    /* JADX INFO: compiled from: Endpoint.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.Endpoint$processExpectContinue$2", f = "Endpoint.kt", l = {150, 152, 157, 164, 168, 172, 177, 180}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super HttpResponseData>, Object> {
        public final /* synthetic */ CoroutineContext $callContext;
        public final /* synthetic */ ByteReadChannel $input;
        public final /* synthetic */ ByteWriteChannel $originOutput;
        public final /* synthetic */ ByteWriteChannel $output;
        public final /* synthetic */ boolean $overProxy;
        public final /* synthetic */ HttpRequestData $request;
        public final /* synthetic */ GMTDate $requestTime;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass2(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, boolean z, GMTDate gMTDate, ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel2, CoroutineContext coroutineContext, Continuation<? super AnonymousClass2> continuation) {
            super(2, continuation);
            this.$request = httpRequestData;
            this.$output = byteWriteChannel;
            this.$overProxy = z;
            this.$requestTime = gMTDate;
            this.$input = byteReadChannel;
            this.$originOutput = byteWriteChannel2;
            this.$callContext = coroutineContext;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return new AnonymousClass2(this.$request, this.$output, this.$overProxy, this.$requestTime, this.$input, this.$originOutput, this.$callContext, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super HttpResponseData> continuation) {
            return ((AnonymousClass2) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code duplicated, block: B:19:0x0073 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:22:0x0079  */
        /* JADX WARN: Code duplicated, block: B:24:0x0093 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:27:0x00a6  */
        /* JADX WARN: Code duplicated, block: B:29:0x00e7 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:30:0x00e8  */
        /* JADX WARN: Code duplicated, block: B:32:0x00f2  */
        /* JADX WARN: Code duplicated, block: B:34:0x0112 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:35:0x0113  */
        /* JADX WARN: Code duplicated, block: B:37:0x0126 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:38:0x0127  */
        /* JADX WARN: Code duplicated, block: B:40:0x0129  */
        /* JADX WARN: Code duplicated, block: B:42:0x0143 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:45:0x0163 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:46:0x0164 A[PHI: r15
          0x0164: PHI (r15v24 java.lang.Object) = (r15v23 java.lang.Object), (r15v0 java.lang.Object) binds: [B:44:0x0161, B:6:0x0012] A[DONT_GENERATE, DONT_INLINE], RETURN] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Boolean bool;
            HttpRequestData httpRequestData;
            ByteWriteChannel byteWriteChannel;
            CoroutineContext coroutineContext;
            HttpResponseData httpResponseData;
            HttpStatusCode statusCode;
            HttpStatusCode.Companion companion;
            ByteWriteChannel byteWriteChannel2;
            HttpRequestData httpRequestData2;
            ByteWriteChannel byteWriteChannel3;
            CoroutineContext coroutineContext2;
            HttpRequestData httpRequestDataBuild;
            ByteWriteChannel byteWriteChannel4;
            CoroutineContext coroutineContext3;
            boolean z;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    HttpRequestData httpRequestData3 = this.$request;
                    ByteWriteChannel byteWriteChannel5 = this.$output;
                    boolean z2 = this.$overProxy;
                    this.label = 1;
                    if (UtilsKt.writeHeaders$default(httpRequestData3, byteWriteChannel5, z2, false, this, 8, null) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    Endpoint$processExpectContinue$2$responseReady$1 endpoint$processExpectContinue$2$responseReady$1 = new Endpoint$processExpectContinue$2$responseReady$1(this.$input, null);
                    this.label = 2;
                    obj = TimeoutKt.withTimeoutOrNull(1000L, endpoint$processExpectContinue$2$responseReady$1, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    bool = (Boolean) obj;
                    if (bool != null) {
                        GMTDate gMTDate = this.$requestTime;
                        HttpRequestData httpRequestData4 = this.$request;
                        ByteReadChannel byteReadChannel = this.$input;
                        ByteWriteChannel byteWriteChannel6 = this.$originOutput;
                        CoroutineContext coroutineContext4 = this.$callContext;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.label = 3;
                        obj = UtilsKt.readResponse(gMTDate, httpRequestData4, byteReadChannel, byteWriteChannel6, coroutineContext4, this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        httpResponseData = (HttpResponseData) obj;
                        statusCode = httpResponseData.getStatusCode();
                        companion = HttpStatusCode.Companion;
                        if (Intrinsics.areEqual(statusCode, companion.getExpectationFailed())) {
                            HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                            HttpRequestKt.takeFrom(httpRequestBuilder, this.$request);
                            httpRequestBuilder.getHeaders().remove(HttpHeaders.INSTANCE.getExpect());
                            httpRequestDataBuild = httpRequestBuilder.build();
                            byteWriteChannel4 = this.$output;
                            coroutineContext3 = this.$callContext;
                            z = this.$overProxy;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseData);
                            this.L$2 = SpillingKt.nullOutSpilledVariable(httpRequestDataBuild);
                            this.label = 4;
                            if (UtilsKt.writeRequest$default(httpRequestDataBuild, byteWriteChannel4, coroutineContext3, z, false, this, 16, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        } else if (Intrinsics.areEqual(statusCode, companion.getContinue())) {
                            httpRequestData2 = this.$request;
                            byteWriteChannel3 = this.$output;
                            coroutineContext2 = this.$callContext;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseData);
                            this.label = 5;
                            if (UtilsKt.writeBody$default(httpRequestData2, byteWriteChannel3, coroutineContext2, false, this, 8, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        } else {
                            byteWriteChannel2 = this.$output;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = httpResponseData;
                            this.label = 6;
                            if (byteWriteChannel2.flushAndClose(this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            return httpResponseData;
                        }
                    } else {
                        httpRequestData = this.$request;
                        byteWriteChannel = this.$output;
                        coroutineContext = this.$callContext;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.label = 7;
                        if (UtilsKt.writeBody$default(httpRequestData, byteWriteChannel, coroutineContext, false, this, 8, null) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    }
                    GMTDate gMTDate2 = this.$requestTime;
                    HttpRequestData httpRequestData5 = this.$request;
                    ByteReadChannel byteReadChannel2 = this.$input;
                    ByteWriteChannel byteWriteChannel7 = this.$originOutput;
                    CoroutineContext coroutineContext5 = this.$callContext;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                    this.L$1 = null;
                    this.L$2 = null;
                    this.label = 8;
                    obj = UtilsKt.readResponse(gMTDate2, httpRequestData5, byteReadChannel2, byteWriteChannel7, coroutineContext5, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return obj;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    Endpoint$processExpectContinue$2$responseReady$1 endpoint$processExpectContinue$2$responseReady$2 = new Endpoint$processExpectContinue$2$responseReady$1(this.$input, null);
                    this.label = 2;
                    obj = TimeoutKt.withTimeoutOrNull(1000L, endpoint$processExpectContinue$2$responseReady$2, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    bool = (Boolean) obj;
                    if (bool != null) {
                        GMTDate gMTDate3 = this.$requestTime;
                        HttpRequestData httpRequestData6 = this.$request;
                        ByteReadChannel byteReadChannel3 = this.$input;
                        ByteWriteChannel byteWriteChannel8 = this.$originOutput;
                        CoroutineContext coroutineContext6 = this.$callContext;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.label = 3;
                        obj = UtilsKt.readResponse(gMTDate3, httpRequestData6, byteReadChannel3, byteWriteChannel8, coroutineContext6, this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        httpResponseData = (HttpResponseData) obj;
                        statusCode = httpResponseData.getStatusCode();
                        companion = HttpStatusCode.Companion;
                        if (Intrinsics.areEqual(statusCode, companion.getExpectationFailed())) {
                            HttpRequestBuilder httpRequestBuilder2 = new HttpRequestBuilder();
                            HttpRequestKt.takeFrom(httpRequestBuilder2, this.$request);
                            httpRequestBuilder2.getHeaders().remove(HttpHeaders.INSTANCE.getExpect());
                            httpRequestDataBuild = httpRequestBuilder2.build();
                            byteWriteChannel4 = this.$output;
                            coroutineContext3 = this.$callContext;
                            z = this.$overProxy;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseData);
                            this.L$2 = SpillingKt.nullOutSpilledVariable(httpRequestDataBuild);
                            this.label = 4;
                            if (UtilsKt.writeRequest$default(httpRequestDataBuild, byteWriteChannel4, coroutineContext3, z, false, this, 16, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        } else if (Intrinsics.areEqual(statusCode, companion.getContinue())) {
                            httpRequestData2 = this.$request;
                            byteWriteChannel3 = this.$output;
                            coroutineContext2 = this.$callContext;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseData);
                            this.label = 5;
                            if (UtilsKt.writeBody$default(httpRequestData2, byteWriteChannel3, coroutineContext2, false, this, 8, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        } else {
                            byteWriteChannel2 = this.$output;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = httpResponseData;
                            this.label = 6;
                            if (byteWriteChannel2.flushAndClose(this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            return httpResponseData;
                        }
                    } else {
                        httpRequestData = this.$request;
                        byteWriteChannel = this.$output;
                        coroutineContext = this.$callContext;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.label = 7;
                        if (UtilsKt.writeBody$default(httpRequestData, byteWriteChannel, coroutineContext, false, this, 8, null) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    }
                    GMTDate gMTDate4 = this.$requestTime;
                    HttpRequestData httpRequestData7 = this.$request;
                    ByteReadChannel byteReadChannel4 = this.$input;
                    ByteWriteChannel byteWriteChannel9 = this.$originOutput;
                    CoroutineContext coroutineContext7 = this.$callContext;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                    this.L$1 = null;
                    this.L$2 = null;
                    this.label = 8;
                    obj = UtilsKt.readResponse(gMTDate4, httpRequestData7, byteReadChannel4, byteWriteChannel9, coroutineContext7, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return obj;
                case 2:
                    ResultKt.throwOnFailure(obj);
                    bool = (Boolean) obj;
                    if (bool != null) {
                        GMTDate gMTDate5 = this.$requestTime;
                        HttpRequestData httpRequestData8 = this.$request;
                        ByteReadChannel byteReadChannel5 = this.$input;
                        ByteWriteChannel byteWriteChannel10 = this.$originOutput;
                        CoroutineContext coroutineContext8 = this.$callContext;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.label = 3;
                        obj = UtilsKt.readResponse(gMTDate5, httpRequestData8, byteReadChannel5, byteWriteChannel10, coroutineContext8, this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        httpResponseData = (HttpResponseData) obj;
                        statusCode = httpResponseData.getStatusCode();
                        companion = HttpStatusCode.Companion;
                        if (Intrinsics.areEqual(statusCode, companion.getExpectationFailed())) {
                            HttpRequestBuilder httpRequestBuilder3 = new HttpRequestBuilder();
                            HttpRequestKt.takeFrom(httpRequestBuilder3, this.$request);
                            httpRequestBuilder3.getHeaders().remove(HttpHeaders.INSTANCE.getExpect());
                            httpRequestDataBuild = httpRequestBuilder3.build();
                            byteWriteChannel4 = this.$output;
                            coroutineContext3 = this.$callContext;
                            z = this.$overProxy;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseData);
                            this.L$2 = SpillingKt.nullOutSpilledVariable(httpRequestDataBuild);
                            this.label = 4;
                            if (UtilsKt.writeRequest$default(httpRequestDataBuild, byteWriteChannel4, coroutineContext3, z, false, this, 16, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        } else if (Intrinsics.areEqual(statusCode, companion.getContinue())) {
                            httpRequestData2 = this.$request;
                            byteWriteChannel3 = this.$output;
                            coroutineContext2 = this.$callContext;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseData);
                            this.label = 5;
                            if (UtilsKt.writeBody$default(httpRequestData2, byteWriteChannel3, coroutineContext2, false, this, 8, null) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        } else {
                            byteWriteChannel2 = this.$output;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                            this.L$1 = httpResponseData;
                            this.label = 6;
                            if (byteWriteChannel2.flushAndClose(this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            return httpResponseData;
                        }
                    } else {
                        httpRequestData = this.$request;
                        byteWriteChannel = this.$output;
                        coroutineContext = this.$callContext;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.label = 7;
                        if (UtilsKt.writeBody$default(httpRequestData, byteWriteChannel, coroutineContext, false, this, 8, null) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    }
                    GMTDate gMTDate6 = this.$requestTime;
                    HttpRequestData httpRequestData9 = this.$request;
                    ByteReadChannel byteReadChannel6 = this.$input;
                    ByteWriteChannel byteWriteChannel11 = this.$originOutput;
                    CoroutineContext coroutineContext9 = this.$callContext;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                    this.L$1 = null;
                    this.L$2 = null;
                    this.label = 8;
                    obj = UtilsKt.readResponse(gMTDate6, httpRequestData9, byteReadChannel6, byteWriteChannel11, coroutineContext9, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return obj;
                case 3:
                    bool = (Boolean) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    httpResponseData = (HttpResponseData) obj;
                    statusCode = httpResponseData.getStatusCode();
                    companion = HttpStatusCode.Companion;
                    if (Intrinsics.areEqual(statusCode, companion.getExpectationFailed())) {
                        HttpRequestBuilder httpRequestBuilder4 = new HttpRequestBuilder();
                        HttpRequestKt.takeFrom(httpRequestBuilder4, this.$request);
                        httpRequestBuilder4.getHeaders().remove(HttpHeaders.INSTANCE.getExpect());
                        httpRequestDataBuild = httpRequestBuilder4.build();
                        byteWriteChannel4 = this.$output;
                        coroutineContext3 = this.$callContext;
                        z = this.$overProxy;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseData);
                        this.L$2 = SpillingKt.nullOutSpilledVariable(httpRequestDataBuild);
                        this.label = 4;
                        if (UtilsKt.writeRequest$default(httpRequestDataBuild, byteWriteChannel4, coroutineContext3, z, false, this, 16, null) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    } else if (Intrinsics.areEqual(statusCode, companion.getContinue())) {
                        httpRequestData2 = this.$request;
                        byteWriteChannel3 = this.$output;
                        coroutineContext2 = this.$callContext;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseData);
                        this.label = 5;
                        if (UtilsKt.writeBody$default(httpRequestData2, byteWriteChannel3, coroutineContext2, false, this, 8, null) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    } else {
                        byteWriteChannel2 = this.$output;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                        this.L$1 = httpResponseData;
                        this.label = 6;
                        if (byteWriteChannel2.flushAndClose(this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        return httpResponseData;
                    }
                    GMTDate gMTDate7 = this.$requestTime;
                    HttpRequestData httpRequestData10 = this.$request;
                    ByteReadChannel byteReadChannel7 = this.$input;
                    ByteWriteChannel byteWriteChannel12 = this.$originOutput;
                    CoroutineContext coroutineContext10 = this.$callContext;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                    this.L$1 = null;
                    this.L$2 = null;
                    this.label = 8;
                    obj = UtilsKt.readResponse(gMTDate7, httpRequestData10, byteReadChannel7, byteWriteChannel12, coroutineContext10, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return obj;
                case 4:
                    bool = (Boolean) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    GMTDate gMTDate8 = this.$requestTime;
                    HttpRequestData httpRequestData11 = this.$request;
                    ByteReadChannel byteReadChannel8 = this.$input;
                    ByteWriteChannel byteWriteChannel13 = this.$originOutput;
                    CoroutineContext coroutineContext11 = this.$callContext;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                    this.L$1 = null;
                    this.L$2 = null;
                    this.label = 8;
                    obj = UtilsKt.readResponse(gMTDate8, httpRequestData11, byteReadChannel8, byteWriteChannel13, coroutineContext11, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return obj;
                case 5:
                    bool = (Boolean) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    GMTDate gMTDate9 = this.$requestTime;
                    HttpRequestData httpRequestData12 = this.$request;
                    ByteReadChannel byteReadChannel9 = this.$input;
                    ByteWriteChannel byteWriteChannel14 = this.$originOutput;
                    CoroutineContext coroutineContext12 = this.$callContext;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                    this.L$1 = null;
                    this.L$2 = null;
                    this.label = 8;
                    obj = UtilsKt.readResponse(gMTDate9, httpRequestData12, byteReadChannel9, byteWriteChannel14, coroutineContext12, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return obj;
                case 6:
                    HttpResponseData httpResponseData2 = (HttpResponseData) this.L$1;
                    ResultKt.throwOnFailure(obj);
                    return httpResponseData2;
                case 7:
                    bool = (Boolean) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    GMTDate gMTDate10 = this.$requestTime;
                    HttpRequestData httpRequestData13 = this.$request;
                    ByteReadChannel byteReadChannel10 = this.$input;
                    ByteWriteChannel byteWriteChannel15 = this.$originOutput;
                    CoroutineContext coroutineContext13 = this.$callContext;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(bool);
                    this.L$1 = null;
                    this.L$2 = null;
                    this.label = 8;
                    obj = UtilsKt.readResponse(gMTDate10, httpRequestData13, byteReadChannel10, byteWriteChannel15, coroutineContext13, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return obj;
                case 8:
                    ResultKt.throwOnFailure(obj);
                    return obj;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }
    }

    public final Object processExpectContinue(HttpRequestData httpRequestData, ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, ByteWriteChannel byteWriteChannel2, CoroutineContext coroutineContext, GMTDate gMTDate, boolean z, Continuation<? super HttpResponseData> continuation) {
        return BuildersKt.withContext(coroutineContext, new AnonymousClass2(httpRequestData, byteWriteChannel, z, gMTDate, byteReadChannel, byteWriteChannel2, coroutineContext, null), continuation);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object createPipeline(HttpRequestData httpRequestData, Continuation<? super Unit> continuation) throws Exception {
        C00341 c00341;
        if (continuation instanceof C00341) {
            c00341 = (C00341) continuation;
            int i = c00341.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00341.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00341 = new C00341(continuation);
            }
        } else {
            c00341 = new C00341(continuation);
        }
        Object objConnect = c00341.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00341.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objConnect);
            c00341.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
            c00341.label = 1;
            objConnect = connect(httpRequestData, c00341);
            if (objConnect == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(objConnect);
        }
        Pair pair = (Pair) objConnect;
        final SocketAddress socketAddress = (SocketAddress) pair.component1();
        new ConnectionPipeline(this.config.getEndpoint().getKeepAliveTime(), this.config.getEndpoint().getPipelineMaxSize(), (Connection) pair.component2(), this.proxy != null, this.deliveryPoint, getCoroutineContext()).getPipelineContext().invokeOnCompletion(new Function1() { // from class: io.ktor.client.engine.cio.Endpoint$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return Endpoint.createPipeline$lambda$0(this.f$0, socketAddress, (Throwable) obj);
            }
        });
        return Unit.INSTANCE;
    }

    public static final Unit createPipeline$lambda$0(Endpoint endpoint, SocketAddress socketAddress, Throwable th) {
        endpoint.releaseConnection(socketAddress);
        return Unit.INSTANCE;
    }

    /* JADX WARN: Code duplicated, block: B:112:0x0319  */
    /* JADX WARN: Code duplicated, block: B:36:0x012e A[Catch: all -> 0x00c8, TRY_ENTER, TryCatch #4 {all -> 0x00c8, blocks: (B:27:0x00b9, B:36:0x012e, B:38:0x0132, B:41:0x0149, B:40:0x013f, B:32:0x00e6), top: B:123:0x0028 }] */
    /* JADX WARN: Code duplicated, block: B:38:0x0132 A[Catch: all -> 0x00c8, TryCatch #4 {all -> 0x00c8, blocks: (B:27:0x00b9, B:36:0x012e, B:38:0x0132, B:41:0x0149, B:40:0x013f, B:32:0x00e6), top: B:123:0x0028 }] */
    /* JADX WARN: Code duplicated, block: B:40:0x013f A[Catch: all -> 0x00c8, TryCatch #4 {all -> 0x00c8, blocks: (B:27:0x00b9, B:36:0x012e, B:38:0x0132, B:41:0x0149, B:40:0x013f, B:32:0x00e6), top: B:123:0x0028 }] */
    /* JADX WARN: Code duplicated, block: B:45:0x0166 A[Catch: all -> 0x01b1, TRY_LEAVE, TryCatch #0 {all -> 0x01b1, blocks: (B:43:0x015a, B:45:0x0166), top: B:115:0x015a }] */
    /* JADX WARN: Code duplicated, block: B:49:0x0191 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:50:0x0192  */
    /* JADX WARN: Code duplicated, block: B:56:0x01b6 A[Catch: all -> 0x01ae, TryCatch #6 {all -> 0x01ae, blocks: (B:108:0x030d, B:109:0x0312, B:60:0x01ec, B:62:0x01f0, B:47:0x0189, B:51:0x019d, B:56:0x01b6), top: B:126:0x01ec }] */
    /* JADX WARN: Code duplicated, block: B:58:0x01df A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:59:0x01e0  */
    /* JADX WARN: Code duplicated, block: B:62:0x01f0 A[Catch: all -> 0x01ae, TRY_LEAVE, TryCatch #6 {all -> 0x01ae, blocks: (B:108:0x030d, B:109:0x0312, B:60:0x01ec, B:62:0x01f0, B:47:0x0189, B:51:0x019d, B:56:0x01b6), top: B:126:0x01ec }] */
    /* JADX WARN: Code duplicated, block: B:7:0x0017  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:59:0x01e0 -> B:126:0x01ec). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    public final java.lang.Object connect(io.ktor.client.request.HttpRequestData r26, kotlin.coroutines.Continuation<? super kotlin.Pair<? extends io.ktor.network.sockets.SocketAddress, io.ktor.network.sockets.Connection>> r27) throws java.lang.Exception {
        /*
            Method dump skipped, instruction units count: 807
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.client.engine.cio.Endpoint.connect(io.ktor.client.request.HttpRequestData, kotlin.coroutines.Continuation):java.lang.Object");
    }

    public static final Unit connect$lambda$0$0(Endpoint endpoint, InetSocketAddress inetSocketAddress, TLSConfigBuilder tls) {
        Intrinsics.checkNotNullParameter(tls, "$this$tls");
        TLSConfigBuilderKt.takeFrom(tls, endpoint.config.getHttps());
        String serverName = tls.getServerName();
        if (serverName == null) {
            serverName = inetSocketAddress.getHostname();
        }
        tls.setServerName(serverName);
        return Unit.INSTANCE;
    }

    public final Exception getTimeoutException(int i, int i2, HttpRequestData httpRequestData) {
        if (i2 == i) {
            return HttpTimeoutKt.ConnectTimeoutException$default(httpRequestData, null, 2, null);
        }
        return new FailToConnectException();
    }

    public final Pair<Long, Long> retrieveTimeouts(HttpRequestData httpRequestData) {
        Pair<Long, Long> pair = TuplesKt.to(Long.valueOf(this.config.getEndpoint().getConnectTimeout()), Long.valueOf(this.config.getEndpoint().getSocketTimeout()));
        HttpTimeoutConfig httpTimeoutConfig = (HttpTimeoutConfig) httpRequestData.getCapabilityOrNull(HttpTimeoutCapability.INSTANCE);
        if (httpTimeoutConfig == null) {
            return pair;
        }
        Long socketTimeoutMillis = httpTimeoutConfig.getSocketTimeoutMillis();
        long jLongValue = socketTimeoutMillis != null ? socketTimeoutMillis.longValue() : this.config.getEndpoint().getSocketTimeout();
        Long connectTimeoutMillis = httpTimeoutConfig.getConnectTimeoutMillis();
        return TuplesKt.to(Long.valueOf(connectTimeoutMillis != null ? connectTimeoutMillis.longValue() : this.config.getEndpoint().getConnectTimeout()), Long.valueOf(jLongValue));
    }

    public final void releaseConnection(SocketAddress socketAddress) {
        this.connectionFactory.release(socketAddress);
        connections$FU.decrementAndGet(this);
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        Job.DefaultImpls.cancel$default(this.timeout, null, 1, null);
    }

    /* JADX INFO: compiled from: Endpoint.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }
    }
}
