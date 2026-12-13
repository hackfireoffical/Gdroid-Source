package com.gmodvr.flat;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/* JADX INFO: loaded from: classes.dex */
final class ControlPresets {
    private static final char[] HEX = "0123456789ABCDEF".toCharArray();
    private static final int MAX_ENCODED = 200;
    static final int MAX_NAME = 40;
    private static final String SUFFIX = ".json";

    private static int hex(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c < 'A' || c > 'F') {
            return -1;
        }
        return c - '7';
    }

    public static final class Preset {
        final File file;
        final String name;

        public Preset(String str, File file) {
            this.name = str;
            this.file = file;
        }
    }

    private ControlPresets() {
    }

    public static File dir(Context context) {
        return new File(context.getFilesDir(), "control_presets");
    }

    public static List<Preset> list(File file) {
        ArrayList arrayList = new ArrayList();
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return arrayList;
        }
        for (File file2 : fileArrListFiles) {
            String strDecode = decode(file2.getName());
            if (strDecode != null && file2.isFile()) {
                arrayList.add(new Preset(strDecode, file2));
            }
        }
        arrayList.sort(Comparator.comparing(new Function() { // from class: com.gmodvr.flat.ControlPresets$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ControlPresets.lambda$list$0((ControlPresets.Preset) obj);
            }
        }).thenComparing(new Function() { // from class: com.gmodvr.flat.ControlPresets$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((ControlPresets.Preset) obj).name;
            }
        }));
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ String lambda$list$0(Preset preset) {
        return key(preset.name);
    }

    public static Preset find(File file, String str) {
        String strKey = key(str.trim());
        for (Preset preset : list(file)) {
            if (key(preset.name).equals(strKey)) {
                return preset;
            }
        }
        return null;
    }

    public static String name(String str) throws IOException {
        String strTrim = str == null ? "" : str.trim();
        if (strTrim.isEmpty()) {
            throw new IOException("Enter a name for the preset.");
        }
        if (strTrim.codePointCount(0, strTrim.length()) > 40) {
            throw new IOException("Preset names can be at most 40 characters long.");
        }
        for (int i = 0; i < strTrim.length(); i++) {
            char cCharAt = strTrim.charAt(i);
            if (Character.isISOControl(cCharAt) || (Character.isSurrogate(cCharAt) && !validSurrogate(strTrim, i))) {
                throw new IOException("The preset name contains characters that cannot be used.");
            }
        }
        if (encode(strTrim).length() <= 200) {
            return strTrim;
        }
        throw new IOException("That preset name is too long.");
    }

    private static boolean validSurrogate(String str, int i) {
        if (!Character.isHighSurrogate(str.charAt(i))) {
            return i > 0 && Character.isHighSurrogate(str.charAt(i - 1));
        }
        int i2 = i + 1;
        return i2 < str.length() && Character.isLowSurrogate(str.charAt(i2));
    }

    public static Preset save(File file, String str, String str2) throws IOException {
        String strName = name(str);
        if (str2.getBytes(StandardCharsets.UTF_8).length > 16777216) {
            throw new IOException("The control layout is too large to save as a preset.");
        }
        File file2 = new File(file, encode(strName) + SUFFIX);
        Preset presetFind = find(file, strName);
        if (presetFind != null && !presetFind.file.getName().equals(file2.getName())) {
            Files.deleteIfExists(presetFind.file.toPath());
        }
        Storage.atomicText(file2, str2);
        return new Preset(strName, file2);
    }

    public static Preset rename(File file, Preset preset, String str) throws IOException {
        String strName = name(str);
        File file2 = new File(file, encode(strName) + SUFFIX);
        if (file2.getName().equals(preset.file.getName())) {
            return preset;
        }
        Preset presetFind = find(file, strName);
        if (presetFind != null && !presetFind.file.getName().equals(preset.file.getName())) {
            throw new IOException("There is already a preset named “" + presetFind.name + "”.");
        }
        if (!preset.file.isFile()) {
            throw new IOException("The preset “" + preset.name + "” no longer exists.");
        }
        File file3 = new File(file, ".rename.json.tmp");
        Files.move(preset.file.toPath(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);
        try {
            Files.move(file3.toPath(), file2.toPath(), new CopyOption[0]);
            return new Preset(strName, file2);
        } catch (IOException e) {
            try {
                Files.move(file3.toPath(), preset.file.toPath(), new CopyOption[0]);
            } catch (IOException e2) {
                e.addSuppressed(e2);
            }
            throw e;
        }
    }

    public static void delete(Preset preset) throws IOException {
        Files.deleteIfExists(preset.file.toPath());
    }

    public static InputStream open(Preset preset) throws IOException {
        if (!preset.file.isFile()) {
            throw new IOException("The preset “" + preset.name + "” no longer exists.");
        }
        return Files.newInputStream(preset.file.toPath(), new OpenOption[0]);
    }

    public static String encode(String str) {
        StringBuilder sb = new StringBuilder();
        for (byte b : str.getBytes(StandardCharsets.UTF_8)) {
            int i = b & 255;
            if ((i >= 65 && i <= 90) || ((i >= 97 && i <= 122) || ((i >= 48 && i <= 57) || i == 45 || i == 95))) {
                sb.append((char) i);
            } else {
                sb.append('%');
                char[] cArr = HEX;
                sb.append(cArr[i >> 4]);
                sb.append(cArr[b & 15]);
            }
        }
        return sb.toString();
    }

    public static String decode(String str) {
        if (!str.endsWith(SUFFIX)) {
            return null;
        }
        int i = 0;
        String strSubstring = str.substring(0, str.length() - 5);
        if (strSubstring.isEmpty()) {
            return null;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        while (i < strSubstring.length()) {
            char cCharAt = strSubstring.charAt(i);
            if (cCharAt == '%') {
                int i2 = i + 2;
                if (i2 >= strSubstring.length()) {
                    return null;
                }
                int iHex = hex(strSubstring.charAt(i + 1));
                int iHex2 = hex(strSubstring.charAt(i2));
                if (iHex < 0 || iHex2 < 0) {
                    return null;
                }
                byteArrayOutputStream.write((iHex << 4) | iHex2);
                i = i2;
            } else {
                if (cCharAt >= 128) {
                    return null;
                }
                byteArrayOutputStream.write(cCharAt);
            }
            i++;
        }
        try {
            CharsetDecoder charsetDecoderNewDecoder = StandardCharsets.UTF_8.newDecoder();
            CodingErrorAction codingErrorAction = CodingErrorAction.REPORT;
            String string = charsetDecoderNewDecoder.onMalformedInput(codingErrorAction).onUnmappableCharacter(codingErrorAction).decode(ByteBuffer.wrap(byteArrayOutputStream.toByteArray())).toString();
            if (encode(string).equals(strSubstring) && name(string).equals(string)) {
                return string;
            }
            return null;
        } catch (CharacterCodingException | IOException unused) {
            return null;
        }
    }

    private static String key(String str) {
        return str.toLowerCase(Locale.ROOT);
    }
}
