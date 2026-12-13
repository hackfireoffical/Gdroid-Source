package com.gmodvr.flat;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class SteamLanguages {
    static final int DOWNLOAD_COUNT = 14;
    static final String[] KEYS = {"english", "german", "french", "spanish", "latam", "italian", "russian", "polish", "portuguese", "brazilian", "schinese", "tchinese", "japanese", "koreana", "arabic", "bulgarian", "czech", "danish", "dutch", "finnish", "greek", "hungarian", "indonesian", "norwegian", "romanian", "swedish", "thai", "turkish", "ukrainian", "vietnamese"};
    static final String[] NAMES = {"English", "Deutsch", "Français", "Español (España)", "Español (Latinoamérica)", "Italiano", "Русский", "Polski", "Português", "Português (Brasil)", "简体中文", "繁體中文", "日本語", "한국어", "العربية", "Български", "Čeština", "Dansk", "Nederlands", "Suomi", "Ελληνικά", "Magyar", "Bahasa Indonesia", "Norsk", "Română", "Svenska", "ไทย", "Türkçe", "Українська", "Tiếng Việt"};
    private static final String[][] GMOD = {new String[]{"english", "en", "English"}, new String[]{"german", "de", "Deutsch"}, new String[]{"french", "fr", "Français"}, new String[]{"spanish", "es-es", "Español (España)"}, new String[]{"italian", "it", "Italiano"}, new String[]{"russian", "ru", "Русский"}, new String[]{"polish", "pl", "Polski"}, new String[]{"portuguese", "pt-pt", "Português"}, new String[]{"brazilian", "pt-br", "Português (Brasil)"}, new String[]{"schinese", "zh-cn", "简体中文"}, new String[]{"tchinese", "zh-tw", "繁體中文"}, new String[]{"japanese", "ja", "日本語"}, new String[]{"koreana", "ko", "한국어"}, new String[]{"bulgarian", "bg", "Български"}, new String[]{"czech", "cs", "Čeština"}, new String[]{"danish", "da", "Dansk"}, new String[]{"dutch", "nl", "Nederlands"}, new String[]{"finnish", "fi", "Suomi"}, new String[]{"greek", "el", "Ελληνικά"}, new String[]{"hungarian", "hu", "Magyar"}, new String[]{"norwegian", "no", "Norsk"}, new String[]{"swedish", "sv-se", "Svenska"}, new String[]{"thai", "th", "ไทย"}, new String[]{"turkish", "tr", "Türkçe"}, new String[]{"ukrainian", "uk", "Українська"}, new String[]{"vietnamese", "vi", "Tiếng Việt"}, new String[]{"croatian", "hr", "Hrvatski"}, new String[]{"estonian", "et", "Eesti"}, new String[]{"hebrew", "he", "עברית"}, new String[]{"lithuanian", "lt", "Lietuvių"}, new String[]{"slovak", "sk", "Slovenčina"}, new String[]{"pirate", "en-pt", "English (Pirate)"}};
    private static final String[][] RETAIL_SEED = {new String[]{"english", "en"}, new String[]{"danish", "da"}, new String[]{"dutch", "nl"}, new String[]{"finnish", "fi"}, new String[]{"french", "fr"}, new String[]{"german", "de"}, new String[]{"italian", "it"}, new String[]{"koreana", "ko"}, new String[]{"norwegian", "no"}, new String[]{"polish", "pl"}, new String[]{"portuguese", "pt-PT"}, new String[]{"russian", "ru"}, new String[]{"schinese", "zh-CN"}, new String[]{"tchinese", "zh-TW"}, new String[]{"spanish", "es-ES"}, new String[]{"swedish", "sv-SE"}, new String[]{"thai", "th"}, new String[]{"japanese", "ja"}, new String[]{"hungarian", "hu"}, new String[]{"czech", "cs"}, new String[]{"turkish", "tr"}, new String[]{"bulgarian", "bg"}, new String[]{"greek", "el"}};

    private SteamLanguages() {
    }

    public static List<String> downloadNames() {
        return Arrays.asList(NAMES).subList(0, 14);
    }

    public static String[] gmodKeys() {
        int length = GMOD.length;
        String[] strArr = new String[length];
        for (int i = 0; i < length; i++) {
            strArr[i] = GMOD[i][0];
        }
        return strArr;
    }

    public static String gmodKey(String str) {
        String strGmodCode = gmodCode(str);
        for (String[] strArr : GMOD) {
            if (strArr[1].equals(strGmodCode)) {
                return strArr[0];
            }
        }
        return "";
    }

    public static boolean known(String str) {
        return str != null && Arrays.asList(KEYS).contains(str);
    }

    public static String name(String str) {
        for (String[] strArr : GMOD) {
            if (strArr[0].equals(str)) {
                return strArr[2];
            }
        }
        int iIndexOf = Arrays.asList(KEYS).indexOf(str);
        return iIndexOf < 0 ? str : NAMES[iIndexOf];
    }

    public static String gmodCode(String str) {
        if (str == null) {
            return null;
        }
        String lowerCase = str.toLowerCase(Locale.ROOT);
        if ("latam".equals(lowerCase)) {
            lowerCase = "spanish";
        }
        for (String[] strArr : GMOD) {
            if (strArr[0].equals(lowerCase)) {
                return strArr[1];
            }
        }
        return null;
    }

    public static String gmodLanguage(String str, String[] strArr) {
        String strGmodCode = gmodCode(str);
        if (strGmodCode == null) {
            return null;
        }
        for (String[] strArr2 : RETAIL_SEED) {
            if (strArr2[1].equalsIgnoreCase(strGmodCode)) {
                return strArr2[1];
            }
        }
        return installedSpelling(strGmodCode, strArr);
    }

    public static String installedSpelling(String str, String[] strArr) {
        if (str != null && strArr != null) {
            for (String str2 : strArr) {
                if (str2.equalsIgnoreCase(str)) {
                    return str2;
                }
            }
        }
        return str;
    }
}
