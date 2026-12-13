package com.gmodvr.flat;

import java.io.File;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class IntroVideo {
    static final String CHOSEN_STEM = "intro";
    static final String ENABLED_KEY = "intro_video_enabled";
    static final String[] EXTENSIONS = {"mp4", "webm", "3gp"};
    static final long MAX_BYTES = 536870912;
    static final String NAME_KEY = "intro_video_name";

    private IntroVideo() {
    }

    public static String extension(String str, String str2) {
        String lowerCase = str == null ? "" : str.trim().toLowerCase(Locale.ROOT);
        lowerCase.hashCode();
        switch (lowerCase) {
            case "video/3gpp":
            case "video/3gpp2":
            case "video/3gp":
                return "3gp";
            case "video/webm":
                return "webm";
            case "video/x-m4v":
            case "video/m4v":
            case "video/mp4":
                return "mp4";
            default:
                String lowerCase2 = str2 == null ? "" : str2.trim().toLowerCase(Locale.ROOT);
                int iLastIndexOf = lowerCase2.lastIndexOf(46);
                String strSubstring = iLastIndexOf >= 0 ? lowerCase2.substring(iLastIndexOf + 1) : "";
                strSubstring.hashCode();
                switch (strSubstring) {
                    case "3g2":
                    case "3gp":
                    case "3gpp":
                        return "3gp";
                    case "m4v":
                    case "mp4":
                        return "mp4";
                    case "webm":
                        return "webm";
                    default:
                        return null;
                }
        }
    }

    public static boolean usable(File file) {
        return file != null && file.isFile() && file.length() > 0 && file.length() <= MAX_BYTES;
    }

    public static File chosen(File file) {
        if (file == null) {
            return null;
        }
        for (String str : EXTENSIONS) {
            File file2 = new File(file, "intro." + str);
            if (usable(file2)) {
                return file2;
            }
        }
        return null;
    }

    public static File dropIn(File file) {
        if (file == null) {
            return null;
        }
        for (String str : EXTENSIONS) {
            File file2 = new File(file, "intro." + str);
            if (usable(file2)) {
                return file2;
            }
        }
        return null;
    }

    public static File resolve(boolean z, File file, File file2) {
        if (!z) {
            return null;
        }
        if (usable(file)) {
            return file;
        }
        if (usable(file2)) {
            return file2;
        }
        return null;
    }
}
