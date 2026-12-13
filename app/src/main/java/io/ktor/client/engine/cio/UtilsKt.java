package io.ktor.client.engine.cio;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverLogin;
import io.ktor.client.request.HttpRequestData;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.HttpResponseData;
import io.ktor.client.request.ResponseAdapter;
import io.ktor.client.utils.ExceptionUtilsJvmKt;
import io.ktor.http.Headers;
import io.ktor.http.HeadersImpl;
import io.ktor.http.HttpHeaders;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpMethodKt;
import io.ktor.http.HttpProtocolVersion;
import io.ktor.http.HttpStatusCode;
import io.ktor.http.URLBuilder;
import io.ktor.http.URLBuilderKt;
import io.ktor.http.URLUtilsKt;
import io.ktor.http.Url;
import io.ktor.http.cio.ChunkedTransferEncodingKt;
import io.ktor.http.cio.ConnectionOptions;
import io.ktor.http.cio.HttpHeadersMap;
import io.ktor.http.cio.HttpParserKt;
import io.ktor.http.cio.RequestResponseBuilder;
import io.ktor.http.cio.Response;
import io.ktor.http.content.OutgoingContent;
import io.ktor.util.date.GMTDate;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteReadChannelOperationsKt;
import io.ktor.utils.io.ByteWriteChannel;
import io.ktor.utils.io.ByteWriteChannelKt;
import io.ktor.utils.io.ByteWriteChannelOperationsKt;
import io.ktor.utils.io.ClosedReadChannelException;
import io.ktor.utils.io.ReaderJob;
import io.ktor.utils.io.ReaderScope;
import io.ktor.websocket.RawWebSocketJvmKt;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt__CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt__StringNumberConversionsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.GlobalScope;
import kotlinx.coroutines.JobKt;
import kotlinx.io.Source;
import org.tukaani.xz.common.Util;

