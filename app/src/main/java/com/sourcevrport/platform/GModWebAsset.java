package com.sourcevrport.platform;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
final class GModWebAsset {
    private static final Set<String> FOLDERS = new HashSet(Arrays.asList("html", "materials", "resource", "sound", "maps", "gamemodes", "data", "data_static", "lua", "fonts", "backgrounds"));
    private static final Set<String> DENIED_EXT = new HashSet(Arrays.asList("db", "sqlite", "sqlite3", "journal", "wal", "cfg", "vdf", "ini", "log", "key", "pem", "dll", "so", "dylib", "exe", "bat", "sh", "sav", "dem"));
    private static final Set<String> DATA_EXT = new HashSet(Arrays.asList("txt", "dat", "json", "xml", "csv", "jpg", "jpeg", "png", "vtf", "vmt", "mp3", "wav", "ogg"));
    private static final Set<String> CREATION_IMAGE_EXT = new HashSet(Arrays.asList("jpg", "jpeg", "png"));

    private GModWebAsset() {
    }

    public static String gamePath(String str) {
        int iIndexOf;
        if (str == null) {
            return null;
        }
        if (str.startsWith("garrysmod/")) {
            str = str.substring(10);
        }
        if (str.isEmpty() || str.charAt(0) == '/' || str.indexOf(92) >= 0 || str.indexOf(58) >= 0 || str.indexOf(0) >= 0 || str.contains("..") || (iIndexOf = str.indexOf(47)) <= 0) {
            return null;
        }
        String strSubstring = str.substring(0, iIndexOf);
        Locale locale = Locale.ROOT;
        String lowerCase = strSubstring.toLowerCase(locale);
        String lowerCase2 = str.substring(str.lastIndexOf(47) + 1).toLowerCase(locale);
        int iLastIndexOf = lowerCase2.lastIndexOf(46);
        String strSubstring2 = iLastIndexOf < 0 ? "" : lowerCase2.substring(iLastIndexOf + 1);
        if (lowerCase.equals("dupes") || lowerCase.equals("saves")) {
            if (CREATION_IMAGE_EXT.contains(strSubstring2)) {
                return str;
            }
            return null;
        }
        if (lowerCase.equals("cache")) {
            if (str.matches("cache/workshop/[0-9]{1,20}\\.cache")) {
                return str;
            }
            return null;
        }
        if (!FOLDERS.contains(lowerCase) || DENIED_EXT.contains(strSubstring2)) {
            return null;
        }
        if ((lowerCase.equals("data") || lowerCase.equals("data_static")) && !DATA_EXT.contains(strSubstring2)) {
            return null;
        }
        return str;
    }

    public static String[] mapImagePaths(String str) {
        if (str == null || !str.startsWith("mapimage/")) {
            return null;
        }
        String strSubstring = str.substring(9);
        if (strSubstring.isEmpty() || strSubstring.length() > 256 || !strSubstring.matches("[a-zA-Z0-9_-]+")) {
            return new String[0];
        }
        ArrayList arrayList = new ArrayList();
        String[] strArr = {"maps/thumb/", "materials/maps/thumb/", "materials/maps/"};
        for (int i = 0; i < 3; i++) {
            String str2 = strArr[i];
            String[] strArr2 = {".png", ".jpg", ".jpeg", ".vtf"};
            for (int i2 = 0; i2 < 4; i2++) {
                arrayList.add(str2 + strSubstring + strArr2[i2]);
            }
        }
        arrayList.add("materials/gui/noicon.png");
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static boolean isAssetOrigin(String str, String str2) {
        if (str == null) {
            return false;
        }
        if (str2.endsWith("/")) {
            str2 = str2.substring(0, str2.length() - 1);
        }
        if (!str.equals(str2)) {
            if (!str.startsWith(str2 + "/")) {
                return false;
            }
        }
        return true;
    }

    public static boolean initiatorAllowed(Map<String, String> map, String str) {
        if (map == null) {
            return true;
        }
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            if (key != null && (key.equalsIgnoreCase("Origin") || key.equalsIgnoreCase("Referer"))) {
                if (!isAssetOrigin(entry.getValue(), str)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static String contentType(String str, byte[] bArr) {
        String strImageType;
        if (bArr != null && bArr.length >= 2 && bArr[0] == 66 && bArr[1] == 77) {
            return "image/bmp";
        }
        if ("application/octet-stream".equals(str) && (strImageType = imageType(bArr)) != null) {
            return strImageType;
        }
        if (bArr == null) {
            return str;
        }
        if (!"application/xml".equals(str) && !"text/xml".equals(str) && !"text/plain".equals(str) && !"application/octet-stream".equals(str)) {
            return str;
        }
        String str2 = new String(bArr, 0, Math.min(bArr.length, 512), StandardCharsets.UTF_8);
        if (str2.startsWith("\ufeff")) {
            str2 = str2.substring(1);
        }
        String lowerCase = str2.trim().toLowerCase(Locale.ROOT);
        return (startsWithTag(lowerCase, "<!doctype html") || startsWithTag(lowerCase, "<html")) ? "text/html" : str;
    }

    public static String imageType(byte[] bArr) {
        if (bArr != null && bArr.length >= 12) {
            byte b = bArr[0];
            if ((b & 255) == 255 && (bArr[1] & 255) == 216 && (bArr[2] & 255) == 255) {
                return "image/jpeg";
            }
            if ((b & 255) == 137 && bArr[1] == 80 && bArr[2] == 78 && bArr[3] == 71) {
                return "image/png";
            }
            if (b == 71 && bArr[1] == 73 && bArr[2] == 70 && bArr[3] == 56) {
                return "image/gif";
            }
            if (b == 82 && bArr[1] == 73 && bArr[2] == 70 && bArr[3] == 70 && bArr[8] == 87 && bArr[9] == 69 && bArr[10] == 66 && bArr[11] == 80) {
                return "image/webp";
            }
        }
        return null;
    }

    private static boolean startsWithTag(String str, String str2) {
        return str.startsWith(str2) && str.length() > str2.length() && (str.charAt(str2.length()) == '>' || Character.isWhitespace(str.charAt(str2.length())));
    }

    public static byte[] rewriteURLs(String str, byte[] bArr, String str2) {
        if (bArr == null || !("text/html".equals(str) || "application/xhtml+xml".equals(str) || "application/javascript".equals(str) || "text/javascript".equals(str) || "text/css".equals(str))) {
            return bArr;
        }
        Charset charset = StandardCharsets.UTF_8;
        String str3 = new String(bArr, charset);
        return !str3.contains("asset://") ? bArr : str3.replace("asset://", str2).getBytes(charset);
    }
}
