package io.ktor.http.cio;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import io.ktor.http.ContentType;
import io.ktor.http.cio.internals.CharArrayBuilder;
import io.ktor.http.cio.internals.CharsKt;
import io.ktor.http.cio.internals.UnsupportedMediaTypeExceptionCIO;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteReadChannelOperationsKt;
import io.ktor.utils.io.ByteWriteChannel;
import io.ktor.utils.io.core.StringsKt;
import java.io.EOFException;
import java.io.IOException;
import kotlin.KotlinNothingValueException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt___ArraysJvmKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref$IntRef;
import kotlin.text.CharsKt__CharJVMKt;
import kotlin.text.StringsKt__StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.channels.ProduceKt;
import kotlinx.coroutines.channels.ProducerScope;
import kotlinx.coroutines.channels.ReceiveChannel;
import kotlinx.io.bytestring.ByteString;
import kotlinx.io.bytestring.ByteStringKt;
import org.bouncycastle.math.Primes;

/* JADX INFO: compiled from: Multipart.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class MultipartKt {
    public static final ByteString CrLf = new ByteString(StringsKt.toByteArray$default("\r\n", null, 1, null), 0, 0, 6, null);
    public static final ByteString PrefixString = ByteStringKt.ByteString(45, 45);

    /* JADX INFO: renamed from: io.ktor.http.cio.MultipartKt$parsePartBodyImpl$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Multipart.kt */
    @DebugMetadata(c = "io.ktor.http.cio.MultipartKt", f = "Multipart.kt", l = {132, 133, 133, 136}, m = "parsePartBodyImpl", v = 1)
    public static final class C00461 extends ContinuationImpl {
        public long J$0;
        public long J$1;
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public int label;
        public /* synthetic */ Object result;

        public C00461(Continuation<? super C00461> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return MultipartKt.parsePartBodyImpl(null, null, null, null, 0L, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.http.cio.MultipartKt$parsePartHeadersImpl$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Multipart.kt */
    @DebugMetadata(c = "io.ktor.http.cio.MultipartKt", f = "Multipart.kt", l = {113}, m = "parsePartHeadersImpl", v = 1)
    public static final class C00471 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00471(Continuation<? super C00471> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return MultipartKt.parsePartHeadersImpl(null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.http.cio.MultipartKt$skipIfFoundReadCount$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: Multipart.kt */
    @DebugMetadata(c = "io.ktor.http.cio.MultipartKt", f = "Multipart.kt", l = {143}, m = "skipIfFoundReadCount", v = 1)
    public static final class C00481 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public int label;
        public /* synthetic */ Object result;

        public C00481(Continuation<? super C00481> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return MultipartKt.skipIfFoundReadCount(null, null, this);
        }
    }

    public static final Object parsePreambleImpl(ByteString byteString, ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, long j, Continuation<? super Long> continuation) {
        return ByteReadChannelOperationsKt.readUntil(byteReadChannel, byteString, byteWriteChannel, j, true, continuation);
    }

    /* JADX WARN: Code duplicated, block: B:8:0x0014  */
    public static final Object parsePartHeadersImpl(ByteReadChannel byteReadChannel, Continuation<? super HttpHeadersMap> continuation) throws Throwable {
        C00471 c00471;
        Throwable th;
        CharArrayBuilder charArrayBuilder;
        if (continuation instanceof C00471) {
            c00471 = (C00471) continuation;
            int i = c00471.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00471.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00471 = new C00471(continuation);
            }
        } else {
            c00471 = new C00471(continuation);
        }
        C00471 c00472 = c00471;
        Object obj = c00472.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00472.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(obj);
            CharArrayBuilder charArrayBuilder2 = new CharArrayBuilder(null, 1, null);
            try {
                c00472.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                c00472.L$1 = charArrayBuilder2;
                c00472.label = 1;
                Object headers$default = HttpParserKt.parseHeaders$default(byteReadChannel, charArrayBuilder2, null, c00472, 4, null);
                if (headers$default == coroutine_suspended) {
                    return coroutine_suspended;
                }
                obj = headers$default;
                charArrayBuilder = charArrayBuilder2;
            } catch (Throwable th2) {
                th = th2;
                charArrayBuilder = charArrayBuilder2;
                charArrayBuilder.release();
                throw th;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            charArrayBuilder = (CharArrayBuilder) c00472.L$1;
            try {
                ResultKt.throwOnFailure(obj);
            } catch (Throwable th3) {
                th = th3;
                charArrayBuilder.release();
                throw th;
            }
        }
        HttpHeadersMap httpHeadersMap = (HttpHeadersMap) obj;
        if (httpHeadersMap != null) {
            return httpHeadersMap;
        }
        throw new EOFException("Failed to parse multipart headers: unexpected end of stream");
    }

    /* JADX WARN: Code duplicated, block: B:41:0x0164 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:42:0x0165  */
    /* JADX WARN: Code duplicated, block: B:46:0x019c A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:8:0x001c  */
    public static final Object parsePartBodyImpl(ByteString byteString, ByteReadChannel byteReadChannel, ByteWriteChannel byteWriteChannel, HttpHeadersMap httpHeadersMap, long j, Continuation<? super Long> continuation) throws Throwable {
        C00461 c00461;
        HttpHeadersMap httpHeadersMap2;
        Long lBoxLong;
        ByteString byteString2;
        Object objCopyTo;
        ByteWriteChannel byteWriteChannel2;
        ByteString byteString3;
        ByteReadChannel byteReadChannel2;
        ByteWriteChannel byteWriteChannel3;
        long jLongValue;
        long jLongValue2;
        Object objSkipIfFoundReadCount;
        ByteString byteString4;
        long j2;
        long j3;
        HttpHeadersMap httpHeadersMap3;
        ByteReadChannel byteReadChannel3 = byteReadChannel;
        long j4 = j;
        if (continuation instanceof C00461) {
            c00461 = (C00461) continuation;
            int i = c00461.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00461.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00461 = new C00461(continuation);
            }
        } else {
            c00461 = new C00461(continuation);
        }
        C00461 c00462 = c00461;
        Object until = c00462.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00462.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(until);
            httpHeadersMap2 = httpHeadersMap;
            CharSequence charSequence = httpHeadersMap2.get("Content-Length");
            lBoxLong = charSequence != null ? Boxing.boxLong(CharsKt.parseDecLong(charSequence)) : null;
            if (lBoxLong == null) {
                c00462.L$0 = SpillingKt.nullOutSpilledVariable(byteString);
                c00462.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
                c00462.L$2 = byteWriteChannel;
                c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap);
                c00462.L$4 = SpillingKt.nullOutSpilledVariable(lBoxLong);
                c00462.J$0 = j4;
                c00462.label = 1;
                until = ByteReadChannelOperationsKt.readUntil(byteReadChannel, byteString, byteWriteChannel, j, true, c00462);
                if (until == coroutine_suspended) {
                    return coroutine_suspended;
                }
                byteString3 = byteString;
                byteReadChannel2 = byteReadChannel3;
                byteWriteChannel3 = byteWriteChannel;
                jLongValue = ((Number) until).longValue();
                c00462.L$0 = SpillingKt.nullOutSpilledVariable(byteString3);
                c00462.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
                c00462.L$2 = SpillingKt.nullOutSpilledVariable(byteWriteChannel3);
                c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap2);
                c00462.L$4 = null;
                c00462.J$0 = j4;
                c00462.J$1 = jLongValue;
                c00462.label = 4;
                if (byteWriteChannel3.flush(c00462) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                long jLongValue3 = lBoxLong.longValue();
                if (0 > jLongValue3 || jLongValue3 > j4) {
                    throwLimitExceeded(lBoxLong.longValue(), j4);
                    throw new KotlinNothingValueException();
                }
                long jLongValue4 = lBoxLong.longValue();
                byteString2 = byteString;
                c00462.L$0 = byteString2;
                c00462.L$1 = byteReadChannel3;
                c00462.L$2 = byteWriteChannel;
                c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap);
                c00462.L$4 = SpillingKt.nullOutSpilledVariable(lBoxLong);
                c00462.J$0 = j4;
                c00462.label = 2;
                objCopyTo = ByteReadChannelOperationsKt.copyTo(byteReadChannel3, byteWriteChannel, jLongValue4, c00462);
                if (objCopyTo == coroutine_suspended) {
                    return coroutine_suspended;
                }
                byteWriteChannel2 = byteWriteChannel;
                jLongValue2 = ((Number) objCopyTo).longValue();
                c00462.L$0 = SpillingKt.nullOutSpilledVariable(byteString2);
                c00462.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
                c00462.L$2 = byteWriteChannel2;
                c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap2);
                c00462.L$4 = SpillingKt.nullOutSpilledVariable(lBoxLong);
                c00462.J$0 = j4;
                c00462.J$1 = jLongValue2;
                c00462.label = 3;
                objSkipIfFoundReadCount = skipIfFoundReadCount(byteReadChannel3, byteString2, c00462);
                if (objSkipIfFoundReadCount == coroutine_suspended) {
                    return coroutine_suspended;
                }
                byteString4 = byteString2;
                until = objSkipIfFoundReadCount;
                j2 = jLongValue2;
                j3 = j4;
                httpHeadersMap3 = httpHeadersMap2;
                jLongValue = j2 + ((Number) until).longValue();
                j4 = j3;
                httpHeadersMap2 = httpHeadersMap3;
                byteWriteChannel3 = byteWriteChannel2;
                byteReadChannel2 = byteReadChannel3;
                byteString3 = byteString4;
                c00462.L$0 = SpillingKt.nullOutSpilledVariable(byteString3);
                c00462.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
                c00462.L$2 = SpillingKt.nullOutSpilledVariable(byteWriteChannel3);
                c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap2);
                c00462.L$4 = null;
                c00462.J$0 = j4;
                c00462.J$1 = jLongValue;
                c00462.label = 4;
                if (byteWriteChannel3.flush(c00462) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            }
        } else if (i2 == 1) {
            long j5 = c00462.J$0;
            HttpHeadersMap httpHeadersMap4 = (HttpHeadersMap) c00462.L$3;
            byteWriteChannel3 = (ByteWriteChannel) c00462.L$2;
            byteReadChannel2 = (ByteReadChannel) c00462.L$1;
            byteString3 = (ByteString) c00462.L$0;
            ResultKt.throwOnFailure(until);
            j4 = j5;
            httpHeadersMap2 = httpHeadersMap4;
            jLongValue = ((Number) until).longValue();
            c00462.L$0 = SpillingKt.nullOutSpilledVariable(byteString3);
            c00462.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
            c00462.L$2 = SpillingKt.nullOutSpilledVariable(byteWriteChannel3);
            c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap2);
            c00462.L$4 = null;
            c00462.J$0 = j4;
            c00462.J$1 = jLongValue;
            c00462.label = 4;
            if (byteWriteChannel3.flush(c00462) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else if (i2 == 2) {
            long j6 = c00462.J$0;
            lBoxLong = (Long) c00462.L$4;
            HttpHeadersMap httpHeadersMap5 = (HttpHeadersMap) c00462.L$3;
            byteWriteChannel2 = (ByteWriteChannel) c00462.L$2;
            byteReadChannel3 = (ByteReadChannel) c00462.L$1;
            ByteString byteString5 = (ByteString) c00462.L$0;
            ResultKt.throwOnFailure(until);
            j4 = j6;
            httpHeadersMap2 = httpHeadersMap5;
            objCopyTo = until;
            byteString2 = byteString5;
            jLongValue2 = ((Number) objCopyTo).longValue();
            c00462.L$0 = SpillingKt.nullOutSpilledVariable(byteString2);
            c00462.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel3);
            c00462.L$2 = byteWriteChannel2;
            c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap2);
            c00462.L$4 = SpillingKt.nullOutSpilledVariable(lBoxLong);
            c00462.J$0 = j4;
            c00462.J$1 = jLongValue2;
            c00462.label = 3;
            objSkipIfFoundReadCount = skipIfFoundReadCount(byteReadChannel3, byteString2, c00462);
            if (objSkipIfFoundReadCount == coroutine_suspended) {
                return coroutine_suspended;
            }
            byteString4 = byteString2;
            until = objSkipIfFoundReadCount;
            j2 = jLongValue2;
            j3 = j4;
            httpHeadersMap3 = httpHeadersMap2;
            jLongValue = j2 + ((Number) until).longValue();
            j4 = j3;
            httpHeadersMap2 = httpHeadersMap3;
            byteWriteChannel3 = byteWriteChannel2;
            byteReadChannel2 = byteReadChannel3;
            byteString3 = byteString4;
            c00462.L$0 = SpillingKt.nullOutSpilledVariable(byteString3);
            c00462.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
            c00462.L$2 = SpillingKt.nullOutSpilledVariable(byteWriteChannel3);
            c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap2);
            c00462.L$4 = null;
            c00462.J$0 = j4;
            c00462.J$1 = jLongValue;
            c00462.label = 4;
            if (byteWriteChannel3.flush(c00462) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else if (i2 == 3) {
            j2 = c00462.J$1;
            j3 = c00462.J$0;
            httpHeadersMap3 = (HttpHeadersMap) c00462.L$3;
            byteWriteChannel2 = (ByteWriteChannel) c00462.L$2;
            byteReadChannel3 = (ByteReadChannel) c00462.L$1;
            byteString4 = (ByteString) c00462.L$0;
            ResultKt.throwOnFailure(until);
            jLongValue = j2 + ((Number) until).longValue();
            j4 = j3;
            httpHeadersMap2 = httpHeadersMap3;
            byteWriteChannel3 = byteWriteChannel2;
            byteReadChannel2 = byteReadChannel3;
            byteString3 = byteString4;
            c00462.L$0 = SpillingKt.nullOutSpilledVariable(byteString3);
            c00462.L$1 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
            c00462.L$2 = SpillingKt.nullOutSpilledVariable(byteWriteChannel3);
            c00462.L$3 = SpillingKt.nullOutSpilledVariable(httpHeadersMap2);
            c00462.L$4 = null;
            c00462.J$0 = j4;
            c00462.J$1 = jLongValue;
            c00462.label = 4;
            if (byteWriteChannel3.flush(c00462) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 4) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            jLongValue = c00462.J$1;
            ResultKt.throwOnFailure(until);
        }
        return Boxing.boxLong(jLongValue);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object skipIfFoundReadCount(ByteReadChannel byteReadChannel, ByteString byteString, Continuation<? super Long> continuation) throws Throwable {
        C00481 c00481;
        if (continuation instanceof C00481) {
            c00481 = (C00481) continuation;
            int i = c00481.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00481.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00481 = new C00481(continuation);
            }
        } else {
            c00481 = new C00481(continuation);
        }
        Object objSkipIfFound = c00481.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00481.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objSkipIfFound);
            c00481.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel);
            c00481.L$1 = byteString;
            c00481.label = 1;
            objSkipIfFound = ByteReadChannelOperationsKt.skipIfFound(byteReadChannel, byteString, c00481);
            if (objSkipIfFound == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            byteString = (ByteString) c00481.L$1;
            ResultKt.throwOnFailure(objSkipIfFound);
        }
        return Boxing.boxLong(((Boolean) objSkipIfFound).booleanValue() ? byteString.getSize() : 0L);
    }

    public static final ReceiveChannel<MultipartEvent> parseMultipart(CoroutineScope coroutineScope, ByteReadChannel input, CharSequence contentType, Long l, long j) throws UnsupportedMediaTypeExceptionCIO {
        Intrinsics.checkNotNullParameter(coroutineScope, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        Intrinsics.checkNotNullParameter(contentType, "contentType");
        if (!ContentType.MultiPart.INSTANCE.contains(contentType)) {
            throw new UnsupportedMediaTypeExceptionCIO("Failed to parse multipart: Content-Type should be multipart/* but it is " + ((Object) contentType));
        }
        return parseMultipart(coroutineScope, new ByteString(parseBoundaryInternal(contentType), 0, 0, 6, null), input, l, j);
    }

    /* JADX INFO: renamed from: io.ktor.http.cio.MultipartKt$parseMultipart$1, reason: invalid class name */
    /* JADX INFO: compiled from: Multipart.kt */
    @DebugMetadata(c = "io.ktor.http.cio.MultipartKt$parseMultipart$1", f = "Multipart.kt", l = {208, Primes.SMALL_FACTOR_LIMIT, 214, 215, 218, 225, 229, 236, 248, 249, 256, 256, 259, 261}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass1 extends SuspendLambda implements Function2<ProducerScope<? super MultipartEvent>, Continuation<? super Unit>, Object> {
        public final /* synthetic */ ByteString $boundaryPrefixed;
        public final /* synthetic */ ByteReadChannel $input;
        public final /* synthetic */ long $maxPartSize;
        public final /* synthetic */ Long $totalLength;
        public long J$0;
        public long J$1;
        public long J$2;
        public /* synthetic */ Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public Object L$4;
        public Object L$5;
        public Object L$6;
        public Object L$7;
        public int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass1(ByteReadChannel byteReadChannel, ByteString byteString, long j, Long l, Continuation<? super AnonymousClass1> continuation) {
            super(2, continuation);
            this.$input = byteReadChannel;
            this.$boundaryPrefixed = byteString;
            this.$maxPartSize = j;
            this.$totalLength = l;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            AnonymousClass1 anonymousClass1 = new AnonymousClass1(this.$input, this.$boundaryPrefixed, this.$maxPartSize, this.$totalLength, continuation);
            anonymousClass1.L$0 = obj;
            return anonymousClass1;
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(ProducerScope<? super MultipartEvent> producerScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) create(producerScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code duplicated, block: B:41:0x01dd A[PHI: r3 r4 r5 r10 r13
          0x01dd: PHI (r3v28 kotlinx.io.Source) = (r3v3 kotlinx.io.Source), (r3v6 kotlinx.io.Source), (r3v24 kotlinx.io.Source), (r3v29 kotlinx.io.Source) binds: [B:35:0x01bd, B:40:0x01dc, B:56:0x024a, B:73:0x02f1] A[DONT_GENERATE, DONT_INLINE]
          0x01dd: PHI (r4v33 kotlinx.io.bytestring.ByteString) = 
          (r4v3 kotlinx.io.bytestring.ByteString)
          (r4v7 kotlinx.io.bytestring.ByteString)
          (r4v29 kotlinx.io.bytestring.ByteString)
          (r4v34 kotlinx.io.bytestring.ByteString)
         binds: [B:35:0x01bd, B:40:0x01dc, B:56:0x024a, B:73:0x02f1] A[DONT_GENERATE, DONT_INLINE]
          0x01dd: PHI (r5v31 io.ktor.utils.io.CountedByteReadChannel) = 
          (r5v3 io.ktor.utils.io.CountedByteReadChannel)
          (r5v5 io.ktor.utils.io.CountedByteReadChannel)
          (r5v27 io.ktor.utils.io.CountedByteReadChannel)
          (r5v33 io.ktor.utils.io.CountedByteReadChannel)
         binds: [B:35:0x01bd, B:40:0x01dc, B:56:0x024a, B:73:0x02f1] A[DONT_GENERATE, DONT_INLINE]
          0x01dd: PHI (r10v15 long) = (r10v1 long), (r10v3 long), (r10v13 long), (r10v17 long) binds: [B:35:0x01bd, B:40:0x01dc, B:56:0x024a, B:73:0x02f1] A[DONT_GENERATE, DONT_INLINE]
          0x01dd: PHI (r13v4 int) = (r13v0 int), (r13v0 int), (r13v1 int), (r13v5 int) binds: [B:35:0x01bd, B:40:0x01dc, B:56:0x024a, B:73:0x02f1] A[DONT_GENERATE, DONT_INLINE]] */
        /* JADX WARN: Code duplicated, block: B:43:0x01e3  */
        /* JADX WARN: Code duplicated, block: B:45:0x0206 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:48:0x020f  */
        /* JADX WARN: Code duplicated, block: B:50:0x022a A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:51:0x022b  */
        /* JADX WARN: Code duplicated, block: B:54:0x0243 A[RETURN] */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:56:0x024a -> B:41:0x01dd). Please report as a decompilation issue!!! */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:71:0x02e6 -> B:122:0x02ee). Please report as a decompilation issue!!! */
        /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
            jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
            	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
            	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
            	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
            */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final java.lang.Object invokeSuspend(java.lang.Object r26) {
            /*
                Method dump skipped, instruction units count: 1138
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: io.ktor.http.cio.MultipartKt.AnonymousClass1.invokeSuspend(java.lang.Object):java.lang.Object");
        }
    }

    public static final ReceiveChannel<MultipartEvent> parseMultipart(CoroutineScope coroutineScope, ByteString byteString, ByteReadChannel byteReadChannel, Long l, long j) {
        return ProduceKt.produce$default(coroutineScope, null, 0, new AnonymousClass1(byteReadChannel, byteString, j, l, null), 3, null);
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0023  */
    /* JADX WARN: Code duplicated, block: B:20:0x002e  */
    /* JADX WARN: Code duplicated, block: B:25:0x0038  */
    public static final int findBoundary(CharSequence charSequence) {
        int length = charSequence.length();
        char c = 0;
        int i = 0;
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = charSequence.charAt(i2);
            if (c != 0) {
                if (c != 1) {
                    if (c != 2) {
                        if (c != 3) {
                            if (c == 4) {
                                c = 3;
                            }
                        } else if (cCharAt == '\"') {
                            i = 0;
                            c = 1;
                        } else if (cCharAt == '\\') {
                            c = 4;
                        }
                    } else if (cCharAt == '\"') {
                        c = 3;
                    } else if (cCharAt == ',') {
                        c = 0;
                    } else if (cCharAt == ';') {
                        i = 0;
                        c = 1;
                    }
                } else if (cCharAt == '=') {
                    c = 2;
                } else if (cCharAt == ';') {
                    i = 0;
                } else if (cCharAt == ',') {
                    c = 0;
                } else if (cCharAt == ' ') {
                    continue;
                } else {
                    if (i == 0 && StringsKt__StringsKt.startsWith(charSequence, (CharSequence) "boundary=", i2, true)) {
                        return i2;
                    }
                    i++;
                }
            } else if (cCharAt == ';') {
                i = 0;
                c = 1;
            }
        }
        return -1;
    }

    public static final byte[] parseBoundaryInternal(CharSequence contentType) throws IOException {
        Intrinsics.checkNotNullParameter(contentType, "contentType");
        int iFindBoundary = findBoundary(contentType);
        if (iFindBoundary == -1) {
            throw new IOException("Failed to parse multipart: Content-Type's boundary parameter is missing");
        }
        byte[] bArr = new byte[74];
        Ref$IntRef ref$IntRef = new Ref$IntRef();
        parseBoundaryInternal$put(ref$IntRef, bArr, (byte) 13);
        parseBoundaryInternal$put(ref$IntRef, bArr, (byte) 10);
        parseBoundaryInternal$put(ref$IntRef, bArr, (byte) 45);
        parseBoundaryInternal$put(ref$IntRef, bArr, (byte) 45);
        int length = contentType.length();
        char c = 0;
        for (int i = iFindBoundary + 9; i < length; i++) {
            char cCharAt = contentType.charAt(i);
            int i2 = cCharAt & 65535;
            if ((65535 & cCharAt) > 127) {
                StringBuilder sb = new StringBuilder();
                sb.append("Failed to parse multipart: wrong boundary byte 0x");
                String string = Integer.toString(i2, CharsKt__CharJVMKt.checkRadix(16));
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                sb.append(string);
                sb.append(" - should be 7bit character");
                throw new IOException(sb.toString());
            }
            if (c != 0) {
                if (c == 1) {
                    if (cCharAt == ' ' || cCharAt == ',' || cCharAt == ';') {
                        break;
                    }
                    parseBoundaryInternal$put(ref$IntRef, bArr, (byte) i2);
                } else if (c == 2) {
                    if (cCharAt == '\"') {
                        break;
                    }
                    if (cCharAt != '\\') {
                        parseBoundaryInternal$put(ref$IntRef, bArr, (byte) i2);
                    } else {
                        c = 3;
                    }
                } else if (c == 3) {
                    parseBoundaryInternal$put(ref$IntRef, bArr, (byte) i2);
                    c = 2;
                }
            } else if (cCharAt == ' ') {
                continue;
            } else if (cCharAt == '\"') {
                c = 2;
            } else {
                if (cCharAt == ',' || cCharAt == ';') {
                    break;
                }
                parseBoundaryInternal$put(ref$IntRef, bArr, (byte) i2);
                c = 1;
            }
        }
        int i3 = ref$IntRef.element;
        if (i3 == 4) {
            throw new IOException("Empty multipart boundary is not allowed");
        }
        return ArraysKt___ArraysJvmKt.copyOfRange(bArr, 0, i3);
    }

    public static final void parseBoundaryInternal$put(Ref$IntRef ref$IntRef, byte[] bArr, byte b) throws IOException {
        int i = ref$IntRef.element;
        if (i >= bArr.length) {
            throw new IOException("Failed to parse multipart: boundary shouldn't be longer than 70 characters");
        }
        ref$IntRef.element = i + 1;
        bArr[i] = b;
    }

    public static final Void throwLimitExceeded(long j, long j2) throws IOException {
        throw new IOException("Multipart content length exceeds limit " + j + " > " + j2 + "; limit is defined using 'formFieldLimit' argument");
    }
}
