package in.dragonbra.javasteam.types;

import in.dragonbra.javasteam.util.Passable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt__MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.CharsKt__CharJVMKt;
import kotlin.text.StringsKt__StringBuilderJVMKt;
import kotlin.text.StringsKt__StringsJVMKt;

/* JADX INFO: compiled from: KVTextReader.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class KVTextReader extends InputStreamReader {
    public static final Companion Companion = new Companion(null);
    public static final Map<Character, Character> ESCAPED_MAPPING = MapsKt__MapsKt.mapOf(TuplesKt.to('\\', '\\'), TuplesKt.to('n', '\n'), TuplesKt.to('r', '\r'), TuplesKt.to('t', '\t'));
    private Integer peekedChar;
    private final StringBuilder sb;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public KVTextReader(KeyValue kv, InputStream inputStream) throws IllegalStateException, IOException {
        super(inputStream, StandardCharsets.UTF_8);
        Intrinsics.checkNotNullParameter(kv, "kv");
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        this.sb = new StringBuilder(128);
        Boolean bool = Boolean.FALSE;
        Passable<Boolean> passable = new Passable<>(bool);
        Passable<Boolean> passable2 = new Passable<>(bool);
        while (true) {
            String token = readToken(passable, passable2);
            if (token == null || token.length() == 0) {
                return;
            }
            if (kv == null) {
                kv = new KeyValue(token, null, 2, null);
            } else {
                kv.setName(token);
            }
            String token2 = Intrinsics.areEqual(passable2.getValue(), Boolean.TRUE) ? readToken(passable, passable2) : readToken(passable, passable2);
            if (token2 != null && StringsKt__StringsJVMKt.startsWith$default(token2, "{", false, 2, null) && Intrinsics.areEqual(passable.getValue(), Boolean.FALSE)) {
                kv.recursiveLoadFromBuffer$javasteam(this);
                if (getEndOfStream()) {
                    return;
                } else {
                    kv = null;
                }
            } else {
                throw new IllegalStateException("LoadFromBuffer: missing {");
            }
        }
    }

    /* JADX INFO: compiled from: KVTextReader.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }

    public final int getPeek() {
        if (this.peekedChar == null) {
            this.peekedChar = Integer.valueOf(read());
        }
        Integer num = this.peekedChar;
        if (num != null) {
            return num.intValue();
        }
        return -1;
    }

    public final boolean getEndOfStream() {
        try {
            return getPeek() == -1;
        } catch (IOException unused) {
            return true;
        }
    }

    @Override // java.io.InputStreamReader, java.io.Reader
    public int read() {
        Integer num = this.peekedChar;
        if (num != null) {
            Intrinsics.checkNotNull(num);
            int iIntValue = num.intValue();
            this.peekedChar = null;
            return iIntValue;
        }
        return super.read();
    }

    private final void eatWhiteSpace() throws IOException {
        while (!getEndOfStream() && CharsKt__CharJVMKt.isWhitespace((char) getPeek())) {
            read();
        }
    }

    private final boolean eatCPPComment() throws IOException {
        if (getEndOfStream() || ((char) getPeek()) != '/') {
            return false;
        }
        readLine();
        return true;
    }

    private final void readLine() throws IOException {
        while (((char) read()) != '\n' && !getEndOfStream()) {
        }
    }

    public final String readToken(Passable<Boolean> wasQuoted, Passable<Boolean> wasConditional) throws IOException {
        char peek;
        Intrinsics.checkNotNullParameter(wasQuoted, "wasQuoted");
        Intrinsics.checkNotNullParameter(wasConditional, "wasConditional");
        Boolean bool = Boolean.FALSE;
        wasQuoted.setValue(bool);
        wasConditional.setValue(bool);
        do {
            eatWhiteSpace();
            if (getEndOfStream()) {
                return null;
            }
        } while (eatCPPComment());
        if (getEndOfStream()) {
            return null;
        }
        char peek2 = (char) getPeek();
        if (peek2 == '\"') {
            wasQuoted.setValue(Boolean.TRUE);
            read();
            StringsKt__StringBuilderJVMKt.clear(this.sb);
            while (!getEndOfStream()) {
                if (((char) getPeek()) == '\\') {
                    read();
                    char cCharValue = (char) read();
                    Character ch = ESCAPED_MAPPING.get(Character.valueOf(cCharValue));
                    if (ch != null) {
                        cCharValue = ch.charValue();
                    }
                    this.sb.append(cCharValue);
                } else {
                    if (((char) getPeek()) == '\"') {
                        break;
                    }
                    this.sb.append((char) read());
                }
            }
            read();
            return this.sb.toString();
        }
        if (peek2 == '{' || peek2 == '}') {
            read();
            return String.valueOf(peek2);
        }
        StringsKt__StringBuilderJVMKt.clear(this.sb);
        boolean z = false;
        while (!getEndOfStream() && (peek = (char) getPeek()) != '\"' && peek != '{' && peek != '}') {
            if (peek == '[') {
                z = true;
            }
            if (peek == ']' && z) {
                wasConditional.setValue(Boolean.TRUE);
            }
            if (CharsKt__CharJVMKt.isWhitespace(peek)) {
                break;
            }
            this.sb.append(peek);
            read();
        }
        return this.sb.toString();
    }
}
