package io.ktor.client.call;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.client.HttpClient;
import io.ktor.client.plugins.DoubleReceivePluginKt;
import io.ktor.client.request.DefaultHttpRequest;
import io.ktor.client.request.HttpRequest;
import io.ktor.client.request.HttpRequestData;
import io.ktor.client.request.HttpResponseData;
import io.ktor.client.statement.DefaultHttpResponse;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpResponseContainer;
import io.ktor.client.statement.HttpResponsePipeline;
import io.ktor.http.content.NullBody;
import io.ktor.util.AttributeKey;
import io.ktor.util.Attributes;
import io.ktor.util.reflect.TypeInfo;
import io.ktor.util.reflect.TypeInfoJvmKt;
import io.ktor.utils.io.ByteReadChannel;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import kotlin.ResultKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;

/* JADX INFO: compiled from: HttpClientCall.kt */
/* JADX INFO: loaded from: classes2.dex */
public class HttpClientCall implements CoroutineScope {
    public static final Companion Companion = new Companion(0 == true ? 1 : 0);
    public static final AttributeKey<Object> CustomResponse;
    public static final /* synthetic */ AtomicIntegerFieldUpdater received$FU;
    public final boolean allowDoubleReceive;
    public final HttpClient client;
    private volatile /* synthetic */ int received;
    public HttpRequest request;
    public HttpResponse response;

