package io.ktor.client.plugins;

import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverFriends;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverLogin;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesPublishedfileSteamclient;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.call.UtilsKt;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestPipeline;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpResponseContainer;
import io.ktor.client.statement.HttpResponsePipeline;
import io.ktor.http.ContentType;
import io.ktor.http.Headers;
import io.ktor.http.HeadersBuilder;
import io.ktor.http.HttpHeaders;
import io.ktor.http.HttpMessageBuilder;
import io.ktor.http.HttpMessagePropertiesKt;
import io.ktor.http.HttpStatusCode;
import io.ktor.http.cio.CIOMultipartDataBase;
import io.ktor.http.content.MultiPartData;
import io.ktor.http.content.OutgoingContent;
import io.ktor.http.content.TextContent;
import io.ktor.util.logging.KtorSimpleLoggerJvmKt;
import io.ktor.util.pipeline.PipelineContext;
import io.ktor.util.reflect.TypeInfo;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteReadChannelKt;
import io.ktor.utils.io.ByteReadChannelOperationsKt;
import io.ktor.utils.io.ByteWriteChannelOperationsKt;
import io.ktor.utils.io.DeprecationKt;
import io.ktor.utils.io.WriterJob;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlinx.coroutines.CompletableJob;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;
import kotlinx.io.Source;
import org.slf4j.Logger;

