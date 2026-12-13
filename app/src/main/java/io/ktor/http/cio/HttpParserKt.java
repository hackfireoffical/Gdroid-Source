package io.ktor.http.cio;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverLogin;
import io.ktor.http.cio.internals.AsciiCharTree;
import io.ktor.http.cio.internals.CharArrayBuilder;
import io.ktor.http.cio.internals.MutableRange;
import io.ktor.http.cio.internals.TokenizerKt;
import io.ktor.utils.io.ByteReadChannel;
import io.ktor.utils.io.ByteReadChannelOperationsKt;
import io.ktor.utils.io.LineEndingMode;
import java.util.Set;
import kotlin.KotlinNothingValueException;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt__CollectionsKt;
import kotlin.collections.CollectionsKt___CollectionsKt;
import kotlin.collections.SetsKt__SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt__StringsKt;

/* JADX INFO: compiled from: HttpParser.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class HttpParserKt {
    public static final Set<Character> hostForbiddenSymbols = SetsKt__SetsKt.setOf((Object[]) new Character[]{'/', '?', '#', '@'});
    public static final int httpLineEndings;
    public static final AsciiCharTree<String> versions;

    /* JADX INFO: renamed from: io.ktor.http.cio.HttpParserKt$parseHeaders$2, reason: invalid class name */
    /* JADX INFO: compiled from: HttpParser.kt */
    @DebugMetadata(c = "io.ktor.http.cio.HttpParserKt", f = "HttpParser.kt", l = {122}, m = "parseHeaders", v = 1)
    public static final class AnonymousClass2 extends ContinuationImpl {
        public Object L$0;
        public Object L$1;
        public Object L$2;
        public Object L$3;
        public int label;
        public /* synthetic */ Object result;

        public AnonymousClass2(Continuation<? super AnonymousClass2> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return HttpParserKt.parseHeaders(null, null, null, this);
        }
    }

    /* JADX INFO: renamed from: io.ktor.http.cio.HttpParserKt$parseResponse$1, reason: invalid class name */
    /* JADX INFO: compiled from: HttpParser.kt */
    @DebugMetadata(c = "io.ktor.http.cio.HttpParserKt", f = "HttpParser.kt", l = {81, SteammessagesClientserverLogin.CMsgClientLogon.SONY_PSN_TICKET_FIELD_NUMBER}, m = "parseResponse", v = 1)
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
            return HttpParserKt.parseResponse(null, this);
        }
    }

    public static final boolean parseVersion$lambda$1(char c, int i) {
        return c == ' ';
    }

    public static final boolean statusOutOfRange(int i) {
        return i < 100 || i > 999;
    }

    static {
        LineEndingMode.Companion companion = LineEndingMode.Companion;
        httpLineEndings = LineEndingMode.m8320plus1TerO4(companion.m8324getCRLFf0jXZW8(), companion.m8325getLFf0jXZW8());
        versions = AsciiCharTree.Companion.build(CollectionsKt__CollectionsKt.listOf((Object[]) new String[]{"HTTP/1.0", "HTTP/1.1"}));
    }

    public static final int getHttpLineEndings() {
        return httpLineEndings;
    }

    /* JADX WARN: Code duplicated, block: B:38:0x00e0 A[Catch: all -> 0x0047, TryCatch #2 {all -> 0x0047, blocks: (B:13:0x003f, B:36:0x00dc, B:38:0x00e0, B:40:0x00e8), top: B:50:0x003f }] */
    /* JADX WARN: Code duplicated, block: B:39:0x00e7  */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public static final Object parseResponse(ByteReadChannel byteReadChannel, Continuation<? super Response> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        CharArrayBuilder charArrayBuilder;
        ByteReadChannel byteReadChannel2;
        MutableRange mutableRange;
        CharArrayBuilder charArrayBuilder2;
        CharSequence charSequence;
        int i;
        CharSequence charSequence2;
        HttpHeadersMap httpHeadersMap;
        HttpHeadersMap httpHeadersMap2;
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
            CharArrayBuilder charArrayBuilder3 = new CharArrayBuilder(null, 1, null);
            MutableRange mutableRange2 = new MutableRange(0, 0);
            try {
                int i4 = httpLineEndings;
                anonymousClass1.L$0 = byteReadChannel;
                anonymousClass1.L$1 = charArrayBuilder3;
                anonymousClass1.L$2 = mutableRange2;
                anonymousClass1.label = 1;
                Object objM8313readUTF8LineToRRvyBJ8 = ByteReadChannelOperationsKt.m8313readUTF8LineToRRvyBJ8(byteReadChannel, charArrayBuilder3, Enums.EProtoAppType.k_EAppTypeMusicAlbum_VALUE, i4, anonymousClass1);
                if (objM8313readUTF8LineToRRvyBJ8 == coroutine_suspended) {
                    return coroutine_suspended;
                }
                byteReadChannel2 = byteReadChannel;
                mutableRange = mutableRange2;
                charArrayBuilder2 = charArrayBuilder3;
                obj = objM8313readUTF8LineToRRvyBJ8;
            } catch (Throwable th) {
                th = th;
                charArrayBuilder = charArrayBuilder3;
                charArrayBuilder.release();
                throw th;
            }
        } else {
            if (i3 != 1) {
                if (i3 != 2) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                int i5 = anonymousClass1.I$0;
                CharSequence charSequence3 = (CharSequence) anonymousClass1.L$4;
                CharSequence charSequence4 = (CharSequence) anonymousClass1.L$3;
                charArrayBuilder = (CharArrayBuilder) anonymousClass1.L$1;
                try {
                    ResultKt.throwOnFailure(obj);
                    i = i5;
                    charSequence2 = charSequence3;
                    charSequence = charSequence4;
                    httpHeadersMap = (HttpHeadersMap) obj;
                    if (httpHeadersMap == null) {
                        httpHeadersMap2 = new HttpHeadersMap(charArrayBuilder);
                    } else {
                        httpHeadersMap2 = httpHeadersMap;
                    }
                    return new Response(charSequence, i, charSequence2, httpHeadersMap2, charArrayBuilder);
                } catch (Throwable th2) {
                    th = th2;
                    charArrayBuilder.release();
                    throw th;
                }
            }
            mutableRange = (MutableRange) anonymousClass1.L$2;
            charArrayBuilder2 = (CharArrayBuilder) anonymousClass1.L$1;
            byteReadChannel2 = (ByteReadChannel) anonymousClass1.L$0;
            try {
                ResultKt.throwOnFailure(obj);
            } catch (Throwable th3) {
                th = th3;
                charArrayBuilder = charArrayBuilder2;
                charArrayBuilder.release();
                throw th;
            }
        }
        if (!((Boolean) obj).booleanValue()) {
            return null;
        }
        mutableRange.setEnd(charArrayBuilder2.length());
        CharSequence version = parseVersion(charArrayBuilder2, mutableRange);
        int statusCode = parseStatusCode(charArrayBuilder2, mutableRange);
        TokenizerKt.skipSpaces(charArrayBuilder2, mutableRange);
        CharSequence charSequenceSubSequence = charArrayBuilder2.subSequence(mutableRange.getStart(), mutableRange.getEnd());
        mutableRange.setStart(mutableRange.getEnd());
        anonymousClass1.L$0 = SpillingKt.nullOutSpilledVariable(byteReadChannel2);
        anonymousClass1.L$1 = charArrayBuilder2;
        anonymousClass1.L$2 = SpillingKt.nullOutSpilledVariable(mutableRange);
        anonymousClass1.L$3 = version;
        anonymousClass1.L$4 = charSequenceSubSequence;
        anonymousClass1.I$0 = statusCode;
        anonymousClass1.label = 2;
        Object headers = parseHeaders(byteReadChannel2, charArrayBuilder2, mutableRange, anonymousClass1);
        if (headers == coroutine_suspended) {
            return coroutine_suspended;
        }
        charSequence = version;
        charArrayBuilder = charArrayBuilder2;
        i = statusCode;
        charSequence2 = charSequenceSubSequence;
        obj = headers;
        httpHeadersMap = (HttpHeadersMap) obj;
        if (httpHeadersMap == null) {
            httpHeadersMap2 = new HttpHeadersMap(charArrayBuilder);
        } else {
            httpHeadersMap2 = httpHeadersMap;
        }
        return new Response(charSequence, i, charSequence2, httpHeadersMap2, charArrayBuilder);
    }

    /* JADX WARN: Code duplicated, block: B:21:0x0067 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:22:0x0068  */
    /* JADX WARN: Code duplicated, block: B:25:0x0074 A[Catch: all -> 0x0079, TryCatch #2 {all -> 0x0079, blocks: (B:23:0x006c, B:25:0x0074, B:29:0x007c, B:32:0x0090, B:33:0x00b0, B:34:0x00b7, B:35:0x00b8, B:37:0x00c4), top: B:47:0x006c }] */
    /* JADX WARN: Code duplicated, block: B:29:0x007c A[Catch: all -> 0x0079, TryCatch #2 {all -> 0x0079, blocks: (B:23:0x006c, B:25:0x0074, B:29:0x007c, B:32:0x0090, B:33:0x00b0, B:34:0x00b7, B:35:0x00b8, B:37:0x00c4), top: B:47:0x006c }] */
    /* JADX WARN: Code duplicated, block: B:31:0x008e A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:32:0x0090 A[Catch: all -> 0x0079, TryCatch #2 {all -> 0x0079, blocks: (B:23:0x006c, B:25:0x0074, B:29:0x007c, B:32:0x0090, B:33:0x00b0, B:34:0x00b7, B:35:0x00b8, B:37:0x00c4), top: B:47:0x006c }] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:22:0x0068 -> B:47:0x006c). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    public static final java.lang.Object parseHeaders(io.ktor.utils.io.ByteReadChannel r11, io.ktor.http.cio.internals.CharArrayBuilder r12, io.ktor.http.cio.internals.MutableRange r13, kotlin.coroutines.Continuation<? super io.ktor.http.cio.HttpHeadersMap> r14) {
        /*
            Method dump skipped, instruction units count: 206
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: io.ktor.http.cio.HttpParserKt.parseHeaders(io.ktor.utils.io.ByteReadChannel, io.ktor.http.cio.internals.CharArrayBuilder, io.ktor.http.cio.internals.MutableRange, kotlin.coroutines.Continuation):java.lang.Object");
    }

    public static /* synthetic */ Object parseHeaders$default(ByteReadChannel byteReadChannel, CharArrayBuilder charArrayBuilder, MutableRange mutableRange, Continuation continuation, int i, Object obj) {
        if ((i & 4) != 0) {
            mutableRange = new MutableRange(0, 0);
        }
        return parseHeaders(byteReadChannel, charArrayBuilder, mutableRange, continuation);
    }

    public static final void validateHostHeader(CharSequence charSequence) {
        if (StringsKt__StringsKt.endsWith$default(charSequence, (CharSequence) ":", false, 2, (Object) null)) {
            throw new ParserException("Host header with ':' should contains port: " + ((Object) charSequence));
        }
        for (int i = 0; i < charSequence.length(); i++) {
            char cCharAt = charSequence.charAt(i);
            Set<Character> set = hostForbiddenSymbols;
            if (set.contains(Character.valueOf(cCharAt))) {
                throw new ParserException("Host cannot contain any of the following symbols: " + set);
            }
        }
    }

    public static final CharSequence parseVersion(CharSequence charSequence, MutableRange mutableRange) {
        TokenizerKt.skipSpaces(charSequence, mutableRange);
        if (mutableRange.getStart() >= mutableRange.getEnd()) {
            throw new IllegalStateException(("Failed to parse version: " + ((Object) charSequence)).toString());
        }
        String str = (String) CollectionsKt___CollectionsKt.singleOrNull(AsciiCharTree.search$default(versions, charSequence, mutableRange.getStart(), mutableRange.getEnd(), false, new Function2() { // from class: io.ktor.http.cio.HttpParserKt$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function2
            public final Object invoke(Object obj, Object obj2) {
                return Boolean.valueOf(HttpParserKt.parseVersion$lambda$1(((Character) obj).charValue(), ((Integer) obj2).intValue()));
            }
        }, 8, null));
        if (str != null) {
            mutableRange.setStart(mutableRange.getStart() + str.length());
            return str;
        }
        unsupportedHttpVersion(TokenizerKt.nextToken(charSequence, mutableRange));
        throw new KotlinNothingValueException();
    }

    public static final int parseStatusCode(CharSequence charSequence, MutableRange mutableRange) {
        TokenizerKt.skipSpaces(charSequence, mutableRange);
        int end = mutableRange.getEnd();
        int end2 = mutableRange.getEnd();
        int i = 0;
        for (int start = mutableRange.getStart(); start < end2; start++) {
            char cCharAt = charSequence.charAt(start);
            if (cCharAt == ' ') {
                if (!statusOutOfRange(i)) {
                    end = start;
                    break;
                }
                throw new ParserException("Status-code must be 3-digit. Status received: " + i + '.');
            }
            if ('0' > cCharAt || cCharAt >= ':') {
                throw new NumberFormatException("Illegal digit " + cCharAt + " in status code " + charSequence.subSequence(mutableRange.getStart(), TokenizerKt.findSpaceOrEnd(charSequence, mutableRange)).toString());
            }
            i = (i * 10) + (cCharAt - '0');
        }
        mutableRange.setStart(end);
        return i;
    }

    public static final int parseHeaderName(CharArrayBuilder text, MutableRange range) {
        Intrinsics.checkNotNullParameter(text, "text");
        Intrinsics.checkNotNullParameter(range, "range");
        int end = range.getEnd();
        for (int start = range.getStart(); start < end; start++) {
            char cCharAt = text.charAt(start);
            if (cCharAt == ':' && start != range.getStart()) {
                range.setStart(start + 1);
                return start;
            }
            if (isDelimiter(cCharAt)) {
                parseHeaderNameFailed(text, start, range.getStart(), cCharAt);
                throw new KotlinNothingValueException();
            }
        }
        noColonFound(text, range);
        throw new KotlinNothingValueException();
    }

    public static final Void parseHeaderNameFailed(CharArrayBuilder charArrayBuilder, int i, int i2, char c) {
        if (c == ':') {
            throw new ParserException("Empty header names are not allowed as per RFC7230.");
        }
        if (i == i2) {
            throw new ParserException("Multiline headers via line folding is not supported since it is deprecated as per RFC7230.");
        }
        characterIsNotAllowed(charArrayBuilder, c);
        throw new KotlinNothingValueException();
    }

    public static final void parseHeaderValue(CharArrayBuilder text, MutableRange range) {
        Intrinsics.checkNotNullParameter(text, "text");
        Intrinsics.checkNotNullParameter(range, "range");
        int start = range.getStart();
        int end = range.getEnd();
        int iSkipSpacesAndHorizontalTabs = TokenizerKt.skipSpacesAndHorizontalTabs(text, start, end);
        if (iSkipSpacesAndHorizontalTabs >= end) {
            range.setStart(end);
            return;
        }
        int i = iSkipSpacesAndHorizontalTabs;
        int i2 = i;
        while (i < end) {
            char cCharAt = text.charAt(i);
            if (cCharAt != '\t') {
                if (cCharAt == '\n' || cCharAt == '\r') {
                    characterIsNotAllowed(text, cCharAt);
                    throw new KotlinNothingValueException();
                }
                if (cCharAt != ' ') {
                    i2 = i;
                }
            }
            i++;
        }
        range.setStart(iSkipSpacesAndHorizontalTabs);
        range.setEnd(i2 + 1);
    }

    public static final Void noColonFound(CharSequence charSequence, MutableRange mutableRange) {
        throw new ParserException("No colon in HTTP header in " + charSequence.subSequence(mutableRange.getStart(), mutableRange.getEnd()).toString() + " in builder: \n" + ((Object) charSequence));
    }

    public static final Void characterIsNotAllowed(CharSequence charSequence, char c) {
        throw new ParserException("Character with code " + (c & 255) + " is not allowed in header names, \n" + ((Object) charSequence));
    }

    public static final boolean isDelimiter(char c) {
        return Intrinsics.compare((int) c, 32) <= 0 || StringsKt__StringsKt.contains$default((CharSequence) "\"(),/:;<=>?@[\\]{}", c, false, 2, (Object) null);
    }

    public static final Void unsupportedHttpVersion(CharSequence charSequence) {
        throw new ParserException("Unsupported HTTP version: " + ((Object) charSequence));
    }
}
