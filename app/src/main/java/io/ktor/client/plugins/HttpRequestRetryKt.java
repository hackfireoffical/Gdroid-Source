package io.ktor.client.plugins;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.network.sockets.ConnectTimeoutException;
import io.ktor.client.plugins.api.ClientPlugin;
import io.ktor.client.plugins.api.ClientPluginBuilder;
import io.ktor.client.plugins.api.CreatePluginUtilsKt;
import io.ktor.client.plugins.api.Send;
import io.ktor.client.request.HttpRequest;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.utils.ExceptionUtilsJvmKt;
import io.ktor.events.EventDefinition;
import io.ktor.util.AttributeKey;
import io.ktor.util.logging.KtorSimpleLoggerJvmKt;
import io.ktor.util.reflect.TypeInfo;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteReadChannelKt;
import java.net.SocketTimeoutException;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.reflect.KTypeProjection;
import kotlinx.coroutines.CompletableJob;
import kotlinx.coroutines.Job;
import org.slf4j.Logger;

/* JADX INFO: compiled from: HttpRequestRetry.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class HttpRequestRetryKt {
    public static final AttributeKey<Integer> MaxRetriesPerRequestAttributeKey;
    public static final AttributeKey<Function2<HttpRetryModifyRequestContext, HttpRequestBuilder, Unit>> ModifyRequestPerRequestAttributeKey;
    public static final AttributeKey<Function2<HttpRetryDelayContext, Integer, Long>> RetryDelayPerRequestAttributeKey;
    public static final AttributeKey<Function3<HttpRetryShouldRetryContext, HttpRequestBuilder, Throwable, Boolean>> ShouldRetryOnExceptionPerRequestAttributeKey;
    public static final AttributeKey<Function3<HttpRetryShouldRetryContext, HttpRequest, HttpResponse, Boolean>> ShouldRetryPerRequestAttributeKey;
    public static final Logger LOGGER = KtorSimpleLoggerJvmKt.KtorSimpleLogger("io.ktor.client.plugins.HttpRequestRetry");
    public static final EventDefinition<HttpRetryEventData> HttpRequestRetryEvent = new EventDefinition<>();
    public static final ClientPlugin<HttpRequestRetryConfig> HttpRequestRetry = CreatePluginUtilsKt.createClientPlugin("RetryFeature", HttpRequestRetryKt$HttpRequestRetry$1.INSTANCE, new Function1() { // from class: io.ktor.client.plugins.HttpRequestRetryKt$$ExternalSyntheticLambda0
        @Override // kotlin.jvm.functions.Function1
        public final Object invoke(Object obj) {
            return HttpRequestRetryKt.HttpRequestRetry$lambda$0((ClientPluginBuilder) obj);
        }
    });

    /* JADX INFO: renamed from: io.ktor.client.plugins.HttpRequestRetryKt$throwOnInvalidResponseBody$1, reason: invalid class name */
    /* JADX INFO: compiled from: HttpRequestRetry.kt */
    @DebugMetadata(c = "io.ktor.client.plugins.HttpRequestRetryKt", f = "HttpRequestRetry.kt", l = {488}, m = "throwOnInvalidResponseBody", v = 1)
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
            return HttpRequestRetryKt.throwOnInvalidResponseBody(null, this);
        }
    }

    static {
        KType kTypeTypeOf;
        KType kTypeTypeOf2;
        KType kTypeTypeOf3;
        KType kTypeTypeOf4;
        KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(Integer.class);
        KType kTypeTypeOf5 = null;
        try {
            kTypeTypeOf = Reflection.typeOf(Integer.TYPE);
        } catch (Throwable unused) {
            kTypeTypeOf = null;
        }
        MaxRetriesPerRequestAttributeKey = new AttributeKey<>("MaxRetriesPerRequestAttributeKey", new TypeInfo(orCreateKotlinClass, kTypeTypeOf));
        KClass orCreateKotlinClass2 = Reflection.getOrCreateKotlinClass(Function3.class);
        try {
            KTypeProjection.Companion companion = KTypeProjection.Companion;
            kTypeTypeOf2 = Reflection.typeOf(Function3.class, companion.invariant(Reflection.typeOf(HttpRetryShouldRetryContext.class)), companion.invariant(Reflection.typeOf(HttpRequest.class)), companion.invariant(Reflection.typeOf(HttpResponse.class)), companion.invariant(Reflection.typeOf(Boolean.TYPE)));
        } catch (Throwable unused2) {
            kTypeTypeOf2 = null;
        }
        ShouldRetryPerRequestAttributeKey = new AttributeKey<>("ShouldRetryPerRequestAttributeKey", new TypeInfo(orCreateKotlinClass2, kTypeTypeOf2));
        KClass orCreateKotlinClass3 = Reflection.getOrCreateKotlinClass(Function3.class);
        try {
            KTypeProjection.Companion companion2 = KTypeProjection.Companion;
            kTypeTypeOf3 = Reflection.typeOf(Function3.class, companion2.invariant(Reflection.typeOf(HttpRetryShouldRetryContext.class)), companion2.invariant(Reflection.typeOf(HttpRequestBuilder.class)), companion2.invariant(Reflection.typeOf(Throwable.class)), companion2.invariant(Reflection.typeOf(Boolean.TYPE)));
        } catch (Throwable unused3) {
            kTypeTypeOf3 = null;
        }
        ShouldRetryOnExceptionPerRequestAttributeKey = new AttributeKey<>("ShouldRetryOnExceptionPerRequestAttributeKey", new TypeInfo(orCreateKotlinClass3, kTypeTypeOf3));
        KClass orCreateKotlinClass4 = Reflection.getOrCreateKotlinClass(Function2.class);
        try {
            KTypeProjection.Companion companion3 = KTypeProjection.Companion;
            kTypeTypeOf4 = Reflection.typeOf(Function2.class, companion3.invariant(Reflection.typeOf(HttpRetryModifyRequestContext.class)), companion3.invariant(Reflection.typeOf(HttpRequestBuilder.class)), companion3.invariant(Reflection.typeOf(Unit.class)));
        } catch (Throwable unused4) {
            kTypeTypeOf4 = null;
        }
        ModifyRequestPerRequestAttributeKey = new AttributeKey<>("ModifyRequestPerRequestAttributeKey", new TypeInfo(orCreateKotlinClass4, kTypeTypeOf4));
        KClass orCreateKotlinClass5 = Reflection.getOrCreateKotlinClass(Function2.class);
        try {
            KTypeProjection.Companion companion4 = KTypeProjection.Companion;
            kTypeTypeOf5 = Reflection.typeOf(Function2.class, companion4.invariant(Reflection.typeOf(HttpRetryDelayContext.class)), companion4.invariant(Reflection.typeOf(Integer.TYPE)), companion4.invariant(Reflection.typeOf(Long.TYPE)));
        } catch (Throwable unused5) {
        }
        RetryDelayPerRequestAttributeKey = new AttributeKey<>("RetryDelayPerRequestAttributeKey", new TypeInfo(orCreateKotlinClass5, kTypeTypeOf5));
    }

    public static final EventDefinition<HttpRetryEventData> getHttpRequestRetryEvent() {
        return HttpRequestRetryEvent;
    }

    public static final Unit HttpRequestRetry$lambda$0(ClientPluginBuilder createClientPlugin) {
        Intrinsics.checkNotNullParameter(createClientPlugin, "$this$createClientPlugin");
        Function3<HttpRetryShouldRetryContext, HttpRequest, HttpResponse, Boolean> shouldRetry$ktor_client_core = ((HttpRequestRetryConfig) createClientPlugin.getPluginConfig()).getShouldRetry$ktor_client_core();
        Function3<HttpRetryShouldRetryContext, HttpRequestBuilder, Throwable, Boolean> shouldRetryOnException$ktor_client_core = ((HttpRequestRetryConfig) createClientPlugin.getPluginConfig()).getShouldRetryOnException$ktor_client_core();
        Function2<HttpRetryDelayContext, Integer, Long> delayMillis$ktor_client_core = ((HttpRequestRetryConfig) createClientPlugin.getPluginConfig()).getDelayMillis$ktor_client_core();
        Function2<Long, Continuation<? super Unit>, Object> delay$ktor_client_core = ((HttpRequestRetryConfig) createClientPlugin.getPluginConfig()).getDelay$ktor_client_core();
        int maxRetries = ((HttpRequestRetryConfig) createClientPlugin.getPluginConfig()).getMaxRetries();
        Function2<HttpRetryModifyRequestContext, HttpRequestBuilder, Unit> modifyRequest = ((HttpRequestRetryConfig) createClientPlugin.getPluginConfig()).getModifyRequest();
        createClientPlugin.onRequest(new HttpRequestRetryKt$HttpRequestRetry$2$1(maxRetries, null));
        createClientPlugin.on(Send.INSTANCE, new HttpRequestRetryKt$HttpRequestRetry$2$2(shouldRetry$ktor_client_core, shouldRetryOnException$ktor_client_core, maxRetries, delayMillis$ktor_client_core, modifyRequest, createClientPlugin, delay$ktor_client_core, null));
        return Unit.INSTANCE;
    }

    public static final boolean HttpRequestRetry$lambda$0$shouldRetry(int i, int i2, Function3<? super HttpRetryShouldRetryContext, ? super HttpRequest, ? super HttpResponse, Boolean> function3, HttpClientCall httpClientCall) {
        return i < i2 && function3.invoke(new HttpRetryShouldRetryContext(i + 1), httpClientCall.getRequest(), httpClientCall.getResponse()).booleanValue();
    }

    public static final boolean HttpRequestRetry$lambda$0$shouldRetryOnException(int i, int i2, Function3<? super HttpRetryShouldRetryContext, ? super HttpRequestBuilder, ? super Throwable, Boolean> function3, HttpRequestBuilder httpRequestBuilder, Throwable th) {
        return i < i2 && function3.invoke(new HttpRetryShouldRetryContext(i + 1), httpRequestBuilder, th).booleanValue();
    }

    public static final HttpRequestBuilder HttpRequestRetry$lambda$0$prepareRequest(HttpRequestBuilder httpRequestBuilder) {
        final HttpRequestBuilder httpRequestBuilderTakeFrom = new HttpRequestBuilder().takeFrom(httpRequestBuilder);
        httpRequestBuilder.getExecutionContext().invokeOnCompletion(new Function1() { // from class: io.ktor.client.plugins.HttpRequestRetryKt$$ExternalSyntheticLambda1
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return HttpRequestRetryKt.HttpRequestRetry$lambda$0$prepareRequest$0(httpRequestBuilderTakeFrom, (Throwable) obj);
            }
        });
        return httpRequestBuilderTakeFrom;
    }

    public static final Unit HttpRequestRetry$lambda$0$prepareRequest$0(HttpRequestBuilder httpRequestBuilder, Throwable th) {
        Job executionContext = httpRequestBuilder.getExecutionContext();
        Intrinsics.checkNotNull(executionContext, "null cannot be cast to non-null type kotlinx.coroutines.CompletableJob");
        CompletableJob completableJob = (CompletableJob) executionContext;
        if (th == null) {
            completableJob.complete();
        } else {
            completableJob.completeExceptionally(th);
        }
        return Unit.INSTANCE;
    }

    public static final AttributeKey<Integer> getMaxRetriesPerRequestAttributeKey() {
        return MaxRetriesPerRequestAttributeKey;
    }

    public static final boolean isTimeoutException(Throwable th) {
        Throwable thUnwrapCancellationException = ExceptionUtilsJvmKt.unwrapCancellationException(th);
        return (thUnwrapCancellationException instanceof HttpRequestTimeoutException) || (thUnwrapCancellationException instanceof ConnectTimeoutException) || (thUnwrapCancellationException instanceof SocketTimeoutException);
    }

    /* JADX WARN: Code duplicated, block: B:43:0x00af  */
    /* JADX WARN: Code duplicated, block: B:55:? A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object throwOnInvalidResponseBody(HttpResponse httpResponse, Continuation<? super Boolean> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        Throwable th;
        ByteReadChannel byteReadChannel;
        Object objM8326constructorimpl;
        Throwable thM8327exceptionOrNullimpl;
        Object objM8326constructorimpl2;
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
        boolean z = false;
        try {
            if (i2 == 0) {
                ResultKt.throwOnFailure(obj);
                if (DoubleReceivePluginKt.isSaved(httpResponse)) {
                    ByteReadChannel rawContent = httpResponse.getRawContent();
                    try {
                        anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpResponse);
                        anonymousClass1.L$1 = rawContent;
                        anonymousClass1.I$0 = 0;
                        anonymousClass1.label = 1;
                        Object objAwaitContent$default = ByteReadChannel.awaitContent$default(rawContent, 0, anonymousClass1, 1, null);
                        if (objAwaitContent$default == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        obj = objAwaitContent$default;
                        byteReadChannel = rawContent;
                    } catch (Throwable th2) {
                        th = th2;
                        byteReadChannel = rawContent;
                        Result.Companion companion = Result.Companion;
                        ByteReadChannelKt.cancel(byteReadChannel);
                        objM8326constructorimpl = Result.m8326constructorimpl(Unit.INSTANCE);
                        thM8327exceptionOrNullimpl = Result.m8327exceptionOrNullimpl(objM8326constructorimpl);
                        if (thM8327exceptionOrNullimpl != null) {
                            throw th;
                        }
                        LOGGER.debug("Failed to close response body channel", thM8327exceptionOrNullimpl);
                        throw th;
                    }
                }
                return Boxing.boxBoolean(z);
            }
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            byteReadChannel = (ByteReadChannel) anonymousClass1.L$1;
            try {
                ResultKt.throwOnFailure(obj);
            } catch (Throwable th3) {
                th = th3;
                try {
                    Result.Companion companion2 = Result.Companion;
                    ByteReadChannelKt.cancel(byteReadChannel);
                    objM8326constructorimpl = Result.m8326constructorimpl(Unit.INSTANCE);
                } catch (Throwable th4) {
                    Result.Companion companion3 = Result.Companion;
                    objM8326constructorimpl = Result.m8326constructorimpl(ResultKt.createFailure(th4));
                }
                thM8327exceptionOrNullimpl = Result.m8327exceptionOrNullimpl(objM8326constructorimpl);
                if (thM8327exceptionOrNullimpl != null) {
                    throw th;
                }
                LOGGER.debug("Failed to close response body channel", thM8327exceptionOrNullimpl);
                throw th;
            }
            Result.Companion companion4 = Result.Companion;
            ByteReadChannelKt.cancel(byteReadChannel);
            objM8326constructorimpl2 = Result.m8326constructorimpl(Unit.INSTANCE);
        } catch (Throwable th5) {
            Result.Companion companion5 = Result.Companion;
            objM8326constructorimpl2 = Result.m8326constructorimpl(ResultKt.createFailure(th5));
        }
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        Throwable thM8327exceptionOrNullimpl2 = Result.m8327exceptionOrNullimpl(objM8326constructorimpl2);
        if (thM8327exceptionOrNullimpl2 != null) {
            LOGGER.debug("Failed to close response body channel", thM8327exceptionOrNullimpl2);
        }
        if (zBooleanValue) {
            z = true;
        }
        return Boxing.boxBoolean(z);
    }
}
