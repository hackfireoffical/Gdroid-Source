package io.ktor.client.engine;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestData;
import io.ktor.client.request.HttpResponseData;
import io.ktor.client.request.HttpSendPipeline;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.utils.ClientEventsKt;
import io.ktor.http.content.NullBody;
import io.ktor.http.content.OutgoingContent;
import io.ktor.util.pipeline.PipelineContext;
import io.ktor.util.reflect.TypeInfo;
import java.io.Closeable;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.SetsKt__SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;

/* JADX INFO: compiled from: HttpClientEngine.kt */
/* JADX INFO: loaded from: classes2.dex */
public interface HttpClientEngine extends CoroutineScope, Closeable {

    /* JADX INFO: renamed from: io.ktor.client.engine.HttpClientEngine$executeWithinCallContext$1, reason: invalid class name */
    /* JADX INFO: compiled from: HttpClientEngine.kt */
    @DebugMetadata(c = "io.ktor.client.engine.HttpClientEngine", f = "HttpClientEngine.kt", l = {175, 184}, m = "executeWithinCallContext", v = 1)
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
            return HttpClientEngine.this.executeWithinCallContext(null, this);
        }
    }

    Object execute(HttpRequestData httpRequestData, Continuation<? super HttpResponseData> continuation);

    HttpClientEngineConfig getConfig();

    default Set<HttpClientEngineCapability<?>> getSupportedCapabilities() {
        return SetsKt__SetsKt.emptySet();
    }

    default boolean getClosed() {
        Job job = (Job) getCoroutineContext().get(Job.Key);
        return !(job != null ? job.isActive() : false);
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.HttpClientEngine$install$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: HttpClientEngine.kt */
    @DebugMetadata(c = "io.ktor.client.engine.HttpClientEngine$install$1", f = "HttpClientEngine.kt", l = {154, 166}, m = "invokeSuspend", v = 1)
    public static final class C00321 extends SuspendLambda implements Function3<PipelineContext<Object, HttpRequestBuilder>, Object, Continuation<? super Unit>, Object> {
        public final /* synthetic */ HttpClient $client;
        public /* synthetic */ Object L$0;
        public /* synthetic */ Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public Object L$6;
        public int label;
        public final /* synthetic */ HttpClientEngine this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public C00321(HttpClient httpClient, HttpClientEngine httpClientEngine, Continuation<? super C00321> continuation) {
            super(3, continuation);
            this.$client = httpClient;
            this.this$0 = httpClientEngine;
        }

        @Override // kotlin.jvm.functions.Function3
        public final Object invoke(PipelineContext<Object, HttpRequestBuilder> pipelineContext, Object obj, Continuation<? super Unit> continuation) {
            C00321 c00321 = new C00321(this.$client, this.this$0, continuation);
            c00321.L$0 = pipelineContext;
            c00321.L$1 = obj;
            return c00321.invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            HttpRequestData httpRequestDataBuild;
            HttpRequestBuilder httpRequestBuilder;
            PipelineContext pipelineContext = (PipelineContext) this.L$0;
            Object obj2 = this.L$1;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i != 0) {
                if (i == 1) {
                    httpRequestDataBuild = (HttpRequestData) this.L$3;
                    httpRequestBuilder = (HttpRequestBuilder) this.L$2;
                    ResultKt.throwOnFailure(obj);
                } else {
                    if (i != 2) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                return Unit.INSTANCE;
            }
            ResultKt.throwOnFailure(obj);
            HttpRequestBuilder httpRequestBuilder2 = new HttpRequestBuilder();
            httpRequestBuilder2.takeFromWithExecutionContext((HttpRequestBuilder) pipelineContext.getContext());
            KType kTypeTypeOf = null;
            if (obj2 == null) {
                httpRequestBuilder2.setBody(NullBody.INSTANCE);
                KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(Object.class);
                try {
                    kTypeTypeOf = Reflection.typeOf(Object.class);
                } catch (Throwable unused) {
                }
                httpRequestBuilder2.setBodyType(new TypeInfo(orCreateKotlinClass, kTypeTypeOf));
            } else if (obj2 instanceof OutgoingContent) {
                httpRequestBuilder2.setBody(obj2);
                httpRequestBuilder2.setBodyType(null);
            } else {
                httpRequestBuilder2.setBody(obj2);
                KClass orCreateKotlinClass2 = Reflection.getOrCreateKotlinClass(Object.class);
                try {
                    kTypeTypeOf = Reflection.typeOf(Object.class);
                } catch (Throwable unused2) {
                }
                httpRequestBuilder2.setBodyType(new TypeInfo(orCreateKotlinClass2, kTypeTypeOf));
            }
            this.$client.getMonitor().raise(ClientEventsKt.getHttpRequestIsReadyForSending(), httpRequestBuilder2);
            httpRequestDataBuild = httpRequestBuilder2.build();
            httpRequestDataBuild.getAttributes().put(HttpClientEngineKt.getCLIENT_CONFIG(), this.$client.getConfig$ktor_client_core());
            HttpClientEngineKt.validateHeaders(httpRequestDataBuild);
            this.this$0.checkExtensions(httpRequestDataBuild);
            HttpClientEngine httpClientEngine = this.this$0;
            this.L$0 = pipelineContext;
            this.L$1 = SpillingKt.nullOutSpilledVariable(obj2);
            this.L$2 = SpillingKt.nullOutSpilledVariable(httpRequestBuilder2);
            this.L$3 = httpRequestDataBuild;
            this.label = 1;
            Object objExecuteWithinCallContext = httpClientEngine.executeWithinCallContext(httpRequestDataBuild, this);
            if (objExecuteWithinCallContext == coroutine_suspended) {
                return coroutine_suspended;
            }
            httpRequestBuilder = httpRequestBuilder2;
            obj = objExecuteWithinCallContext;
            HttpResponseData httpResponseData = (HttpResponseData) obj;
            HttpClientCall httpClientCall = new HttpClientCall(this.$client, httpRequestDataBuild, httpResponseData);
            final HttpResponse response = httpClientCall.getResponse();
            this.$client.getMonitor().raise(ClientEventsKt.getHttpResponseReceived(), response);
            Job job = JobKt.getJob(response.getCoroutineContext());
            final HttpClient httpClient = this.$client;
            job.invokeOnCompletion(new Function1() { // from class: io.ktor.client.engine.HttpClientEngine$install$1$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj3) {
                    return HttpClientEngine.C00321.invokeSuspend$lambda$2(httpClient, response, (Throwable) obj3);
                }
            });
            this.L$0 = SpillingKt.nullOutSpilledVariable(pipelineContext);
            this.L$1 = SpillingKt.nullOutSpilledVariable(obj2);
            this.L$2 = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
            this.L$3 = SpillingKt.nullOutSpilledVariable(httpRequestDataBuild);
            this.L$4 = SpillingKt.nullOutSpilledVariable(httpResponseData);
            this.L$5 = SpillingKt.nullOutSpilledVariable(httpClientCall);
            this.L$6 = SpillingKt.nullOutSpilledVariable(response);
            this.label = 2;
            if (pipelineContext.proceedWith(httpClientCall, this) == coroutine_suspended) {
                return coroutine_suspended;
            }
            return Unit.INSTANCE;
        }

        public static final Unit invokeSuspend$lambda$2(HttpClient httpClient, HttpResponse httpResponse, Throwable th) {
            if (th != null) {
                httpClient.getMonitor().raise(ClientEventsKt.getHttpResponseCancelled(), httpResponse);
            }
            return Unit.INSTANCE;
        }
    }

    default void install(HttpClient client) {
        Intrinsics.checkNotNullParameter(client, "client");
        client.getSendPipeline().intercept(HttpSendPipeline.Phases.getEngine(), new C00321(client, this, null));
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    default Object executeWithinCallContext(HttpRequestData httpRequestData, Continuation<? super HttpResponseData> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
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
        Object objCreateCallContext = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = anonymousClass1.label;
        if (i2 != 0) {
            if (i2 == 1) {
                httpRequestData = (HttpRequestData) anonymousClass1.L$0;
                ResultKt.throwOnFailure(objCreateCallContext);
            } else {
                if (i2 != 2) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(objCreateCallContext);
            }
        }
        ResultKt.throwOnFailure(objCreateCallContext);
        Job executionContext = httpRequestData.getExecutionContext();
        anonymousClass1.L$0 = httpRequestData;
        anonymousClass1.label = 1;
        objCreateCallContext = HttpClientEngineKt.createCallContext(this, executionContext, anonymousClass1);
        if (objCreateCallContext == coroutine_suspended) {
            return coroutine_suspended;
        }
        CoroutineContext coroutineContext = (CoroutineContext) objCreateCallContext;
        CoroutineContext coroutineContextPlus = coroutineContext.plus(new KtorCallContextElement(coroutineContext));
        Deferred deferredAsync$default = BuildersKt__Builders_commonKt.async$default(this, coroutineContextPlus, null, new AnonymousClass2(httpRequestData, null), 2, null);
        anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
        anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(coroutineContext);
        anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(coroutineContextPlus);
        anonymousClass1.label = 2;
        objCreateCallContext = deferredAsync$default.await(anonymousClass1);
        return objCreateCallContext == coroutine_suspended ? coroutine_suspended : objCreateCallContext;
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.HttpClientEngine$executeWithinCallContext$2, reason: invalid class name */
    /* JADX INFO: compiled from: HttpClientEngine.kt */
    @DebugMetadata(c = "io.ktor.client.engine.HttpClientEngine$executeWithinCallContext$2", f = "HttpClientEngine.kt", l = {183}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super HttpResponseData>, Object> {
        public final /* synthetic */ HttpRequestData $requestData;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass2(HttpRequestData httpRequestData, Continuation<? super AnonymousClass2> continuation) {
            super(2, continuation);
            this.$requestData = httpRequestData;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return HttpClientEngine.this.new AnonymousClass2(this.$requestData, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super HttpResponseData> continuation) {
            return ((AnonymousClass2) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                if (HttpClientEngine.this.getClosed()) {
                    throw new ClientEngineClosedException(null, 1, null);
                }
                HttpClientEngine httpClientEngine = HttpClientEngine.this;
                HttpRequestData httpRequestData = this.$requestData;
                this.label = 1;
                obj = httpClientEngine.execute(httpRequestData, this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            return obj;
        }
    }

    default void checkExtensions(HttpRequestData httpRequestData) {
        for (HttpClientEngineCapability<?> httpClientEngineCapability : httpRequestData.getRequiredCapabilities$ktor_client_core()) {
            if (!getSupportedCapabilities().contains(httpClientEngineCapability)) {
                throw new IllegalArgumentException(("Engine doesn't support " + httpClientEngineCapability).toString());
            }
        }
    }
}
