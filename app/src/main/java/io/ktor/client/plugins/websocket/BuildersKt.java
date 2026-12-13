package io.ktor.client.plugins.websocket;

import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.plugins.HttpClientPluginKt;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.client.utils.ExceptionUtilsJvmKt;
import io.ktor.http.URLBuilder;
import io.ktor.http.URLProtocol;
import io.ktor.util.reflect.TypeInfo;
import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CompletableDeferredKt;
import kotlinx.coroutines.CoroutineScope;

/* JADX INFO: compiled from: builders.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class BuildersKt {
    public static final Object webSocketSession(HttpClient httpClient, Function1<? super HttpRequestBuilder, Unit> function1, Continuation<? super DefaultClientWebSocketSession> continuation) {
        HttpClientPluginKt.plugin(httpClient, WebSockets.Plugin);
        CompletableDeferred completableDeferredCompletableDeferred$default = CompletableDeferredKt.CompletableDeferred$default(null, 1, null);
        HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
        httpRequestBuilder.url(new Function2() { // from class: io.ktor.client.plugins.websocket.BuildersKt$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function2
            public final Object invoke(Object obj, Object obj2) {
                return BuildersKt.webSocketSession$lambda$0$0((URLBuilder) obj, (URLBuilder) obj2);
            }
        });
        function1.invoke(httpRequestBuilder);
        BuildersKt__Builders_commonKt.launch$default(httpClient, null, null, new AnonymousClass2(new HttpStatement(httpRequestBuilder, httpClient), completableDeferredCompletableDeferred$default, null), 3, null);
        return completableDeferredCompletableDeferred$default.await(continuation);
    }

    public static final Unit webSocketSession$lambda$0$0(URLBuilder url, URLBuilder it) {
        Intrinsics.checkNotNullParameter(url, "$this$url");
        Intrinsics.checkNotNullParameter(it, "it");
        url.setProtocol(URLProtocol.Companion.getWS());
        url.setPort(url.getProtocol().getDefaultPort());
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: io.ktor.client.plugins.websocket.BuildersKt$webSocketSession$2, reason: invalid class name */
    /* JADX INFO: compiled from: builders.kt */
    @DebugMetadata(c = "io.ktor.client.plugins.websocket.BuildersKt$webSocketSession$2", f = "builders.kt", l = {269, 272, 56, 284, 284}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        public final /* synthetic */ CompletableDeferred<DefaultClientWebSocketSession> $sessionDeferred;
        public final /* synthetic */ HttpStatement $statement;
        public int I$0;
        public int I$1;
        public int I$2;
        public int I$3;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass2(HttpStatement httpStatement, CompletableDeferred<DefaultClientWebSocketSession> completableDeferred, Continuation<? super AnonymousClass2> continuation) {
            super(2, continuation);
            this.$statement = httpStatement;
            this.$sessionDeferred = completableDeferred;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return new AnonymousClass2(this.$statement, this.$sessionDeferred, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass2) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:50:0x0119 A[Catch: all -> 0x0188, TRY_ENTER, TRY_LEAVE, TryCatch #3 {all -> 0x0188, blocks: (B:50:0x0119, B:61:0x018c, B:62:0x0193), top: B:79:0x0117 }] */
        /* JADX WARN: Code duplicated, block: B:52:0x015b A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:53:0x015c  */
        /* JADX WARN: Code duplicated, block: B:57:0x0187 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:61:0x018c A[Catch: all -> 0x0188, TRY_ENTER, TryCatch #3 {all -> 0x0188, blocks: (B:50:0x0119, B:61:0x018c, B:62:0x0193), top: B:79:0x0117 }] */
        /* JADX WARN: Code duplicated, block: B:67:0x01bc A[RETURN] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            CompletableDeferred<DefaultClientWebSocketSession> completableDeferred;
            Object objFetchStreamingResponse;
            HttpStatement httpStatement;
            int i;
            int i2;
            int i3;
            HttpResponse httpResponse;
            HttpResponse httpResponse2;
            int i4;
            int i5;
            KType kTypeTypeOf;
            Object objBodyNullable;
            HttpStatement httpStatement2;
            DefaultClientWebSocketSession defaultClientWebSocketSession;
            final CompletableDeferred completableDeferredCompletableDeferred$default;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i6 = this.label;
            try {
                try {
                    try {
                        try {
                            if (i6 == 0) {
                                ResultKt.throwOnFailure(obj);
                                HttpStatement httpStatement3 = this.$statement;
                                completableDeferred = this.$sessionDeferred;
                                this.L$0 = httpStatement3;
                                this.L$1 = completableDeferred;
                                this.I$0 = 0;
                                this.I$1 = 0;
                                this.I$2 = 0;
                                this.label = 1;
                                objFetchStreamingResponse = httpStatement3.fetchStreamingResponse(this);
                                if (objFetchStreamingResponse == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                httpStatement = httpStatement3;
                                i = 0;
                                i2 = 0;
                                i3 = 0;
                            } else {
                                if (i6 != 1) {
                                    if (i6 != 2) {
                                        if (i6 == 3) {
                                            i = this.I$2;
                                            i4 = this.I$1;
                                            i5 = this.I$0;
                                            defaultClientWebSocketSession = (DefaultClientWebSocketSession) this.L$2;
                                            httpResponse2 = (HttpResponse) this.L$1;
                                            httpStatement2 = (HttpStatement) this.L$0;
                                            try {
                                                ResultKt.throwOnFailure(obj);
                                                Unit unit = Unit.INSTANCE;
                                                this.L$0 = SpillingKt.nullOutSpilledVariable(httpStatement2);
                                                this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                                                this.L$2 = unit;
                                                this.L$3 = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                                                this.L$4 = null;
                                                this.L$5 = null;
                                                this.I$0 = i5;
                                                this.I$1 = i4;
                                                this.I$2 = i;
                                                this.label = 4;
                                                if (httpStatement2.cleanup(httpResponse2, this) == coroutine_suspended) {
                                                    return coroutine_suspended;
                                                }
                                            } catch (Throwable th) {
                                                th = th;
                                                this.L$0 = SpillingKt.nullOutSpilledVariable(httpStatement2);
                                                this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                                                this.L$2 = th;
                                                this.L$3 = null;
                                                this.L$4 = null;
                                                this.L$5 = null;
                                                this.I$0 = i5;
                                                this.I$1 = i4;
                                                this.I$2 = i;
                                                this.label = 5;
                                                if (httpStatement2.cleanup(httpResponse2, this) == coroutine_suspended) {
                                                    return coroutine_suspended;
                                                }
                                                throw th;
                                            }
                                        } else {
                                            if (i6 != 4) {
                                                if (i6 != 5) {
                                                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                                                }
                                                th = (Throwable) this.L$2;
                                                ResultKt.throwOnFailure(obj);
                                                throw th;
                                            }
                                            ResultKt.throwOnFailure(obj);
                                        }
                                        return Unit.INSTANCE;
                                    }
                                    i = this.I$2;
                                    int i7 = this.I$1;
                                    int i8 = this.I$0;
                                    httpResponse = (HttpResponse) this.L$2;
                                    CompletableDeferred<DefaultClientWebSocketSession> completableDeferred2 = (CompletableDeferred) this.L$1;
                                    HttpStatement httpStatement4 = (HttpStatement) this.L$0;
                                    try {
                                        ResultKt.throwOnFailure(obj);
                                        i4 = i7;
                                        i5 = i8;
                                        httpStatement = httpStatement4;
                                        completableDeferred = completableDeferred2;
                                        objBodyNullable = obj;
                                        try {
                                            if (objBodyNullable != null) {
                                                defaultClientWebSocketSession = (DefaultClientWebSocketSession) objBodyNullable;
                                                completableDeferredCompletableDeferred$default = CompletableDeferredKt.CompletableDeferred$default(null, 1, null);
                                                completableDeferred.complete(defaultClientWebSocketSession);
                                                defaultClientWebSocketSession.getOutgoing().invokeOnClose(new Function1<Throwable, Unit>() { // from class: io.ktor.client.plugins.websocket.BuildersKt$webSocketSession$2$1$1
                                                    @Override // kotlin.jvm.functions.Function1
                                                    public /* bridge */ /* synthetic */ Unit invoke(Throwable th2) {
                                                        invoke2(th2);
                                                        return Unit.INSTANCE;
                                                    }

                                                    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                                                    public final void invoke2(Throwable th2) {
                                                        if (th2 != null) {
                                                            completableDeferredCompletableDeferred$default.completeExceptionally(th2);
                                                        } else {
                                                            completableDeferredCompletableDeferred$default.complete(Unit.INSTANCE);
                                                        }
                                                    }
                                                });
                                                this.L$0 = httpStatement;
                                                this.L$1 = httpResponse;
                                                this.L$2 = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                                                this.L$3 = SpillingKt.nullOutSpilledVariable(this);
                                                this.L$4 = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                                                this.L$5 = SpillingKt.nullOutSpilledVariable(completableDeferredCompletableDeferred$default);
                                                this.I$0 = i5;
                                                this.I$1 = i4;
                                                this.I$2 = i;
                                                this.I$3 = 0;
                                                this.label = 3;
                                                if (completableDeferredCompletableDeferred$default.await(this) == coroutine_suspended) {
                                                    return coroutine_suspended;
                                                }
                                                httpResponse2 = httpResponse;
                                                httpStatement2 = httpStatement;
                                                Unit unit2 = Unit.INSTANCE;
                                                this.L$0 = SpillingKt.nullOutSpilledVariable(httpStatement2);
                                                this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                                                this.L$2 = unit2;
                                                this.L$3 = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                                                this.L$4 = null;
                                                this.L$5 = null;
                                                this.I$0 = i5;
                                                this.I$1 = i4;
                                                this.I$2 = i;
                                                this.label = 4;
                                                if (httpStatement2.cleanup(httpResponse2, this) == coroutine_suspended) {
                                                    return coroutine_suspended;
                                                }
                                                return Unit.INSTANCE;
                                            }
                                            throw new NullPointerException("null cannot be cast to non-null type io.ktor.client.plugins.websocket.DefaultClientWebSocketSession");
                                        } catch (Throwable th2) {
                                            th = th2;
                                            httpResponse2 = httpResponse;
                                            httpStatement2 = httpStatement;
                                            this.L$0 = SpillingKt.nullOutSpilledVariable(httpStatement2);
                                            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                                            this.L$2 = th;
                                            this.L$3 = null;
                                            this.L$4 = null;
                                            this.L$5 = null;
                                            this.I$0 = i5;
                                            this.I$1 = i4;
                                            this.I$2 = i;
                                            this.label = 5;
                                            if (httpStatement2.cleanup(httpResponse2, this) == coroutine_suspended) {
                                                return coroutine_suspended;
                                            }
                                            throw th;
                                        }
                                    } catch (Throwable th3) {
                                        th = th3;
                                        i4 = i7;
                                        i5 = i8;
                                        httpResponse2 = httpResponse;
                                        httpStatement2 = httpStatement4;
                                        this.L$0 = SpillingKt.nullOutSpilledVariable(httpStatement2);
                                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                                        this.L$2 = th;
                                        this.L$3 = null;
                                        this.L$4 = null;
                                        this.L$5 = null;
                                        this.I$0 = i5;
                                        this.I$1 = i4;
                                        this.I$2 = i;
                                        this.label = 5;
                                        if (httpStatement2.cleanup(httpResponse2, this) == coroutine_suspended) {
                                            return coroutine_suspended;
                                        }
                                        throw th;
                                    }
                                }
                                i = this.I$2;
                                int i9 = this.I$1;
                                int i10 = this.I$0;
                                CompletableDeferred<DefaultClientWebSocketSession> completableDeferred3 = (CompletableDeferred) this.L$1;
                                HttpStatement httpStatement5 = (HttpStatement) this.L$0;
                                ResultKt.throwOnFailure(obj);
                                httpStatement = httpStatement5;
                                i3 = i10;
                                objFetchStreamingResponse = obj;
                                i2 = i9;
                                completableDeferred = completableDeferred3;
                            }
                            kTypeTypeOf = Reflection.typeOf(DefaultClientWebSocketSession.class);
                        } catch (Throwable unused) {
                            kTypeTypeOf = null;
                        }
                        HttpClientCall call = httpResponse.getCall();
                        KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(DefaultClientWebSocketSession.class);
                        TypeInfo typeInfo = new TypeInfo(orCreateKotlinClass, kTypeTypeOf);
                        this.L$0 = httpStatement;
                        this.L$1 = completableDeferred;
                        this.L$2 = httpResponse;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(httpResponse);
                        this.L$4 = SpillingKt.nullOutSpilledVariable(this);
                        this.I$0 = i3;
                        this.I$1 = i2;
                        this.I$2 = i;
                        this.I$3 = 0;
                        this.label = 2;
                        objBodyNullable = call.bodyNullable(typeInfo, this);
                        if (objBodyNullable == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        i4 = i2;
                        i5 = i3;
                        if (objBodyNullable != null) {
                            defaultClientWebSocketSession = (DefaultClientWebSocketSession) objBodyNullable;
                            completableDeferredCompletableDeferred$default = CompletableDeferredKt.CompletableDeferred$default(null, 1, null);
                            completableDeferred.complete(defaultClientWebSocketSession);
                            defaultClientWebSocketSession.getOutgoing().invokeOnClose(new Function1<Throwable, Unit>() { // from class: io.ktor.client.plugins.websocket.BuildersKt$webSocketSession$2$1$1
                                @Override // kotlin.jvm.functions.Function1
                                public /* bridge */ /* synthetic */ Unit invoke(Throwable th4) {
                                    invoke2(th4);
                                    return Unit.INSTANCE;
                                }

                                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                                public final void invoke2(Throwable th4) {
                                    if (th4 != null) {
                                        completableDeferredCompletableDeferred$default.completeExceptionally(th4);
                                    } else {
                                        completableDeferredCompletableDeferred$default.complete(Unit.INSTANCE);
                                    }
                                }
                            });
                            this.L$0 = httpStatement;
                            this.L$1 = httpResponse;
                            this.L$2 = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                            this.L$3 = SpillingKt.nullOutSpilledVariable(this);
                            this.L$4 = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                            this.L$5 = SpillingKt.nullOutSpilledVariable(completableDeferredCompletableDeferred$default);
                            this.I$0 = i5;
                            this.I$1 = i4;
                            this.I$2 = i;
                            this.I$3 = 0;
                            this.label = 3;
                            if (completableDeferredCompletableDeferred$default.await(this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            httpResponse2 = httpResponse;
                            httpStatement2 = httpStatement;
                            Unit unit3 = Unit.INSTANCE;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(httpStatement2);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                            this.L$2 = unit3;
                            this.L$3 = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                            this.L$4 = null;
                            this.L$5 = null;
                            this.I$0 = i5;
                            this.I$1 = i4;
                            this.I$2 = i;
                            this.label = 4;
                            if (httpStatement2.cleanup(httpResponse2, this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            return Unit.INSTANCE;
                        }
                        throw new NullPointerException("null cannot be cast to non-null type io.ktor.client.plugins.websocket.DefaultClientWebSocketSession");
                    } catch (Throwable th4) {
                        th = th4;
                        httpResponse2 = httpResponse;
                        i4 = i2;
                        i5 = i3;
                        httpStatement2 = httpStatement;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(httpStatement2);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponse2);
                        this.L$2 = th;
                        this.L$3 = null;
                        this.L$4 = null;
                        this.L$5 = null;
                        this.I$0 = i5;
                        this.I$1 = i4;
                        this.I$2 = i;
                        this.label = 5;
                        if (httpStatement2.cleanup(httpResponse2, this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        throw th;
                    }
                    httpResponse = (HttpResponse) objFetchStreamingResponse;
                } catch (Throwable th5) {
                    this.$sessionDeferred.completeExceptionally(th5);
                }
            } catch (CancellationException e) {
                throw ExceptionUtilsJvmKt.unwrapCancellationException(e);
            }
        }
    }
}