/* JADX INFO: compiled from: utils.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class UtilsKt {

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.UtilsKt$startTunnel$1, reason: invalid class name */
    /* JADX INFO: compiled from: utils.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.UtilsKt", f = "utils.kt", l = {240, 241, 243, 250}, m = "startTunnel", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public int I$0;
        public int I$1;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public Object L$6;
        public Object L$7;
        public Object L$8;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return UtilsKt.startTunnel(null, null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.UtilsKt$writeHeaders$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: utils.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.UtilsKt", f = "utils.kt", l = {SteammessagesClientserverLogin.CMsgClientLogon.SONY_PSN_SERVICE_ID_FIELD_NUMBER, SteammessagesClientserverLogin.CMsgClientLogon.CREATE_NEW_PSN_LINKED_ACCOUNT_IF_NEEDED_FIELD_NUMBER, SteammessagesClientserverLogin.CMsgClientLogon.STEAMGUARD_DONT_REMEMBER_COMPUTER_FIELD_NUMBER}, m = "writeHeaders", v = 1)
    public static final class C00401 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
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
        public boolean Z$0;
        public boolean Z$1;
        public boolean Z$2;
        public int label;
        public /* synthetic */ Object result;

        public C00401(Continuation<? super C00401> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return UtilsKt.writeHeaders(null, null, false, false, this);
        }
    }

    public static /* synthetic */ Object writeRequest$default(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, boolean z, boolean z2, Continuation continuation, int i, Object obj) {
        if ((i & 16) != 0) {
            z2 = true;
        }
        return writeRequest(httpRequestData, byteWriteChannel, coroutineContext, z, z2, continuation);
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.UtilsKt$writeRequest$2, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: utils.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.UtilsKt$writeRequest$2", f = "utils.kt", l = {30, 31}, m = "invokeSuspend", v = 1)
    public static final class C00412 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        public final /* synthetic */ CoroutineContext $callContext;
        public final /* synthetic */ boolean $closeChannel;
        public final /* synthetic */ ByteWriteChannel $output;
        public final /* synthetic */ boolean $overProxy;
        public final /* synthetic */ HttpRequestData $request;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public C00412(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, boolean z, boolean z2, CoroutineContext coroutineContext, Continuation<? super C00412> continuation) {
            super(2, continuation);
            this.$request = httpRequestData;
            this.$output = byteWriteChannel;
            this.$overProxy = z;
            this.$closeChannel = z2;
            this.$callContext = coroutineContext;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return new C00412(this.$request, this.$output, this.$overProxy, this.$closeChannel, this.$callContext, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00412) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                HttpRequestData httpRequestData = this.$request;
                ByteWriteChannel byteWriteChannel = this.$output;
                boolean z = this.$overProxy;
                boolean z2 = this.$closeChannel;
                this.label = 1;
                if (UtilsKt.writeHeaders(httpRequestData, byteWriteChannel, z, z2, this) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i == 1) {
                    ResultKt.throwOnFailure(obj);
                } else {
                    if (i != 2) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                return Unit.INSTANCE;
            }
            HttpRequestData httpRequestData2 = this.$request;
            ByteWriteChannel byteWriteChannel2 = this.$output;
            CoroutineContext coroutineContext = this.$callContext;
            this.label = 2;
            if (UtilsKt.writeBody$default(httpRequestData2, byteWriteChannel2, coroutineContext, false, this, 8, null) == coroutine_suspended) {
                return coroutine_suspended;
            }
            return Unit.INSTANCE;
        }
    }

    public static final Object writeRequest(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, boolean z, boolean z2, Continuation<? super Unit> continuation) {
        Object objWithContext = BuildersKt.withContext(coroutineContext, new C00412(httpRequestData, byteWriteChannel, z, z2, coroutineContext, null), continuation);
        return objWithContext == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objWithContext : Unit.INSTANCE;
    }

    /* JADX WARN: Code duplicated, block: B:109:0x03ab A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:110:0x03ac  */
    /* JADX WARN: Code duplicated, block: B:114:0x03b3  */
    /* JADX WARN: Code duplicated, block: B:118:0x0359 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:7:0x0019  */
    /* JADX WARN: Code duplicated, block: B:93:0x032d A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:94:0x032e  */
    public static final Object writeHeaders(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, boolean z, boolean z2, Continuation<? super Unit> continuation) throws Throwable {
        C00401 c00401;
        HttpMethod method;
        Url urlRebuildIfNeeded;
        Headers headers;
        OutgoingContent body;
        String str;
        String str2;
        boolean zIsChunked;
        Object obj;
        boolean z3;
        boolean z4;
        String str3;
        String str4;
        RequestResponseBuilder requestResponseBuilder;
        boolean z5;
        Object obj2;
        Url urlBuild;
        String fullPath;
        String hostWithPort;
        HttpMethod httpMethod;
        int i;
        Object obj3;
        Headers headers2;
        String str5;
        Url url;
        Object obj4;
        RequestResponseBuilder requestResponseBuilder2;
        RequestResponseBuilder requestResponseBuilder3;
        Throwable th;
        ByteWriteChannel byteWriteChannel2 = byteWriteChannel;
        if (continuation instanceof C00401) {
            c00401 = (C00401) continuation;
            int i2 = c00401.label;
            if ((i2 & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00401.label = i2 - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00401 = new C00401(continuation);
            }
        } else {
            c00401 = new C00401(continuation);
        }
        Object obj5 = c00401.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i3 = c00401.label;
        if (i3 != 0) {
            if (i3 == 1) {
                int i4 = c00401.I$0;
                boolean z6 = c00401.Z$2;
                z5 = c00401.Z$1;
                z4 = c00401.Z$0;
                String str6 = (String) c00401.L$12;
                Url url2 = (Url) c00401.L$11;
                str4 = (String) c00401.L$10;
                String str7 = (String) c00401.L$9;
                str3 = (String) c00401.L$8;
                str5 = (String) c00401.L$7;
                body = (OutgoingContent) c00401.L$6;
                headers2 = (Headers) c00401.L$5;
                Url url3 = (Url) c00401.L$4;
                HttpMethod httpMethod2 = (HttpMethod) c00401.L$3;
                RequestResponseBuilder requestResponseBuilder4 = (RequestResponseBuilder) c00401.L$2;
                ByteWriteChannel byteWriteChannel3 = (ByteWriteChannel) c00401.L$1;
                httpRequestData = (HttpRequestData) c00401.L$0;
                try {
                    ResultKt.throwOnFailure(obj5);
                    i = i4;
                    httpMethod = httpMethod2;
                    obj3 = coroutine_suspended;
                    fullPath = str6;
                    urlRebuildIfNeeded = url3;
                    requestResponseBuilder = requestResponseBuilder4;
                    byteWriteChannel2 = byteWriteChannel3;
                    zIsChunked = z6;
                    url = url2;
                    str2 = str7;
                    try {
                        c00401.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                        c00401.L$1 = byteWriteChannel2;
                        c00401.L$2 = requestResponseBuilder;
                        c00401.L$3 = SpillingKt.nullOutSpilledVariable(httpMethod);
                        c00401.L$4 = SpillingKt.nullOutSpilledVariable(urlRebuildIfNeeded);
                        c00401.L$5 = SpillingKt.nullOutSpilledVariable(headers2);
                        c00401.L$6 = SpillingKt.nullOutSpilledVariable(body);
                        c00401.L$7 = SpillingKt.nullOutSpilledVariable(str5);
                        c00401.L$8 = SpillingKt.nullOutSpilledVariable(str3);
                        c00401.L$9 = SpillingKt.nullOutSpilledVariable(str2);
                        c00401.L$10 = SpillingKt.nullOutSpilledVariable(str4);
                        c00401.L$11 = SpillingKt.nullOutSpilledVariable(url);
                        c00401.L$12 = SpillingKt.nullOutSpilledVariable(fullPath);
                        c00401.Z$0 = z4;
                        c00401.Z$1 = z5;
                        c00401.Z$2 = zIsChunked;
                        c00401.I$0 = i;
                        c00401.label = 2;
                        obj4 = obj3;
                        if (byteWriteChannel2.flush(c00401) == obj4) {
                            return obj4;
                        }
                        requestResponseBuilder2 = requestResponseBuilder;
                        requestResponseBuilder2.release();
                        return Unit.INSTANCE;
                    } catch (Throwable th2) {
                        th = th2;
                        obj = obj3;
                        str = str5;
                        headers = headers2;
                        method = httpMethod;
                    }
                } catch (Throwable th3) {
                    th = th3;
                    zIsChunked = z6;
                    obj = coroutine_suspended;
                    urlRebuildIfNeeded = url3;
                    str2 = str7;
                    str = str5;
                    headers = headers2;
                    method = httpMethod2;
                    requestResponseBuilder = requestResponseBuilder4;
                    byteWriteChannel2 = byteWriteChannel3;
                }
            } else {
                if (i3 != 2) {
                    if (i3 != 3) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    th = (Throwable) c00401.L$11;
                    requestResponseBuilder3 = (RequestResponseBuilder) c00401.L$2;
                    try {
                        ResultKt.throwOnFailure(obj5);
                        throw th;
                    } catch (Throwable th4) {
                        th = th4;
                        requestResponseBuilder3.release();
                        throw th;
                    }
                }
                boolean z7 = c00401.Z$2;
                boolean z8 = c00401.Z$1;
                boolean z9 = c00401.Z$0;
                String str8 = (String) c00401.L$10;
                str2 = (String) c00401.L$9;
                String str9 = (String) c00401.L$8;
                str = (String) c00401.L$7;
                OutgoingContent outgoingContent = (OutgoingContent) c00401.L$6;
                headers = (Headers) c00401.L$5;
                Url url4 = (Url) c00401.L$4;
                method = (HttpMethod) c00401.L$3;
                requestResponseBuilder2 = (RequestResponseBuilder) c00401.L$2;
                ByteWriteChannel byteWriteChannel4 = (ByteWriteChannel) c00401.L$1;
                httpRequestData = (HttpRequestData) c00401.L$0;
                try {
                    ResultKt.throwOnFailure(obj5);
                    requestResponseBuilder2.release();
                    return Unit.INSTANCE;
                } catch (Throwable th5) {
                    th = th5;
                    urlRebuildIfNeeded = url4;
                    body = outgoingContent;
                    str3 = str9;
                    str4 = str8;
                    requestResponseBuilder = requestResponseBuilder2;
                    zIsChunked = z7;
                    z5 = z8;
                    obj = coroutine_suspended;
                    byteWriteChannel2 = byteWriteChannel4;
                    z4 = z9;
                }
            }
            if (z5) {
                try {
                    c00401.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                    c00401.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel2);
                    c00401.L$2 = requestResponseBuilder;
                    c00401.L$3 = SpillingKt.nullOutSpilledVariable(method);
                    c00401.L$4 = SpillingKt.nullOutSpilledVariable(urlRebuildIfNeeded);
                    c00401.L$5 = SpillingKt.nullOutSpilledVariable(headers);
                    c00401.L$6 = SpillingKt.nullOutSpilledVariable(body);
                    c00401.L$7 = SpillingKt.nullOutSpilledVariable(str);
                    c00401.L$8 = SpillingKt.nullOutSpilledVariable(str3);
                    c00401.L$9 = SpillingKt.nullOutSpilledVariable(str2);
                    c00401.L$10 = SpillingKt.nullOutSpilledVariable(str4);
                    c00401.L$11 = th;
                    c00401.L$12 = null;
                    c00401.Z$0 = z4;
                    c00401.Z$1 = z5;
                    c00401.Z$2 = zIsChunked;
                    c00401.label = 3;
                    if (byteWriteChannel2.flushAndClose(c00401) == obj) {
                        return obj;
                    }
                    th = th;
                    throw th;
                } catch (Throwable th6) {
                    th = th6;
                    requestResponseBuilder3 = requestResponseBuilder;
                    requestResponseBuilder3.release();
                    throw th;
                }
            }
            requestResponseBuilder3 = requestResponseBuilder;
            throw th;
        }
        ResultKt.throwOnFailure(obj5);
        final RequestResponseBuilder requestResponseBuilder5 = new RequestResponseBuilder();
        method = httpRequestData.getMethod();
        urlRebuildIfNeeded = CIOEngineKt.rebuildIfNeeded(httpRequestData.getUrl());
        headers = httpRequestData.getHeaders();
        body = httpRequestData.getBody();
        HttpHeaders httpHeaders = HttpHeaders.INSTANCE;
        String strValueOf = headers.get(httpHeaders.getContentLength());
        if (strValueOf != null) {
            str = strValueOf;
        } else {
            Long contentLength = body.getContentLength();
            if (contentLength != null) {
                strValueOf = String.valueOf(contentLength.longValue());
                str = strValueOf;
            } else {
                str = null;
            }
        }
        String str10 = headers.get(httpHeaders.getTransferEncoding());
        str2 = body.getHeaders().get(httpHeaders.getTransferEncoding());
        zIsChunked = isChunked(str, str2, str10);
        String str11 = headers.get(httpHeaders.getExpect());
        try {
            if (urlRebuildIfNeeded.getRawSegments().isEmpty()) {
                try {
                    URLBuilder URLBuilder = URLUtilsKt.URLBuilder(urlRebuildIfNeeded);
                    obj2 = coroutine_suspended;
                    try {
                        URLBuilderKt.setEncodedPath(URLBuilder, "/");
                        urlBuild = URLBuilder.build();
                    } catch (Throwable th7) {
                        th = th7;
                        z4 = z;
                        obj = obj2;
                        str3 = str10;
                        str4 = str11;
                        requestResponseBuilder = requestResponseBuilder5;
                        z5 = z2;
                        if (z5) {
                            c00401.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                            c00401.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel2);
                            c00401.L$2 = requestResponseBuilder;
                            c00401.L$3 = SpillingKt.nullOutSpilledVariable(method);
                            c00401.L$4 = SpillingKt.nullOutSpilledVariable(urlRebuildIfNeeded);
                            c00401.L$5 = SpillingKt.nullOutSpilledVariable(headers);
                            c00401.L$6 = SpillingKt.nullOutSpilledVariable(body);
                            c00401.L$7 = SpillingKt.nullOutSpilledVariable(str);
                            c00401.L$8 = SpillingKt.nullOutSpilledVariable(str3);
                            c00401.L$9 = SpillingKt.nullOutSpilledVariable(str2);
                            c00401.L$10 = SpillingKt.nullOutSpilledVariable(str4);
                            c00401.L$11 = th;
                            c00401.L$12 = null;
                            c00401.Z$0 = z4;
                            c00401.Z$1 = z5;
                            c00401.Z$2 = zIsChunked;
                            c00401.label = 3;
                            if (byteWriteChannel2.flushAndClose(c00401) == obj) {
                                return obj;
                            }
                            th = th;
                            throw th;
                        }
                        requestResponseBuilder3 = requestResponseBuilder;
                        throw th;
                    }
                } catch (Throwable th8) {
                    th = th8;
                    obj2 = coroutine_suspended;
                    z4 = z;
                    obj = obj2;
                    str3 = str10;
                    str4 = str11;
                    requestResponseBuilder = requestResponseBuilder5;
                    z5 = z2;
                    if (z5) {
                        c00401.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                        c00401.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel2);
                        c00401.L$2 = requestResponseBuilder;
                        c00401.L$3 = SpillingKt.nullOutSpilledVariable(method);
                        c00401.L$4 = SpillingKt.nullOutSpilledVariable(urlRebuildIfNeeded);
                        c00401.L$5 = SpillingKt.nullOutSpilledVariable(headers);
                        c00401.L$6 = SpillingKt.nullOutSpilledVariable(body);
                        c00401.L$7 = SpillingKt.nullOutSpilledVariable(str);
                        c00401.L$8 = SpillingKt.nullOutSpilledVariable(str3);
                        c00401.L$9 = SpillingKt.nullOutSpilledVariable(str2);
                        c00401.L$10 = SpillingKt.nullOutSpilledVariable(str4);
                        c00401.L$11 = th;
                        c00401.L$12 = null;
                        c00401.Z$0 = z4;
                        c00401.Z$1 = z5;
                        c00401.Z$2 = zIsChunked;
                        c00401.label = 3;
                        if (byteWriteChannel2.flushAndClose(c00401) == obj) {
                            return obj;
                        }
                        th = th;
                        throw th;
                    }
                    requestResponseBuilder3 = requestResponseBuilder;
                    throw th;
                }
            } else {
                obj2 = coroutine_suspended;
                urlBuild = urlRebuildIfNeeded;
            }
            if (z) {
                fullPath = urlBuild.toString();
            } else {
                try {
                    fullPath = URLUtilsKt.getFullPath(urlBuild);
                } catch (Throwable th9) {
                    th = th9;
                    z3 = z2;
                    obj = obj2;
                    str2 = str2;
                    urlRebuildIfNeeded = urlRebuildIfNeeded;
                    z4 = z;
                    body = body;
                    str3 = str10;
                    str4 = str11;
                    requestResponseBuilder = requestResponseBuilder5;
                    z5 = z3;
                    byteWriteChannel2 = byteWriteChannel2;
                    httpRequestData = httpRequestData;
                    if (z5) {
                        c00401.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                        c00401.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel2);
                        c00401.L$2 = requestResponseBuilder;
                        c00401.L$3 = SpillingKt.nullOutSpilledVariable(method);
                        c00401.L$4 = SpillingKt.nullOutSpilledVariable(urlRebuildIfNeeded);
                        c00401.L$5 = SpillingKt.nullOutSpilledVariable(headers);
                        c00401.L$6 = SpillingKt.nullOutSpilledVariable(body);
                        c00401.L$7 = SpillingKt.nullOutSpilledVariable(str);
                        c00401.L$8 = SpillingKt.nullOutSpilledVariable(str3);
                        c00401.L$9 = SpillingKt.nullOutSpilledVariable(str2);
                        c00401.L$10 = SpillingKt.nullOutSpilledVariable(str4);
                        c00401.L$11 = th;
                        c00401.L$12 = null;
                        c00401.Z$0 = z4;
                        c00401.Z$1 = z5;
                        c00401.Z$2 = zIsChunked;
                        c00401.label = 3;
                        if (byteWriteChannel2.flushAndClose(c00401) == obj) {
                            return obj;
                        }
                        th = th;
                        throw th;
                    }
                    requestResponseBuilder3 = requestResponseBuilder;
                    throw th;
                }
            }
            requestResponseBuilder5.requestLine(method, fullPath, HttpProtocolVersion.Companion.getHTTP_1_1().toString());
            if (!headers.contains(httpHeaders.getHost())) {
                try {
                    if (urlRebuildIfNeeded.getProtocol().getDefaultPort() == urlRebuildIfNeeded.getPort()) {
                        hostWithPort = urlRebuildIfNeeded.getHost();
                    } else {
                        hostWithPort = URLUtilsKt.getHostWithPort(urlRebuildIfNeeded);
                    }
                    requestResponseBuilder5.headerLine(httpHeaders.getHost(), hostWithPort);
                } catch (Throwable th10) {
                    th = th10;
                    obj = obj2;
                    z4 = z;
                    str3 = str10;
                    str4 = str11;
                    requestResponseBuilder = requestResponseBuilder5;
                    z5 = z2;
                }
            }
            boolean z10 = body instanceof OutgoingContent.NoContent;
            int i5 = !z10 ? 1 : 0;
            if (str != null && (HttpMethodKt.getSupportsRequestBody(method) || !z10)) {
                requestResponseBuilder5.headerLine(httpHeaders.getContentLength(), str);
            }
            io.ktor.client.engine.UtilsKt.mergeHeaders(headers, body, new Function2() { // from class: io.ktor.client.engine.cio.UtilsKt$$ExternalSyntheticLambda1
                @Override // kotlin.jvm.functions.Function2
                public final Object invoke(Object obj6, Object obj7) {
                    return UtilsKt.writeHeaders$lambda$1(requestResponseBuilder5, (String) obj6, (String) obj7);
                }
            });
            if (zIsChunked && str10 == null && str2 == null && !(body instanceof OutgoingContent.NoContent)) {
                requestResponseBuilder5.headerLine(httpHeaders.getTransferEncoding(), "chunked");
            }
            if (expectContinue(str11, body)) {
                String expect = httpHeaders.getExpect();
                Intrinsics.checkNotNull(str11);
                requestResponseBuilder5.headerLine(expect, str11);
            }
            requestResponseBuilder5.emptyLine();
            Source sourceBuild = requestResponseBuilder5.build();
            c00401.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
            c00401.L$1 = byteWriteChannel2;
            c00401.L$2 = requestResponseBuilder5;
            c00401.L$3 = SpillingKt.nullOutSpilledVariable(method);
            c00401.L$4 = SpillingKt.nullOutSpilledVariable(urlRebuildIfNeeded);
            c00401.L$5 = SpillingKt.nullOutSpilledVariable(headers);
            c00401.L$6 = SpillingKt.nullOutSpilledVariable(body);
            c00401.L$7 = SpillingKt.nullOutSpilledVariable(str);
            c00401.L$8 = SpillingKt.nullOutSpilledVariable(str10);
            c00401.L$9 = SpillingKt.nullOutSpilledVariable(str2);
            c00401.L$10 = SpillingKt.nullOutSpilledVariable(str11);
            c00401.L$11 = SpillingKt.nullOutSpilledVariable(urlBuild);
            c00401.L$12 = SpillingKt.nullOutSpilledVariable(fullPath);
            c00401.Z$0 = z;
            z3 = z2;
            try {
                c00401.Z$1 = z3;
                c00401.Z$2 = zIsChunked;
                c00401.I$0 = i5;
                c00401.label = 1;
                Object obj6 = obj2;
                if (ByteWriteChannelOperationsKt.writePacket(byteWriteChannel2, sourceBuild, c00401) == obj6) {
                    return obj6;
                }
                urlRebuildIfNeeded = urlRebuildIfNeeded;
                httpMethod = method;
                i = i5;
                obj3 = obj6;
                body = body;
                headers2 = headers;
                str3 = str10;
                str5 = str;
                str4 = str11;
                url = urlBuild;
                requestResponseBuilder = requestResponseBuilder5;
                str2 = str2;
                z4 = z;
                z5 = z3;
                byteWriteChannel2 = byteWriteChannel2;
                httpRequestData = httpRequestData;
                c00401.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                c00401.L$1 = byteWriteChannel2;
                c00401.L$2 = requestResponseBuilder;
                c00401.L$3 = SpillingKt.nullOutSpilledVariable(httpMethod);
                c00401.L$4 = SpillingKt.nullOutSpilledVariable(urlRebuildIfNeeded);
                c00401.L$5 = SpillingKt.nullOutSpilledVariable(headers2);
                c00401.L$6 = SpillingKt.nullOutSpilledVariable(body);
                c00401.L$7 = SpillingKt.nullOutSpilledVariable(str5);
                c00401.L$8 = SpillingKt.nullOutSpilledVariable(str3);
                c00401.L$9 = SpillingKt.nullOutSpilledVariable(str2);
                c00401.L$10 = SpillingKt.nullOutSpilledVariable(str4);
                c00401.L$11 = SpillingKt.nullOutSpilledVariable(url);
                c00401.L$12 = SpillingKt.nullOutSpilledVariable(fullPath);
                c00401.Z$0 = z4;
                c00401.Z$1 = z5;
                c00401.Z$2 = zIsChunked;
                c00401.I$0 = i;
                c00401.label = 2;
                obj4 = obj3;
                if (byteWriteChannel2.flush(c00401) == obj4) {
                    return obj4;
                }
                requestResponseBuilder2 = requestResponseBuilder;
                requestResponseBuilder2.release();
                return Unit.INSTANCE;
            } catch (Throwable th11) {
                th = th11;
                obj = obj2;
                str2 = str2;
                urlRebuildIfNeeded = urlRebuildIfNeeded;
                z4 = z;
                body = body;
                str3 = str10;
                str4 = str11;
                requestResponseBuilder = requestResponseBuilder5;
                z5 = z3;
                byteWriteChannel2 = byteWriteChannel2;
                httpRequestData = httpRequestData;
            }
        } catch (Throwable th12) {
            th = th12;
            obj = coroutine_suspended;
            z3 = z2;
        }
    }

    public static /* synthetic */ Object writeHeaders$default(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, boolean z, boolean z2, Continuation continuation, int i, Object obj) {
        if ((i & 8) != 0) {
            z2 = true;
        }
        return writeHeaders(httpRequestData, byteWriteChannel, z, z2, continuation);
    }

    public static final Unit writeHeaders$lambda$1(RequestResponseBuilder requestResponseBuilder, String key, String value) {
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(value, "value");
        HttpHeaders httpHeaders = HttpHeaders.INSTANCE;
        if (Intrinsics.areEqual(key, httpHeaders.getContentLength()) || Intrinsics.areEqual(key, httpHeaders.getExpect())) {
            return Unit.INSTANCE;
        }
        requestResponseBuilder.headerLine(key, value);
        return Unit.INSTANCE;
    }

    public static /* synthetic */ Object writeBody$default(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, boolean z, Continuation continuation, int i, Object obj) {
        if ((i & 8) != 0) {
            z = true;
        }
        return writeBody(httpRequestData, byteWriteChannel, coroutineContext, z, continuation);
    }

    public static final Object writeBody(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, boolean z, Continuation<? super Unit> continuation) {
        ByteWriteChannel channel;
        OutgoingContent unwrapped = getUnwrapped(httpRequestData.getBody());
        if (unwrapped instanceof OutgoingContent.NoContent) {
            if (z) {
                ByteWriteChannelKt.close(byteWriteChannel);
            }
            return Unit.INSTANCE;
        }
        Headers headers = httpRequestData.getHeaders();
        HttpHeaders httpHeaders = HttpHeaders.INSTANCE;
        String strValueOf = headers.get(httpHeaders.getContentLength());
        if (strValueOf == null) {
            Long contentLength = unwrapped.getContentLength();
            strValueOf = contentLength != null ? String.valueOf(contentLength.longValue()) : null;
        }
        ReaderJob readerJobEncodeChunked = isChunked(strValueOf, unwrapped.getHeaders().get(httpHeaders.getTransferEncoding()), httpRequestData.getHeaders().get(httpHeaders.getTransferEncoding())) ? ChunkedTransferEncodingKt.encodeChunked(byteWriteChannel, coroutineContext) : null;
        BuildersKt__Builders_commonKt.launch$default(CoroutineScopeKt.CoroutineScope(coroutineContext.plus(new CoroutineName("cio-client-body-writer"))), null, null, new C00392(httpRequestData, unwrapped, (readerJobEncodeChunked == null || (channel = readerJobEncodeChunked.getChannel()) == null) ? byteWriteChannel : channel, readerJobEncodeChunked, byteWriteChannel, z, null), 3, null);
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.UtilsKt$writeBody$2, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: utils.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.UtilsKt$writeBody$2", f = "utils.kt", l = {130, 135, 137, 135, 137}, m = "invokeSuspend", v = 1)
    public static final class C00392 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        public final /* synthetic */ OutgoingContent $body;
        public final /* synthetic */ ByteWriteChannel $channel;
        public final /* synthetic */ ReaderJob $chunkedJob;
        public final /* synthetic */ boolean $closeChannel;
        public final /* synthetic */ ByteWriteChannel $output;
        public final /* synthetic */ HttpRequestData $request;
        public Object L$0;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public C00392(HttpRequestData httpRequestData, OutgoingContent outgoingContent, ByteWriteChannel byteWriteChannel, ReaderJob readerJob, ByteWriteChannel byteWriteChannel2, boolean z, Continuation<? super C00392> continuation) {
            super(2, continuation);
            this.$request = httpRequestData;
            this.$body = outgoingContent;
            this.$channel = byteWriteChannel;
            this.$chunkedJob = readerJob;
            this.$output = byteWriteChannel2;
            this.$closeChannel = z;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return new C00392(this.$request, this.$body, this.$channel, this.$chunkedJob, this.$output, this.$closeChannel, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00392) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:33:0x006f  */
        /* JADX WARN: Code duplicated, block: B:35:0x0077 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:42:0x008a  */
        /* JADX WARN: Code duplicated, block: B:45:0x008e  */
        /* JADX WARN: Code duplicated, block: B:48:0x0093  */
        /* JADX WARN: Code duplicated, block: B:75:0x00df  */
        /* JADX WARN: Code duplicated, block: B:78:0x00e3  */
        /* JADX WARN: Code duplicated, block: B:81:0x00e8  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Throwable th;
            ByteWriteChannel channel;
            Throwable closedCause;
            Throwable thUnwrapCancellationException;
            Throwable th2;
            ReaderJob readerJob;
            ReaderJob readerJob2;
            ByteWriteChannel channel2;
            Throwable closedCause2;
            Throwable thUnwrapCancellationException2;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    HttpRequestData httpRequestData = this.$request;
                    OutgoingContent outgoingContent = this.$body;
                    ByteWriteChannel byteWriteChannel = this.$channel;
                    this.label = 1;
                    if (UtilsKt.processOutgoingContent(httpRequestData, outgoingContent, byteWriteChannel, this) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i == 1) {
                        ResultKt.throwOnFailure(obj);
                    } else if (i == 2) {
                        ResultKt.throwOnFailure(obj);
                        readerJob = this.$chunkedJob;
                        if (readerJob != null && (channel2 = readerJob.getChannel()) != null) {
                            ByteWriteChannelKt.close(channel2);
                        }
                        readerJob2 = this.$chunkedJob;
                        if (readerJob2 != null) {
                            this.label = 3;
                            if (ByteWriteChannelOperationsKt.join(readerJob2, this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        }
                    } else {
                        if (i != 3) {
                            if (i == 4) {
                                Throwable th3 = (Throwable) this.L$0;
                                ResultKt.throwOnFailure(obj);
                                th = th3;
                                ReaderJob readerJob3 = this.$chunkedJob;
                                if (readerJob3 != null && (channel = readerJob3.getChannel()) != null) {
                                    ByteWriteChannelKt.close(channel);
                                }
                                ReaderJob readerJob4 = this.$chunkedJob;
                                if (readerJob4 != null) {
                                    this.L$0 = th;
                                    this.label = 5;
                                    if (ByteWriteChannelOperationsKt.join(readerJob4, this) == coroutine_suspended) {
                                        return coroutine_suspended;
                                    }
                                    th = th;
                                }
                                closedCause = this.$output.getClosedCause();
                                if (closedCause != null && (thUnwrapCancellationException = ExceptionUtilsJvmKt.unwrapCancellationException(closedCause)) != null) {
                                    th2 = thUnwrapCancellationException instanceof CancellationException ? null : thUnwrapCancellationException;
                                    if (th2 != null) {
                                        throw th2;
                                    }
                                }
                                if (this.$closeChannel) {
                                    ByteWriteChannelKt.close(this.$output);
                                }
                                throw th;
                            }
                            if (i != 5) {
                                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                            }
                            th = (Throwable) this.L$0;
                            ResultKt.throwOnFailure(obj);
                            th = th;
                            closedCause = this.$output.getClosedCause();
                            if (closedCause != null) {
                                if (thUnwrapCancellationException instanceof CancellationException) {
                                }
                                if (th2 != null) {
                                    throw th2;
                                }
                            }
                            if (this.$closeChannel) {
                                ByteWriteChannelKt.close(this.$output);
                            }
                            throw th;
                        }
                        ResultKt.throwOnFailure(obj);
                    }
                    closedCause2 = this.$output.getClosedCause();
                    if (closedCause2 != null && (thUnwrapCancellationException2 = ExceptionUtilsJvmKt.unwrapCancellationException(closedCause2)) != null) {
                        th2 = thUnwrapCancellationException2 instanceof CancellationException ? null : thUnwrapCancellationException2;
                        if (th2 != null) {
                            throw th2;
                        }
                    }
                    if (this.$closeChannel) {
                        ByteWriteChannelKt.close(this.$output);
                    }
                    return Unit.INSTANCE;
                }
                ByteWriteChannel byteWriteChannel2 = this.$channel;
                this.label = 2;
                if (byteWriteChannel2.flush(this) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                readerJob = this.$chunkedJob;
                if (readerJob != null) {
                    ByteWriteChannelKt.close(channel2);
                }
                readerJob2 = this.$chunkedJob;
                if (readerJob2 != null) {
                    this.label = 3;
                    if (ByteWriteChannelOperationsKt.join(readerJob2, this) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
                closedCause2 = this.$output.getClosedCause();
                if (closedCause2 != null) {
                    if (thUnwrapCancellationException2 instanceof CancellationException) {
                    }
                    if (th2 != null) {
                        throw th2;
                    }
                }
                if (this.$closeChannel) {
                    ByteWriteChannelKt.close(this.$output);
                }
                return Unit.INSTANCE;
            } catch (Throwable th4) {
                try {
                    ByteWriteChannelOperationsKt.close(this.$channel, th4);
                    throw th4;
                } catch (Throwable th5) {
                    th = th5;
                    ByteWriteChannel byteWriteChannel3 = this.$channel;
                    this.L$0 = th;
                    this.label = 4;
                    if (byteWriteChannel3.flush(this) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
            }
        }
    }

    public static final OutgoingContent getUnwrapped(OutgoingContent outgoingContent) {
        return outgoingContent instanceof OutgoingContent.ContentWrapper ? getUnwrapped(((OutgoingContent.ContentWrapper) outgoingContent).delegate()) : outgoingContent;
    }

    public static final Object processOutgoingContent(HttpRequestData httpRequestData, OutgoingContent outgoingContent, ByteWriteChannel byteWriteChannel, Continuation<? super Unit> continuation) throws Throwable {
        if (outgoingContent instanceof OutgoingContent.ByteArrayContent) {
            Object objWriteFully$default = ByteWriteChannelOperationsKt.writeFully$default(byteWriteChannel, ((OutgoingContent.ByteArrayContent) outgoingContent).bytes(), 0, 0, continuation, 6, null);
            return objWriteFully$default == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objWriteFully$default : Unit.INSTANCE;
        }
        if (outgoingContent instanceof OutgoingContent.ReadChannelContent) {
            Object objCopyAndClose = ByteReadChannelOperationsKt.copyAndClose(((OutgoingContent.ReadChannelContent) outgoingContent).readFrom(), byteWriteChannel, continuation);
            return objCopyAndClose == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objCopyAndClose : Unit.INSTANCE;
        }
        if (outgoingContent instanceof OutgoingContent.WriteChannelContent) {
            Object objWriteTo = ((OutgoingContent.WriteChannelContent) outgoingContent).writeTo(byteWriteChannel, continuation);
            return objWriteTo == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objWriteTo : Unit.INSTANCE;
        }
        if (outgoingContent instanceof OutgoingContent.ContentWrapper) {
            Object objProcessOutgoingContent = processOutgoingContent(httpRequestData, ((OutgoingContent.ContentWrapper) outgoingContent).delegate(), byteWriteChannel, continuation);
            return objProcessOutgoingContent == IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objProcessOutgoingContent : Unit.INSTANCE;
        }
        if (outgoingContent instanceof OutgoingContent.NoContent) {
            throw new IllegalStateException("unreachable code");
        }
        throw new NoWhenBranchMatchedException();
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.UtilsKt$readResponse$2, reason: invalid class name */
    /* JADX INFO: compiled from: utils.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.UtilsKt$readResponse$2", f = "utils.kt", l = {173}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super HttpResponseData>, Object> {
        public final /* synthetic */ CoroutineContext $callContext;
        public final /* synthetic */ ByteReadChannel $input;
        public final /* synthetic */ ByteWriteChannel $output;
        public final /* synthetic */ HttpRequestData $request;
        public final /* synthetic */ GMTDate $requestTime;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass2(ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, GMTDate gMTDate, HttpRequestData httpRequestData, Continuation<? super AnonymousClass2> continuation) {
            super(2, continuation);
            this.$input = byteReadChannel;
            this.$output = byteWriteChannel;
            this.$callContext = coroutineContext;
            this.$requestTime = gMTDate;
            this.$request = httpRequestData;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return new AnonymousClass2(this.$input, this.$output, this.$callContext, this.$requestTime, this.$request, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super HttpResponseData> continuation) {
            return ((AnonymousClass2) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Object response;
            ByteReadChannel empty;
            Throwable th;
            HttpStatusCode httpStatusCode;
            GMTDate gMTDate;
            Object obj2;
            String string;
            Long longOrNull;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                ByteReadChannel byteReadChannel = this.$input;
                this.label = 1;
                response = HttpParserKt.parseResponse(byteReadChannel, this);
                if (response == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
                response = obj;
            }
            Response response2 = (Response) response;
            if (response2 == null) {
                throw new ClosedReadChannelException(new EOFException("Failed to parse HTTP response: the server prematurely closed the connection"));
            }
            ByteReadChannel byteReadChannel2 = this.$input;
            ByteWriteChannel byteWriteChannel = this.$output;
            CoroutineContext coroutineContext = this.$callContext;
            GMTDate gMTDate2 = this.$requestTime;
            HttpRequestData httpRequestData = this.$request;
            try {
                HttpStatusCode httpStatusCode2 = new HttpStatusCode(response2.getStatus(), response2.getStatusText().toString());
                HttpHeadersMap headers = response2.getHeaders();
                HttpHeaders httpHeaders = HttpHeaders.INSTANCE;
                CharSequence charSequence = headers.get(httpHeaders.getContentLength());
                long jLongValue = (charSequence == null || (string = charSequence.toString()) == null || (longOrNull = StringsKt__StringNumberConversionsKt.toLongOrNull(string)) == null) ? -1L : longOrNull.longValue();
                CharSequence charSequence2 = response2.getHeaders().get(httpHeaders.getTransferEncoding());
                String string2 = charSequence2 != null ? charSequence2.toString() : null;
                ConnectionOptions connectionOptions = ConnectionOptions.Companion.parse(response2.getHeaders().get(httpHeaders.getConnection()));
                HeadersImpl headersImpl = new HeadersImpl(UtilsKt.toMap(response2.getHeaders()));
                HttpProtocolVersion httpProtocolVersion = HttpProtocolVersion.Companion.parse(response2.getVersion());
                HttpStatusCode.Companion companion = HttpStatusCode.Companion;
                if (Intrinsics.areEqual(httpStatusCode2, companion.getSwitchingProtocols())) {
                    HttpResponseData httpResponseData = new HttpResponseData(httpStatusCode2, gMTDate2, headersImpl, httpProtocolVersion, RawWebSocketJvmKt.RawWebSocket$default(byteReadChannel2, byteWriteChannel, 0L, true, coroutineContext, 4, null), coroutineContext);
                    CloseableKt.closeFinally(response2, null);
                    return httpResponseData;
                }
                if (Intrinsics.areEqual(httpRequestData.getMethod(), HttpMethod.Companion.getHead()) || CollectionsKt__CollectionsKt.listOf((Object[]) new HttpStatusCode[]{companion.getNotModified(), companion.getNoContent()}).contains(httpStatusCode2) || UtilsKt.isInformational(httpStatusCode2)) {
                    empty = ByteReadChannel.Companion.getEmpty();
                } else {
                    empty = ByteWriteChannelOperationsKt.writer$default(CoroutineScopeKt.CoroutineScope(coroutineContext.plus(new CoroutineName("cio-client-body-reader"))), null, true, new UtilsKt$readResponse$2$1$body$httpBodyParser$1(httpProtocolVersion, jLongValue, string2, connectionOptions, byteReadChannel2, null), 1, null).getChannel();
                }
                ResponseAdapter responseAdapter = (ResponseAdapter) httpRequestData.getAttributes().getOrNull(HttpRequestKt.getResponseAdapterAttributeKey());
                if (responseAdapter != null) {
                    th = null;
                    httpStatusCode = httpStatusCode2;
                    gMTDate = gMTDate2;
                    Object objAdapt = responseAdapter.adapt(httpRequestData, httpStatusCode2, headersImpl, empty, httpRequestData.getBody(), coroutineContext);
                    if (objAdapt != null) {
                        obj2 = objAdapt;
                    }
                    HttpResponseData httpResponseData2 = new HttpResponseData(httpStatusCode, gMTDate, headersImpl, httpProtocolVersion, obj2, coroutineContext);
                    CloseableKt.closeFinally(response2, th);
                    return httpResponseData2;
                }
                th = r5;
                httpStatusCode = httpStatusCode2;
                gMTDate = gMTDate2;
                obj2 = empty;
                HttpResponseData httpResponseData3 = new HttpResponseData(httpStatusCode, gMTDate, headersImpl, httpProtocolVersion, obj2, coroutineContext);
                CloseableKt.closeFinally(response2, th);
                return httpResponseData3;
            } catch (Throwable th2) {
                try {
                    throw th2;
                } catch (Throwable th3) {
                    CloseableKt.closeFinally(response2, th2);
                    throw th3;
                }
            }
        }
    }

    public static final Object readResponse(GMTDate gMTDate, HttpRequestData httpRequestData, ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, Continuation<? super HttpResponseData> continuation) {
        return BuildersKt.withContext(coroutineContext, new AnonymousClass2(byteReadChannel, byteWriteChannel, coroutineContext, gMTDate, httpRequestData, null), continuation);
    }

    /* JADX WARN: Code duplicated, block: B:53:0x018f A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:54:0x0190  */
    /* JADX WARN: Code duplicated, block: B:59:0x019d A[Catch: all -> 0x01ff, TryCatch #4 {all -> 0x01ff, blocks: (B:57:0x0195, B:59:0x019d, B:61:0x01ad, B:73:0x020c, B:74:0x0213), top: B:90:0x0195 }] */
    /* JADX WARN: Code duplicated, block: B:61:0x01ad A[Catch: all -> 0x01ff, TRY_LEAVE, TryCatch #4 {all -> 0x01ff, blocks: (B:57:0x0195, B:59:0x019d, B:61:0x01ad, B:73:0x020c, B:74:0x0213), top: B:90:0x0195 }] */
    /* JADX WARN: Code duplicated, block: B:63:0x01f0 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:64:0x01f1  */
    /* JADX WARN: Code duplicated, block: B:73:0x020c A[Catch: all -> 0x01ff, TRY_ENTER, TryCatch #4 {all -> 0x01ff, blocks: (B:57:0x0195, B:59:0x019d, B:61:0x01ad, B:73:0x020c, B:74:0x0213), top: B:90:0x0195 }] */
    /* JADX WARN: Code duplicated, block: B:79:0x021a A[Catch: all -> 0x007b, TryCatch #2 {all -> 0x007b, blocks: (B:70:0x0203, B:77:0x0216, B:78:0x0219, B:22:0x0076, B:55:0x0191, B:79:0x021a, B:80:0x0226, B:27:0x0092, B:51:0x0171, B:30:0x00ab, B:75:0x0214), top: B:87:0x0024, inners: #0 }] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Code duplicated, block: B:90:0x0195 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r12v11 */
    /* JADX WARN: Type inference failed for: r12v25, types: [io.ktor.http.cio.RequestResponseBuilder] */
    /* JADX WARN: Type inference failed for: r12v26 */
    /* JADX WARN: Type inference failed for: r12v27 */
    /* JADX WARN: Type inference failed for: r12v8 */
    /* JADX WARN: Type inference failed for: r12v9 */
    public static final Object startTunnel(HttpRequestData httpRequestData, ByteWriteChannel byteWriteChannel, ByteReadChannel byteReadChannel, Continuation<? super Unit> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        RequestResponseBuilder requestResponseBuilder;
        String hostWithPort;
        ByteWriteChannel byteWriteChannel2;
        HttpRequestData httpRequestData2;
        String str;
        ByteWriteChannel byteWriteChannel3;
        RequestResponseBuilder requestResponseBuilder2;
        HttpRequestData httpRequestData3;
        ByteWriteChannel byteWriteChannel4;
        Response response;
        Closeable closeable;
        CharSequence charSequence;
        Object objDiscard;
        Closeable closeable2;
        RequestResponseBuilder requestResponseBuilder3;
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
        Object response2 = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = anonymousClass1.label;
        try {
            if (i2 == 0) {
                ResultKt.throwOnFailure(response2);
                requestResponseBuilder = new RequestResponseBuilder();
                try {
                    hostWithPort = URLUtilsKt.getHostWithPort(httpRequestData.getUrl());
                    requestResponseBuilder.requestLine(new HttpMethod("CONNECT"), hostWithPort, HttpProtocolVersion.Companion.getHTTP_1_1().toString());
                    HttpHeaders httpHeaders = HttpHeaders.INSTANCE;
                    requestResponseBuilder.headerLine(httpHeaders.getHost(), hostWithPort);
                    requestResponseBuilder.headerLine("Proxy-Connection", "Keep-Alive");
                    String str2 = httpRequestData.getHeaders().get(httpHeaders.getUserAgent());
                    if (str2 != null) {
                        requestResponseBuilder.headerLine(httpHeaders.getUserAgent(), str2);
                    }
                    String str3 = httpRequestData.getHeaders().get(httpHeaders.getProxyAuthenticate());
                    if (str3 != null) {
                        requestResponseBuilder.headerLine(httpHeaders.getProxyAuthenticate(), str3);
                    }
                    String str4 = httpRequestData.getHeaders().get(httpHeaders.getProxyAuthorization());
                    if (str4 != null) {
                        requestResponseBuilder.headerLine(httpHeaders.getProxyAuthorization(), str4);
                    }
                    requestResponseBuilder.emptyLine();
                    Source sourceBuild = requestResponseBuilder.build();
                    anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
                    anonymousClass1.L$1 = byteWriteChannel;
                    anonymousClass1.L$2 = byteReadChannel;
                    anonymousClass1.L$3 = requestResponseBuilder;
                    anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(hostWithPort);
                    anonymousClass1.label = 1;
                    Object objWritePacket = ByteWriteChannelOperationsKt.writePacket(byteWriteChannel, sourceBuild, anonymousClass1);
                    byteWriteChannel2 = byteWriteChannel;
                    if (objWritePacket == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } catch (Throwable th) {
                    th = th;
                    byteWriteChannel = requestResponseBuilder;
                    byteWriteChannel.release();
                    throw th;
                }
            } else {
                if (i2 != 1) {
                    if (i2 == 2) {
                        str = (String) anonymousClass1.L$4;
                        RequestResponseBuilder requestResponseBuilder4 = (RequestResponseBuilder) anonymousClass1.L$3;
                        byteReadChannel = (ByteReadChannel) anonymousClass1.L$2;
                        ByteWriteChannel byteWriteChannel5 = (ByteWriteChannel) anonymousClass1.L$1;
                        httpRequestData2 = (HttpRequestData) anonymousClass1.L$0;
                        ResultKt.throwOnFailure(response2);
                        byteWriteChannel3 = byteWriteChannel5;
                        requestResponseBuilder2 = requestResponseBuilder4;
                        anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData2);
                        anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel3);
                        anonymousClass1.L$2 = byteReadChannel;
                        anonymousClass1.L$3 = requestResponseBuilder2;
                        anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(str);
                        anonymousClass1.label = 3;
                        response2 = HttpParserKt.parseResponse(byteReadChannel, anonymousClass1);
                        if (response2 == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        httpRequestData3 = httpRequestData2;
                        byteWriteChannel4 = byteWriteChannel3;
                        byteWriteChannel = requestResponseBuilder2;
                        response = (Response) response2;
                        if (response == null) {
                            throw new ClosedReadChannelException(new EOFException("Failed to parse CONNECT response: unexpected EOF"));
                        }
                        if (response.getStatus() / 200 != 1) {
                            throw new IOException("Can not establish tunnel connection");
                        }
                        charSequence = response.getHeaders().get(HttpHeaders.INSTANCE.getContentLength());
                        requestResponseBuilder3 = byteWriteChannel;
                        closeable2 = response;
                        if (charSequence != null) {
                            long j = Long.parseLong(charSequence.toString());
                            anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData3);
                            anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel4);
                            anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                            anonymousClass1.L$3 = byteWriteChannel;
                            anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(str);
                            anonymousClass1.L$5 = SpillingKt.nullOutSpilledVariable(response);
                            anonymousClass1.L$6 = response;
                            anonymousClass1.L$7 = SpillingKt.nullOutSpilledVariable(response);
                            anonymousClass1.L$8 = SpillingKt.nullOutSpilledVariable(charSequence);
                            anonymousClass1.I$0 = 0;
                            anonymousClass1.I$1 = 0;
                            anonymousClass1.label = 4;
                            objDiscard = ByteReadChannelOperationsKt.discard(byteReadChannel, j, anonymousClass1);
                            if (objDiscard == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            response2 = objDiscard;
                            closeable = response;
                            byteWriteChannel = byteWriteChannel;
                            Boxing.boxLong(((Number) response2).longValue());
                            closeable2 = closeable;
                            requestResponseBuilder3 = byteWriteChannel;
                        }
                        CloseableKt.closeFinally(closeable2, null);
                        requestResponseBuilder3.release();
                        return Unit.INSTANCE;
                    }
                    if (i2 != 3) {
                        if (i2 != 4) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        closeable = (Closeable) anonymousClass1.L$6;
                        byteWriteChannel = (RequestResponseBuilder) anonymousClass1.L$3;
                        try {
                            ResultKt.throwOnFailure(response2);
                            closeable = closeable;
                            byteWriteChannel = byteWriteChannel;
                            Boxing.boxLong(((Number) response2).longValue());
                            closeable2 = closeable;
                            requestResponseBuilder3 = byteWriteChannel;
                            CloseableKt.closeFinally(closeable2, null);
                            requestResponseBuilder3.release();
                            return Unit.INSTANCE;
                        } catch (Throwable th2) {
                            th = th2;
                            try {
                                throw th;
                            } catch (Throwable th3) {
                                CloseableKt.closeFinally(closeable, th);
                                throw th3;
                            }
                        }
                    }
                    str = (String) anonymousClass1.L$4;
                    RequestResponseBuilder requestResponseBuilder5 = (RequestResponseBuilder) anonymousClass1.L$3;
                    byteReadChannel = (ByteReadChannel) anonymousClass1.L$2;
                    ByteWriteChannel byteWriteChannel6 = (ByteWriteChannel) anonymousClass1.L$1;
                    httpRequestData3 = (HttpRequestData) anonymousClass1.L$0;
                    ResultKt.throwOnFailure(response2);
                    byteWriteChannel4 = byteWriteChannel6;
                    byteWriteChannel = requestResponseBuilder5;
                    response = (Response) response2;
                    if (response == null) {
                        throw new ClosedReadChannelException(new EOFException("Failed to parse CONNECT response: unexpected EOF"));
                    }
                    try {
                        if (response.getStatus() / 200 != 1) {
                            throw new IOException("Can not establish tunnel connection");
                        }
                        charSequence = response.getHeaders().get(HttpHeaders.INSTANCE.getContentLength());
                        requestResponseBuilder3 = byteWriteChannel;
                        closeable2 = response;
                        if (charSequence != null) {
                            long j2 = Long.parseLong(charSequence.toString());
                            anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData3);
                            anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel4);
                            anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                            anonymousClass1.L$3 = byteWriteChannel;
                            anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(str);
                            anonymousClass1.L$5 = SpillingKt.nullOutSpilledVariable(response);
                            anonymousClass1.L$6 = response;
                            anonymousClass1.L$7 = SpillingKt.nullOutSpilledVariable(response);
                            anonymousClass1.L$8 = SpillingKt.nullOutSpilledVariable(charSequence);
                            anonymousClass1.I$0 = 0;
                            anonymousClass1.I$1 = 0;
                            anonymousClass1.label = 4;
                            objDiscard = ByteReadChannelOperationsKt.discard(byteReadChannel, j2, anonymousClass1);
                            if (objDiscard == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            response2 = objDiscard;
                            closeable = response;
                            byteWriteChannel = byteWriteChannel;
                            Boxing.boxLong(((Number) response2).longValue());
                            closeable2 = closeable;
                            requestResponseBuilder3 = byteWriteChannel;
                        }
                        CloseableKt.closeFinally(closeable2, null);
                        requestResponseBuilder3.release();
                        return Unit.INSTANCE;
                    } catch (Throwable th4) {
                        th = th4;
                        closeable = response;
                        throw th;
                    }
                }
                String str5 = (String) anonymousClass1.L$4;
                RequestResponseBuilder requestResponseBuilder6 = (RequestResponseBuilder) anonymousClass1.L$3;
                byteReadChannel = (ByteReadChannel) anonymousClass1.L$2;
                ByteWriteChannel byteWriteChannel7 = (ByteWriteChannel) anonymousClass1.L$1;
                HttpRequestData httpRequestData4 = (HttpRequestData) anonymousClass1.L$0;
                ResultKt.throwOnFailure(response2);
                requestResponseBuilder = requestResponseBuilder6;
                byteWriteChannel2 = byteWriteChannel7;
                hostWithPort = str5;
                httpRequestData = httpRequestData4;
            }
            anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData);
            anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel2);
            anonymousClass1.L$2 = byteReadChannel;
            anonymousClass1.L$3 = requestResponseBuilder;
            anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(hostWithPort);
            anonymousClass1.label = 2;
            if (byteWriteChannel2.flush(anonymousClass1) == coroutine_suspended) {
                return coroutine_suspended;
            }
            httpRequestData2 = httpRequestData;
            str = hostWithPort;
            byteWriteChannel3 = byteWriteChannel2;
            requestResponseBuilder2 = requestResponseBuilder;
            anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData2);
            anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel3);
            anonymousClass1.L$2 = byteReadChannel;
            anonymousClass1.L$3 = requestResponseBuilder2;
            anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(str);
            anonymousClass1.label = 3;
            response2 = HttpParserKt.parseResponse(byteReadChannel, anonymousClass1);
            if (response2 == coroutine_suspended) {
                return coroutine_suspended;
            }
            httpRequestData3 = httpRequestData2;
            byteWriteChannel4 = byteWriteChannel3;
            byteWriteChannel = requestResponseBuilder2;
            response = (Response) response2;
            if (response == null) {
                throw new ClosedReadChannelException(new EOFException("Failed to parse CONNECT response: unexpected EOF"));
            }
            if (response.getStatus() / 200 != 1) {
                throw new IOException("Can not establish tunnel connection");
            }
            charSequence = response.getHeaders().get(HttpHeaders.INSTANCE.getContentLength());
            requestResponseBuilder3 = byteWriteChannel;
            closeable2 = response;
            if (charSequence != null) {
                long j3 = Long.parseLong(charSequence.toString());
                anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpRequestData3);
                anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(byteWriteChannel4);
                anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                anonymousClass1.L$3 = byteWriteChannel;
                anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(str);
                anonymousClass1.L$5 = SpillingKt.nullOutSpilledVariable(response);
                anonymousClass1.L$6 = response;
                anonymousClass1.L$7 = SpillingKt.nullOutSpilledVariable(response);
                anonymousClass1.L$8 = SpillingKt.nullOutSpilledVariable(charSequence);
                anonymousClass1.I$0 = 0;
                anonymousClass1.I$1 = 0;
                anonymousClass1.label = 4;
                objDiscard = ByteReadChannelOperationsKt.discard(byteReadChannel, j3, anonymousClass1);
                if (objDiscard == coroutine_suspended) {
                    return coroutine_suspended;
                }
                response2 = objDiscard;
                closeable = response;
                byteWriteChannel = byteWriteChannel;
                Boxing.boxLong(((Number) response2).longValue());
                closeable2 = closeable;
                requestResponseBuilder3 = byteWriteChannel;
            }
            CloseableKt.closeFinally(closeable2, null);
            requestResponseBuilder3.release();
            return Unit.INSTANCE;
        } catch (Throwable th5) {
            th = th5;
            byteWriteChannel.release();
            throw th;
        }
    }

    public static final Map<String, List<String>> toMap(HttpHeadersMap httpHeadersMap) {
        Intrinsics.checkNotNullParameter(httpHeadersMap, "<this>");
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator<Integer> it = httpHeadersMap.offsets().iterator();
        while (it.hasNext()) {
            int iIntValue = it.next().intValue();
            String string = httpHeadersMap.nameAtOffset(iIntValue).toString();
            String string2 = httpHeadersMap.valueAtOffset(iIntValue).toString();
            List list = (List) linkedHashMap.get(string);
            if ((list != null ? Boolean.valueOf(list.add(string2)) : null) == null) {
                linkedHashMap.put(string, CollectionsKt__CollectionsKt.mutableListOf(string2));
            }
        }
        return linkedHashMap;
    }

    public static final boolean isInformational(HttpStatusCode httpStatusCode) {
        Intrinsics.checkNotNullParameter(httpStatusCode, "<this>");
        return httpStatusCode.getValue() / 100 == 1;
    }

    public static /* synthetic */ ByteWriteChannel withoutClosePropagation$default(ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = true;
        }
        return withoutClosePropagation(byteWriteChannel, coroutineContext, z);
    }

    public static final ByteWriteChannel withoutClosePropagation(final ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, boolean z) {
        Intrinsics.checkNotNullParameter(byteWriteChannel, "<this>");
        Intrinsics.checkNotNullParameter(coroutineContext, "coroutineContext");
        if (z) {
            JobKt.getJob(coroutineContext).invokeOnCompletion(new Function1() { // from class: io.ktor.client.engine.cio.UtilsKt$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    return UtilsKt.withoutClosePropagation$lambda$0(byteWriteChannel, (Throwable) obj);
                }
            });
        }
        return ByteReadChannelOperationsKt.reader((CoroutineScope) GlobalScope.INSTANCE, coroutineContext, true, (Function2<? super ReaderScope, ? super Continuation<? super Unit>, ? extends Object>) new C00382(byteWriteChannel, null)).getChannel();
    }

    public static final Unit withoutClosePropagation$lambda$0(ByteWriteChannel byteWriteChannel, Throwable th) {
        ByteWriteChannelOperationsKt.close(byteWriteChannel, th);
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: io.ktor.client.engine.cio.UtilsKt$withoutClosePropagation$2, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: utils.kt */
    @DebugMetadata(c = "io.ktor.client.engine.cio.UtilsKt$withoutClosePropagation$2", f = "utils.kt", l = {292, 293}, m = "invokeSuspend", v = 1)
    public static final class C00382 extends SuspendLambda implements Function2<ReaderScope, Continuation<? super Unit>, Object> {
        public final /* synthetic */ ByteWriteChannel $this_withoutClosePropagation;
        public /* synthetic */ Object L$0;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public C00382(ByteWriteChannel byteWriteChannel, Continuation<? super C00382> continuation) {
            super(2, continuation);
            this.$this_withoutClosePropagation = byteWriteChannel;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            C00382 c00382 = new C00382(this.$this_withoutClosePropagation, continuation);
            c00382.L$0 = obj;
            return c00382;
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(ReaderScope readerScope, Continuation<? super Unit> continuation) {
            return ((C00382) create(readerScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            ReaderScope readerScope = (ReaderScope) this.L$0;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                ByteReadChannel channel = readerScope.getChannel();
                ByteWriteChannel byteWriteChannel = this.$this_withoutClosePropagation;
                this.L$0 = SpillingKt.nullOutSpilledVariable(readerScope);
                this.label = 1;
                if (ByteReadChannelOperationsKt.copyTo(channel, byteWriteChannel, Util.VLI_MAX, this) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i == 1) {
                    ResultKt.throwOnFailure(obj);
                } else {
                    if (i != 2) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                return Unit.INSTANCE;
            }
            ByteWriteChannel byteWriteChannel2 = this.$this_withoutClosePropagation;
            this.L$0 = SpillingKt.nullOutSpilledVariable(readerScope);
            this.label = 2;
            if (byteWriteChannel2.flush(this) == coroutine_suspended) {
                return coroutine_suspended;
            }
            return Unit.INSTANCE;
        }
    }

    public static final ByteWriteChannel handleHalfClosed(ByteWriteChannel byteWriteChannel, CoroutineContext coroutineContext, boolean z) {
        Intrinsics.checkNotNullParameter(byteWriteChannel, "<this>");
        Intrinsics.checkNotNullParameter(coroutineContext, "coroutineContext");
        return z ? byteWriteChannel : withoutClosePropagation$default(byteWriteChannel, coroutineContext, false, 2, null);
    }

    public static final boolean isChunked(String str, String str2, String str3) {
        return str == null || Intrinsics.areEqual(str2, "chunked") || Intrinsics.areEqual(str3, "chunked");
    }

    public static final boolean expectContinue(String str, OutgoingContent body) {
        Intrinsics.checkNotNullParameter(body, "body");
        return (str == null || (body instanceof OutgoingContent.NoContent)) ? false : true;
    }
}