    /* JADX INFO: renamed from: io.ktor.client.call.HttpClientCall$bodyNullable$1, reason: invalid class name */
    /* JADX INFO: compiled from: HttpClientCall.kt */
    @DebugMetadata(c = "io.ktor.client.call.HttpClientCall", f = "HttpClientCall.kt", l = {96, 99}, m = "bodyNullable", v = 1)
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
            return HttpClientCall.this.bodyNullable(null, this);
        }
    }

    public Object getResponseContent(Continuation<? super ByteReadChannel> continuation) {
        return getResponseContent$suspendImpl(this, continuation);
    }

    public HttpClientCall(HttpClient client) {
        Intrinsics.checkNotNullParameter(client, "client");
        this.client = client;
        this.received = 0;
    }

    public final HttpClient getClient() {
        return this.client;
    }

    @Override // kotlinx.coroutines.CoroutineScope
    public CoroutineContext getCoroutineContext() {
        return getResponse().getCoroutineContext();
    }

    public final Attributes getAttributes() {
        return getRequest().getAttributes();
    }

    public final HttpRequest getRequest() {
        HttpRequest httpRequest = this.request;
        if (httpRequest != null) {
            return httpRequest;
        }
        Intrinsics.throwUninitializedPropertyAccessException("request");
        return null;
    }

    public final void setRequest(HttpRequest httpRequest) {
        Intrinsics.checkNotNullParameter(httpRequest, "<set-?>");
        this.request = httpRequest;
    }

    public final HttpResponse getResponse() {
        HttpResponse httpResponse = this.response;
        if (httpResponse != null) {
            return httpResponse;
        }
        Intrinsics.throwUninitializedPropertyAccessException("response");
        return null;
    }

    public final void setResponse(HttpResponse httpResponse) {
        Intrinsics.checkNotNullParameter(httpResponse, "<set-?>");
        this.response = httpResponse;
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public HttpClientCall(HttpClient client, HttpRequestData requestData, HttpResponseData responseData) {
        this(client);
        Intrinsics.checkNotNullParameter(client, "client");
        Intrinsics.checkNotNullParameter(requestData, "requestData");
        Intrinsics.checkNotNullParameter(responseData, "responseData");
        setRequest(new DefaultHttpRequest(this, requestData));
        setResponse(new DefaultHttpResponse(this, responseData));
        Attributes attributes = getAttributes();
        AttributeKey<Object> attributeKey = CustomResponse;
        attributes.remove(attributeKey);
        if (responseData.getBody() instanceof ByteReadChannel) {
            return;
        }
        getAttributes().put(attributeKey, responseData.getBody());
    }

    /* JADX WARN: Multi-variable type inference failed */
    static {
        KType kTypeTypeOf = null;
        KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(Object.class);
        try {
            kTypeTypeOf = Reflection.typeOf(Object.class);
        } catch (Throwable unused) {
        }
        CustomResponse = new AttributeKey<>("CustomResponse", new TypeInfo(orCreateKotlinClass, kTypeTypeOf));
        received$FU = AtomicIntegerFieldUpdater.newUpdater(HttpClientCall.class, "received");
    }

    public boolean getAllowDoubleReceive() {
        return this.allowDoubleReceive;
    }

    public static /* synthetic */ Object getResponseContent$suspendImpl(HttpClientCall httpClientCall, Continuation<? super ByteReadChannel> continuation) {
        return httpClientCall.getResponse().getRawContent();
    }

    /* JADX WARN: Code duplicated, block: B:46:0x00c5  */
    /* JADX WARN: Code duplicated, block: B:47:0x00c6  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object bodyNullable(TypeInfo typeInfo, Continuation<Object> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        Object response;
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
        Object orNull = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = anonymousClass1.label;
        try {
            if (i2 == 0) {
                ResultKt.throwOnFailure(orNull);
                if (TypeInfoJvmKt.instanceOf(getResponse(), typeInfo.getType())) {
                    return getResponse();
                }
                if (!getAllowDoubleReceive() && !DoubleReceivePluginKt.isSaved(getResponse()) && !received$FU.compareAndSet(this, 0, 1)) {
                    throw new DoubleReceiveException(this);
                }
                orNull = getAttributes().getOrNull(CustomResponse);
                if (orNull == null) {
                    anonymousClass1.L$0 = typeInfo;
                    anonymousClass1.label = 1;
                    orNull = getResponseContent(anonymousClass1);
                    if (orNull == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
            } else {
                if (i2 == 1) {
                    typeInfo = (TypeInfo) anonymousClass1.L$0;
                    ResultKt.throwOnFailure(orNull);
                } else {
                    if (i2 != 2) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    typeInfo = (TypeInfo) anonymousClass1.L$0;
                    ResultKt.throwOnFailure(orNull);
                }
                response = ((HttpResponseContainer) orNull).getResponse();
                if (!Intrinsics.areEqual(response, NullBody.INSTANCE)) {
                    response = null;
                }
                if (response != null && !TypeInfoJvmKt.instanceOf(response, typeInfo.getType())) {
                    throw new NoTransformationFoundException(getResponse(), Reflection.getOrCreateKotlinClass(response.getClass()), typeInfo.getType());
                }
                return response;
            }
            HttpResponseContainer httpResponseContainer = new HttpResponseContainer(typeInfo, orNull);
            HttpResponsePipeline responsePipeline = this.client.getResponsePipeline();
            anonymousClass1.L$0 = typeInfo;
            anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(orNull);
            anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
            anonymousClass1.label = 2;
            orNull = responsePipeline.execute(this, httpResponseContainer, anonymousClass1);
            if (orNull == coroutine_suspended) {
                return coroutine_suspended;
            }
            response = ((HttpResponseContainer) orNull).getResponse();
            if (!Intrinsics.areEqual(response, NullBody.INSTANCE)) {
                response = null;
            }
            if (response != null) {
                throw new NoTransformationFoundException(getResponse(), Reflection.getOrCreateKotlinClass(response.getClass()), typeInfo.getType());
            }
            return response;
        } catch (Throwable th) {
            CoroutineScopeKt.cancel(getResponse(), "Receive failed", th);
            throw th;
        }
    }

    public String toString() {
        return "HttpClientCall[" + getRequest().getUrl() + ", " + getResponse().getStatus() + ']';
    }

    public final void setResponse$ktor_client_core(HttpResponse response) {
        Intrinsics.checkNotNullParameter(response, "response");
        setResponse(response);
    }

    /* JADX INFO: compiled from: HttpClientCall.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }
    }
}
