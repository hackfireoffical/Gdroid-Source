package io.ktor.client.statement;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequest;
import io.ktor.http.HttpMessagePropertiesKt;
import io.ktor.util.reflect.TypeInfo;
import io.ktor.utils.io.charsets.EncodingKt;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import kotlin.ResultKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.text.Charsets;
import kotlinx.io.Source;

/* JADX INFO: compiled from: HttpResponse.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class HttpResponseKt {

    /* JADX INFO: renamed from: io.ktor.client.statement.HttpResponseKt$bodyAsText$1, reason: invalid class name */
    /* JADX INFO: compiled from: HttpResponse.kt */
    @DebugMetadata(c = "io.ktor.client.statement.HttpResponseKt", f = "HttpResponse.kt", l = {147}, m = "bodyAsText", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        public int I$0;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return HttpResponseKt.bodyAsText(null, null, this);
        }
    }

    public static final HttpRequest getRequest(HttpResponse httpResponse) {
        Intrinsics.checkNotNullParameter(httpResponse, "<this>");
        return httpResponse.getCall().getRequest();
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object bodyAsText(HttpResponse httpResponse, Charset charset, Continuation<? super String> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        KType kTypeTypeOf;
        CharsetDecoder charsetDecoder;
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
        Object objBodyNullable = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = anonymousClass1.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objBodyNullable);
            Charset charset2 = HttpMessagePropertiesKt.charset(httpResponse);
            if (charset2 == null) {
                charset2 = charset;
            }
            CharsetDecoder charsetDecoderNewDecoder = charset2.newDecoder();
            HttpClientCall call = httpResponse.getCall();
            KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(Source.class);
            try {
                kTypeTypeOf = Reflection.typeOf(Source.class);
            } catch (Throwable unused) {
                kTypeTypeOf = null;
            }
            TypeInfo typeInfo = new TypeInfo(orCreateKotlinClass, kTypeTypeOf);
            anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(httpResponse);
            anonymousClass1.L$1 = SpillingKt.nullOutSpilledVariable(charset);
            anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(charset2);
            anonymousClass1.L$3 = charsetDecoderNewDecoder;
            anonymousClass1.L$4 = SpillingKt.nullOutSpilledVariable(httpResponse);
            anonymousClass1.I$0 = 0;
            anonymousClass1.label = 1;
            objBodyNullable = call.bodyNullable(typeInfo, anonymousClass1);
            if (objBodyNullable == coroutine_suspended) {
                return coroutine_suspended;
            }
            charsetDecoder = charsetDecoderNewDecoder;
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            charsetDecoder = (CharsetDecoder) anonymousClass1.L$3;
            ResultKt.throwOnFailure(objBodyNullable);
        }
        if (objBodyNullable != null) {
            Intrinsics.checkNotNull(charsetDecoder);
            return EncodingKt.decode$default(charsetDecoder, (Source) objBodyNullable, 0, 2, null);
        }
        throw new NullPointerException("null cannot be cast to non-null type kotlinx.io.Source");
    }

    public static /* synthetic */ Object bodyAsText$default(HttpResponse httpResponse, Charset charset, Continuation continuation, int i, Object obj) {
        if ((i & 1) != 0) {
            charset = Charsets.UTF_8;
        }
        return bodyAsText(httpResponse, charset, continuation);
    }
}