/* JADX INFO: compiled from: DefaultTransform.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class DefaultTransformKt {
    public static final Logger LOGGER = KtorSimpleLoggerJvmKt.KtorSimpleLogger("io.ktor.client.plugins.defaultTransformers");

    /* JADX INFO: renamed from: io.ktor.client.plugins.DefaultTransformKt$defaultTransformers$1, reason: invalid class name */
    /* JADX INFO: compiled from: DefaultTransform.kt */
    @DebugMetadata(c = "io.ktor.client.plugins.DefaultTransformKt$defaultTransformers$1", f = "DefaultTransform.kt", l = {SteammessagesPublishedfileSteamclient.PublishedFileDetails.LANGUAGE_FIELD_NUMBER}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass1 extends SuspendLambda implements Function3<PipelineContext<Object, HttpRequestBuilder>, Object, Continuation<? super Unit>, Object> {
        public /* synthetic */ Object L$0;
        public /* synthetic */ Object L$1;
        public Object L$2;
        public Object L$3;
        public int label;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(3, continuation);
        }

        @Override // kotlin.jvm.functions.Function3
        public final Object invoke(PipelineContext<Object, HttpRequestBuilder> pipelineContext, Object obj, Continuation<? super Unit> continuation) {
            AnonymousClass1 anonymousClass1 = new AnonymousClass1(continuation);
            anonymousClass1.L$0 = pipelineContext;
            anonymousClass1.L$1 = obj;
            return anonymousClass1.invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            OutgoingContent outgoingContentPlatformRequestDefaultTransform;
            final PipelineContext pipelineContext = (PipelineContext) this.L$0;
            final Object obj2 = this.L$1;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                HeadersBuilder headers = ((HttpRequestBuilder) pipelineContext.getContext()).getHeaders();
                HttpHeaders httpHeaders = HttpHeaders.INSTANCE;
                if (headers.get(httpHeaders.getAccept()) == null) {
                    ((HttpRequestBuilder) pipelineContext.getContext()).getHeaders().append(httpHeaders.getAccept(), "*/*");
                }
                final ContentType contentType = HttpMessagePropertiesKt.contentType((HttpMessageBuilder) pipelineContext.getContext());
                if (obj2 instanceof String) {
                    outgoingContentPlatformRequestDefaultTransform = new TextContent((String) obj2, contentType == null ? ContentType.Text.INSTANCE.getPlain() : contentType, null, 4, null);
                } else if (obj2 instanceof byte[]) {
                    outgoingContentPlatformRequestDefaultTransform = new OutgoingContent.ByteArrayContent(contentType, obj2) { // from class: io.ktor.client.plugins.DefaultTransformKt$defaultTransformers$1$content$1
                        public final /* synthetic */ Object $body;
                        public final long contentLength;
                        public final ContentType contentType;

                        {
                            this.$body = obj2;
                            this.contentType = contentType == null ? ContentType.Application.INSTANCE.getOctetStream() : contentType;
                            this.contentLength = ((byte[]) obj2).length;
                        }

                        @Override // io.ktor.http.content.OutgoingContent
                        public ContentType getContentType() {
                            return this.contentType;
                        }

                        @Override // io.ktor.http.content.OutgoingContent
                        public Long getContentLength() {
                            return Long.valueOf(this.contentLength);
                        }

                        @Override // io.ktor.http.content.OutgoingContent.ByteArrayContent
                        public byte[] bytes() {
                            return (byte[]) this.$body;
                        }
                    };
                } else if (obj2 instanceof ByteReadChannel) {
                    outgoingContentPlatformRequestDefaultTransform = new OutgoingContent.ReadChannelContent(pipelineContext, contentType, obj2) { // from class: io.ktor.client.plugins.DefaultTransformKt$defaultTransformers$1$content$2
                        public final /* synthetic */ Object $body;
                        public final Long contentLength;
                        public final ContentType contentType;

                        {
                            this.$body = obj2;
                            String str = pipelineContext.getContext().getHeaders().get(HttpHeaders.INSTANCE.getContentLength());
                            this.contentLength = str != null ? Long.valueOf(Long.parseLong(str)) : null;
                            this.contentType = contentType == null ? ContentType.Application.INSTANCE.getOctetStream() : contentType;
                        }

                        @Override // io.ktor.http.content.OutgoingContent
                        public Long getContentLength() {
                            return this.contentLength;
                        }

                        @Override // io.ktor.http.content.OutgoingContent
                        public ContentType getContentType() {
                            return this.contentType;
                        }

                        @Override // io.ktor.http.content.OutgoingContent.ReadChannelContent
                        public ByteReadChannel readFrom() {
                            return (ByteReadChannel) this.$body;
                        }
                    };
                } else {
                    outgoingContentPlatformRequestDefaultTransform = obj2 instanceof OutgoingContent ? (OutgoingContent) obj2 : DefaultTransformersJvmKt.platformRequestDefaultTransform(contentType, (HttpRequestBuilder) pipelineContext.getContext(), obj2);
                }
                if ((outgoingContentPlatformRequestDefaultTransform != null ? outgoingContentPlatformRequestDefaultTransform.getContentType() : null) != null) {
                    ((HttpRequestBuilder) pipelineContext.getContext()).getHeaders().remove(httpHeaders.getContentType());
                    DefaultTransformKt.LOGGER.trace("Transformed with default transformers request body for " + ((HttpRequestBuilder) pipelineContext.getContext()).getUrl() + " from " + Reflection.getOrCreateKotlinClass(obj2.getClass()));
                    this.L$0 = SpillingKt.nullOutSpilledVariable(pipelineContext);
                    this.L$1 = SpillingKt.nullOutSpilledVariable(obj2);
                    this.L$2 = SpillingKt.nullOutSpilledVariable(contentType);
                    this.L$3 = SpillingKt.nullOutSpilledVariable(outgoingContentPlatformRequestDefaultTransform);
                    this.label = 1;
                    if (pipelineContext.proceedWith(outgoingContentPlatformRequestDefaultTransform, this) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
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

    public static final void defaultTransformers(HttpClient httpClient) {
        Intrinsics.checkNotNullParameter(httpClient, "<this>");
        httpClient.getRequestPipeline().intercept(HttpRequestPipeline.Phases.getRender(), new AnonymousClass1(null));
        httpClient.getResponsePipeline().intercept(HttpResponsePipeline.Phases.getParse(), new AnonymousClass2(httpClient, null));
        DefaultTransformersJvmKt.platformResponseDefaultTransformers(httpClient);
    }

    /* JADX INFO: renamed from: io.ktor.client.plugins.DefaultTransformKt$defaultTransformers$2, reason: invalid class name */
    /* JADX INFO: compiled from: DefaultTransform.kt */
    @DebugMetadata(c = "io.ktor.client.plugins.DefaultTransformKt$defaultTransformers$2", f = "DefaultTransform.kt", l = {72, SteammessagesClientserverFriends.CMsgClientPersonaState.Friend.WATCHING_BROADCAST_VIEWERS_FIELD_NUMBER, SteammessagesClientserverFriends.CMsgClientPersonaState.Friend.WATCHING_BROADCAST_VIEWERS_FIELD_NUMBER, 81, 81, SteammessagesClientserverLogin.CMsgClientLogon.OTP_TYPE_FIELD_NUMBER, SteammessagesClientserverLogin.CMsgClientLogon.CREATE_NEW_PSN_LINKED_ACCOUNT_IF_NEEDED_FIELD_NUMBER, 116, 121, 137}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass2 extends SuspendLambda implements Function3<PipelineContext<HttpResponseContainer, HttpClientCall>, HttpResponseContainer, Continuation<? super Unit>, Object> {
        public final /* synthetic */ HttpClient $this_defaultTransformers;
        public /* synthetic */ Object L$0;
        public /* synthetic */ Object L$1;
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
        public AnonymousClass2(HttpClient httpClient, Continuation<? super AnonymousClass2> continuation) {
            super(3, continuation);
            this.$this_defaultTransformers = httpClient;
        }

        @Override // kotlin.jvm.functions.Function3
        public final Object invoke(PipelineContext<HttpResponseContainer, HttpClientCall> pipelineContext, HttpResponseContainer httpResponseContainer, Continuation<? super Unit> continuation) {
            AnonymousClass2 anonymousClass2 = new AnonymousClass2(this.$this_defaultTransformers, continuation);
            anonymousClass2.L$0 = pipelineContext;
            anonymousClass2.L$1 = httpResponseContainer;
            return anonymousClass2.invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:34:0x01bd A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:50:0x025a A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:87:0x0444 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:90:0x044c  */
        /* JADX WARN: Instruction removed from duplicated block: B:90:0x044c, please report this as an issue */
        /* JADX WARN: Multi-variable type inference failed */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            TypeInfo typeInfoComponent1;
            HttpResponse response;
            Object remaining;
            PipelineContext pipelineContext;
            TypeInfo typeInfo;
            Object obj2;
            HttpResponse httpResponse;
            Object objProceedWith;
            Object objProceedWith2;
            Object objProceedWith3;
            Object byteArray;
            TypeInfo typeInfo2;
            Object obj3;
            Object remaining2;
            PipelineContext pipelineContext2;
            Object obj4;
            HttpResponse httpResponse2;
            Object objProceedWith4;
            Object objProceedWith5;
            Object objProceedWith6;
            Object objProceedWith7;
            PipelineContext pipelineContext3 = (PipelineContext) this.L$0;
            HttpResponseContainer httpResponseContainer = (HttpResponseContainer) this.L$1;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object objBoxLong = null;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    typeInfoComponent1 = httpResponseContainer.component1();
                    Object objComponent2 = httpResponseContainer.component2();
                    if (!(objComponent2 instanceof ByteReadChannel)) {
                        return Unit.INSTANCE;
                    }
                    response = ((HttpClientCall) pipelineContext3.getContext()).getResponse();
                    KClass<?> type = typeInfoComponent1.getType();
                    if (Intrinsics.areEqual(type, Reflection.getOrCreateKotlinClass(Unit.class))) {
                        ByteReadChannelKt.cancel((ByteReadChannel) objComponent2);
                        HttpResponseContainer httpResponseContainer2 = new HttpResponseContainer(typeInfoComponent1, Unit.INSTANCE);
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfoComponent1;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(objComponent2);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                        this.label = 1;
                        objProceedWith4 = pipelineContext3.proceedWith(httpResponseContainer2, this);
                        if (objProceedWith4 == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        objBoxLong = (HttpResponseContainer) objProceedWith4;
                    } else if (Intrinsics.areEqual(type, Reflection.getOrCreateKotlinClass(Integer.TYPE))) {
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfoComponent1;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(objComponent2);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                        this.L$5 = pipelineContext3;
                        this.L$6 = typeInfoComponent1;
                        this.label = 2;
                        remaining2 = ByteReadChannelOperationsKt.readRemaining((ByteReadChannel) objComponent2, this);
                        if (remaining2 == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        pipelineContext2 = pipelineContext3;
                        typeInfo = typeInfoComponent1;
                        obj4 = objComponent2;
                        httpResponse2 = response;
                        HttpResponseContainer httpResponseContainer3 = new HttpResponseContainer(typeInfoComponent1, Boxing.boxInt(Integer.parseInt(DeprecationKt.readText((Source) remaining2))));
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfo;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(obj4);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                        this.L$5 = null;
                        this.L$6 = null;
                        this.label = 3;
                        objProceedWith5 = pipelineContext2.proceedWith(httpResponseContainer3, this);
                        if (objProceedWith5 == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        objBoxLong = (HttpResponseContainer) objProceedWith5;
                        typeInfoComponent1 = typeInfo;
                    } else if (Intrinsics.areEqual(type, Reflection.getOrCreateKotlinClass(Source.class)) || Intrinsics.areEqual(type, Reflection.getOrCreateKotlinClass(Source.class))) {
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfoComponent1;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(objComponent2);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                        this.L$5 = pipelineContext3;
                        this.L$6 = typeInfoComponent1;
                        this.label = 4;
                        remaining = ByteReadChannelOperationsKt.readRemaining((ByteReadChannel) objComponent2, this);
                        if (remaining == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        pipelineContext = pipelineContext3;
                        typeInfo = typeInfoComponent1;
                        obj2 = objComponent2;
                        httpResponse = response;
                        HttpResponseContainer httpResponseContainer4 = new HttpResponseContainer(typeInfoComponent1, remaining);
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfo;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(obj2);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(httpResponse);
                        this.L$5 = null;
                        this.L$6 = null;
                        this.label = 5;
                        objProceedWith6 = pipelineContext.proceedWith(httpResponseContainer4, this);
                        if (objProceedWith6 == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        objBoxLong = (HttpResponseContainer) objProceedWith6;
                        typeInfoComponent1 = typeInfo;
                    } else if (Intrinsics.areEqual(type, Reflection.getOrCreateKotlinClass(byte[].class))) {
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfoComponent1;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(objComponent2);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                        this.label = 6;
                        byteArray = ByteReadChannelOperationsKt.toByteArray((ByteReadChannel) objComponent2, this);
                        if (byteArray == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        typeInfo2 = typeInfoComponent1;
                        obj3 = objComponent2;
                        byte[] bArr = (byte[]) byteArray;
                        UtilsKt.checkContentLength(HttpMessagePropertiesKt.contentLength(((HttpClientCall) pipelineContext3.getContext()).getResponse()), bArr.length, ((HttpClientCall) pipelineContext3.getContext()).getRequest().getMethod());
                        HttpResponseContainer httpResponseContainer5 = new HttpResponseContainer(typeInfo2, bArr);
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfo2;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(obj3);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                        this.L$5 = SpillingKt.nullOutSpilledVariable(bArr);
                        this.label = 7;
                        objProceedWith7 = pipelineContext3.proceedWith(httpResponseContainer5, this);
                        if (objProceedWith7 == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        objBoxLong = (HttpResponseContainer) objProceedWith7;
                        typeInfoComponent1 = typeInfo2;
                    } else if (Intrinsics.areEqual(type, Reflection.getOrCreateKotlinClass(ByteReadChannel.class))) {
                        final CompletableJob completableJobJob = JobKt.Job((Job) response.getCoroutineContext().get(Job.Key));
                        WriterJob writerJobWriter$default = ByteWriteChannelOperationsKt.writer$default(pipelineContext3, this.$this_defaultTransformers.getCoroutineContext(), false, new DefaultTransformKt$defaultTransformers$2$result$channel$1(objComponent2, response, null), 2, null);
                        ByteWriteChannelOperationsKt.invokeOnCompletion(writerJobWriter$default, new Function1() { // from class: io.ktor.client.plugins.DefaultTransformKt$defaultTransformers$2$$ExternalSyntheticLambda0
                            @Override // kotlin.jvm.functions.Function1
                            public final Object invoke(Object obj5) {
                                return DefaultTransformKt.AnonymousClass2.invokeSuspend$lambda$0$0(completableJobJob, (Throwable) obj5);
                            }
                        });
                        ByteReadChannel channel = writerJobWriter$default.getChannel();
                        HttpResponseContainer httpResponseContainer6 = new HttpResponseContainer(typeInfoComponent1, channel);
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfoComponent1;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(objComponent2);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                        this.L$5 = SpillingKt.nullOutSpilledVariable(completableJobJob);
                        this.L$6 = SpillingKt.nullOutSpilledVariable(channel);
                        this.label = 8;
                        objProceedWith3 = pipelineContext3.proceedWith(httpResponseContainer6, this);
                        if (objProceedWith3 == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        objBoxLong = (HttpResponseContainer) objProceedWith3;
                    } else if (Intrinsics.areEqual(type, Reflection.getOrCreateKotlinClass(HttpStatusCode.class))) {
                        ByteReadChannelKt.cancel((ByteReadChannel) objComponent2);
                        HttpResponseContainer httpResponseContainer7 = new HttpResponseContainer(typeInfoComponent1, response.getStatus());
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfoComponent1;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(objComponent2);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                        this.label = 9;
                        objProceedWith2 = pipelineContext3.proceedWith(httpResponseContainer7, this);
                        if (objProceedWith2 == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        objBoxLong = (HttpResponseContainer) objProceedWith2;
                    } else if (Intrinsics.areEqual(type, Reflection.getOrCreateKotlinClass(MultiPartData.class))) {
                        Headers headers = ((HttpClientCall) pipelineContext3.getContext()).getResponse().getHeaders();
                        HttpHeaders httpHeaders = HttpHeaders.INSTANCE;
                        String str = headers.get(httpHeaders.getContentType());
                        if (str == null) {
                            throw new IllegalStateException("No content type provided for multipart");
                        }
                        ContentType contentType = ContentType.Companion.parse(str);
                        if (!contentType.match(ContentType.MultiPart.INSTANCE.getFormData())) {
                            throw new IllegalStateException(("Expected multipart/form-data, got " + contentType).toString());
                        }
                        String str2 = ((HttpClientCall) pipelineContext3.getContext()).getResponse().getHeaders().get(httpHeaders.getContentLength());
                        objBoxLong = str2 != null ? Boxing.boxLong(Long.parseLong(str2)) : null;
                        CIOMultipartDataBase cIOMultipartDataBase = new CIOMultipartDataBase(pipelineContext3.getCoroutineContext(), (ByteReadChannel) objComponent2, str, objBoxLong, 0L, 16, null);
                        HttpResponseContainer httpResponseContainer8 = new HttpResponseContainer(typeInfoComponent1, cIOMultipartDataBase);
                        this.L$0 = pipelineContext3;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                        this.L$2 = typeInfoComponent1;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(objComponent2);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                        this.L$5 = SpillingKt.nullOutSpilledVariable(str);
                        this.L$6 = SpillingKt.nullOutSpilledVariable(contentType);
                        this.L$7 = SpillingKt.nullOutSpilledVariable(objBoxLong);
                        this.L$8 = SpillingKt.nullOutSpilledVariable(cIOMultipartDataBase);
                        this.L$9 = SpillingKt.nullOutSpilledVariable(httpResponseContainer8);
                        this.label = 10;
                        objProceedWith = pipelineContext3.proceedWith(httpResponseContainer8, this);
                        if (objProceedWith == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        objBoxLong = (HttpResponseContainer) objProceedWith;
                    }
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 1:
                    TypeInfo typeInfo3 = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfoComponent1 = typeInfo3;
                    objProceedWith4 = obj;
                    objBoxLong = (HttpResponseContainer) objProceedWith4;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 2:
                    TypeInfo typeInfo4 = (TypeInfo) this.L$6;
                    pipelineContext2 = (PipelineContext) this.L$5;
                    httpResponse2 = (HttpResponse) this.L$4;
                    obj4 = this.L$3;
                    typeInfo = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfoComponent1 = typeInfo4;
                    remaining2 = obj;
                    HttpResponseContainer httpResponseContainer9 = new HttpResponseContainer(typeInfoComponent1, Boxing.boxInt(Integer.parseInt(DeprecationKt.readText((Source) remaining2))));
                    this.L$0 = pipelineContext3;
                    this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                    this.L$2 = typeInfo;
                    this.L$3 = SpillingKt.nullOutSpilledVariable(obj4);
                    this.L$4 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                    this.L$5 = null;
                    this.L$6 = null;
                    this.label = 3;
                    objProceedWith5 = pipelineContext2.proceedWith(httpResponseContainer9, this);
                    if (objProceedWith5 == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    objBoxLong = (HttpResponseContainer) objProceedWith5;
                    typeInfoComponent1 = typeInfo;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 3:
                    TypeInfo typeInfo5 = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfo = typeInfo5;
                    objProceedWith5 = obj;
                    objBoxLong = (HttpResponseContainer) objProceedWith5;
                    typeInfoComponent1 = typeInfo;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 4:
                    TypeInfo typeInfo6 = (TypeInfo) this.L$6;
                    pipelineContext = (PipelineContext) this.L$5;
                    httpResponse = (HttpResponse) this.L$4;
                    obj2 = this.L$3;
                    typeInfo = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfoComponent1 = typeInfo6;
                    remaining = obj;
                    HttpResponseContainer httpResponseContainer10 = new HttpResponseContainer(typeInfoComponent1, remaining);
                    this.L$0 = pipelineContext3;
                    this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                    this.L$2 = typeInfo;
                    this.L$3 = SpillingKt.nullOutSpilledVariable(obj2);
                    this.L$4 = SpillingKt.nullOutSpilledVariable(httpResponse);
                    this.L$5 = null;
                    this.L$6 = null;
                    this.label = 5;
                    objProceedWith6 = pipelineContext.proceedWith(httpResponseContainer10, this);
                    if (objProceedWith6 == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    objBoxLong = (HttpResponseContainer) objProceedWith6;
                    typeInfoComponent1 = typeInfo;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 5:
                    TypeInfo typeInfo7 = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfo = typeInfo7;
                    objProceedWith6 = obj;
                    objBoxLong = (HttpResponseContainer) objProceedWith6;
                    typeInfoComponent1 = typeInfo;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 6:
                    HttpResponse httpResponse3 = (HttpResponse) this.L$4;
                    obj3 = this.L$3;
                    typeInfo2 = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    response = httpResponse3;
                    byteArray = obj;
                    byte[] bArr2 = (byte[]) byteArray;
                    UtilsKt.checkContentLength(HttpMessagePropertiesKt.contentLength(((HttpClientCall) pipelineContext3.getContext()).getResponse()), bArr2.length, ((HttpClientCall) pipelineContext3.getContext()).getRequest().getMethod());
                    HttpResponseContainer httpResponseContainer11 = new HttpResponseContainer(typeInfo2, bArr2);
                    this.L$0 = pipelineContext3;
                    this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponseContainer);
                    this.L$2 = typeInfo2;
                    this.L$3 = SpillingKt.nullOutSpilledVariable(obj3);
                    this.L$4 = SpillingKt.nullOutSpilledVariable(response);
                    this.L$5 = SpillingKt.nullOutSpilledVariable(bArr2);
                    this.label = 7;
                    objProceedWith7 = pipelineContext3.proceedWith(httpResponseContainer11, this);
                    if (objProceedWith7 == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    objBoxLong = (HttpResponseContainer) objProceedWith7;
                    typeInfoComponent1 = typeInfo2;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 7:
                    TypeInfo typeInfo8 = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfo2 = typeInfo8;
                    objProceedWith7 = obj;
                    objBoxLong = (HttpResponseContainer) objProceedWith7;
                    typeInfoComponent1 = typeInfo2;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 8:
                    TypeInfo typeInfo9 = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfoComponent1 = typeInfo9;
                    objProceedWith3 = obj;
                    objBoxLong = (HttpResponseContainer) objProceedWith3;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 9:
                    TypeInfo typeInfo10 = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfoComponent1 = typeInfo10;
                    objProceedWith2 = obj;
                    objBoxLong = (HttpResponseContainer) objProceedWith2;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                case 10:
                    TypeInfo typeInfo11 = (TypeInfo) this.L$2;
                    ResultKt.throwOnFailure(obj);
                    typeInfoComponent1 = typeInfo11;
                    objProceedWith = obj;
                    objBoxLong = (HttpResponseContainer) objProceedWith;
                    if (objBoxLong != null) {
                        DefaultTransformKt.LOGGER.trace("Transformed with default transformers response body for " + ((HttpClientCall) pipelineContext3.getContext()).getRequest().getUrl() + " to " + typeInfoComponent1.getType());
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public static final Unit invokeSuspend$lambda$0$0(CompletableJob completableJob, Throwable th) {
            completableJob.complete();
            return Unit.INSTANCE;
        }
    }
}
