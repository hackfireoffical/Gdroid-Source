package com.gmodvr.flat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class RendererChoice {
    private static final String DIRECTORY = "renderer-v1";
    static final String ENV_FALLBACK_PATH = "SOURCEVR_RENDERER_FALLBACK_PATH";
    private static final String MARKER = "vulkan-fallback";
    static final String MARKER_PENDING = "pending";
    static final int MAX_MARKER_BYTES = 512;
    static final String NATIVE_VULKAN_TOKEN = "-sourcevr_native_vulkan";
    static final String REASON_DEVICE_LOST = "vulkan-device-lost";
    static final String REASON_INCOMPLETE = "previous-boot-incomplete";
    static final String REASON_NO_VULKAN = "device-vulkan-version";
    static final String RETIRED_KEY = "renderer";
    static final int VULKAN_1_1 = 4198400;

    private RendererChoice() {
    }

    public static boolean isToken(String str) {
        return str != null && str.toLowerCase(Locale.ROOT).equals(NATIVE_VULKAN_TOKEN);
    }

    public static boolean selectsVulkan(String[] strArr) {
        if (strArr == null) {
            return false;
        }
        for (String str : strArr) {
            if (isToken(str)) {
                return true;
            }
        }
        return false;
    }

    public static boolean selectsVulkan(String str) {
        return str != null && selectsVulkan(str.trim().split("\\s+"));
    }

    public static String[] apply(String[] strArr, boolean z) {
        ArrayList arrayList = new ArrayList();
        for (String str : strArr) {
            if (!isToken(str)) {
                arrayList.add(str);
            }
        }
        if (z) {
            int size = arrayList.size();
            if (size >= 2 && Arrays.asList("+map", "+load", "+connect").contains(arrayList.get(size - 2))) {
                size -= 2;
            }
            arrayList.add(size, NATIVE_VULKAN_TOKEN);
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static File marker(File file) {
        if (file == null) {
            throw new IllegalArgumentException("app files directory is missing");
        }
        return new File(new File(file, DIRECTORY), MARKER);
    }

    public static String readMarker(File file) {
        Path path = marker(file).toPath();
        if (!Files.exists(path, new LinkOption[0])) {
            return null;
        }
        byte[] bArr = new byte[512];
        try {
            InputStream inputStreamNewInputStream = Files.newInputStream(path, new OpenOption[0]);
            int i = 0;
            while (i < 512) {
                try {
                    int i2 = inputStreamNewInputStream.read(bArr, i, 512 - i);
                    if (i2 <= 0) {
                        break;
                    }
                    i += i2;
                } catch (Throwable th) {
                    if (inputStreamNewInputStream != null) {
                        try {
                            inputStreamNewInputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
            if (inputStreamNewInputStream != null) {
                inputStreamNewInputStream.close();
            }
            return new String(bArr, 0, i, StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            return "reason=unreadable-marker detail=" + e.getClass().getSimpleName();
        }
    }

    public static String readFallback(File file) {
        String marker = readMarker(file);
        if (marker == null || marker.equals(MARKER_PENDING)) {
            return null;
        }
        return marker.isEmpty() ? "reason=unknown detail=" : marker;
    }

    public static void retirePending(File file) {
        if (MARKER_PENDING.equals(readMarker(file))) {
            try {
                Files.deleteIfExists(marker(file).toPath());
            } catch (IOException unused) {
            }
        }
    }

    public static void clearFallback(File file) throws IOException {
        Files.deleteIfExists(marker(file).toPath());
    }

    public static void writeMarker(File file, String str) throws IOException {
        File fileMarker = marker(file);
        File parentFile = fileMarker.getParentFile();
        if (!parentFile.isDirectory() && !parentFile.mkdirs() && !parentFile.isDirectory()) {
            throw new IOException("could not create " + parentFile);
        }
        File file2 = new File(parentFile, "vulkan-fallback.tmp");
        FileOutputStream fileOutputStream = new FileOutputStream(file2);
        try {
            fileOutputStream.write(str.getBytes(StandardCharsets.UTF_8));
            fileOutputStream.getFD().sync();
            fileOutputStream.close();
            Files.move(file2.toPath(), fileMarker.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (Throwable th) {
            try {
                fileOutputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static String failureBody(String str, String str2) {
        return "reason=" + str + " detail=" + (str2 == null ? "" : str2.replaceAll("[\\r\\n\\t]+", " ").trim()) + "\n";
    }

    public static String describe(String str) {
        String strTrim = "";
        if (str == null) {
            return "";
        }
        int iIndexOf = str.indexOf(" detail=");
        if (iIndexOf >= 0) {
            strTrim = str.substring(iIndexOf + 8).trim();
        }
        if (!strTrim.isEmpty()) {
            return strTrim;
        }
        if (iIndexOf >= 0) {
            str = str.substring(0, iIndexOf);
        }
        String strTrim2 = str.trim();
        return strTrim2.startsWith("reason=") ? strTrim2.substring(7).trim() : strTrim2;
    }

    public static String reason(String str) {
        if (str == null) {
            return "";
        }
        String strTrim = str.trim();
        if (!strTrim.startsWith("reason=")) {
            return "";
        }
        int iIndexOf = strTrim.indexOf(" detail=");
        return (iIndexOf >= 0 ? strTrim.substring(7, iIndexOf) : strTrim.substring(7)).trim();
    }

    public static String headline(String str) {
        return REASON_DEVICE_LOST.equals(reason(str)) ? "The Vulkan renderer stopped during play" : "Vulkan did not start";
    }

    public static final class Launch {
        final String notice;
        final boolean vulkan;

        public Launch(boolean z, String str) {
            this.vulkan = z;
            this.notice = str;
        }
    }

    public static Launch prepareLaunch(File file, boolean z, boolean z2) {
        String strFailureBody;
        if (!z) {
            return new Launch(false, null);
        }
        String marker = readMarker(file);
        if (!z2) {
            strFailureBody = failureBody(REASON_NO_VULKAN, "this device does not report Vulkan 1.1");
        } else if (MARKER_PENDING.equals(marker)) {
            strFailureBody = failureBody(REASON_INCOMPLETE, "the last Vulkan launch closed before its first frame");
        } else {
            if (marker != null) {
                if (marker.isEmpty()) {
                    marker = "reason=unknown detail=";
                }
                return new Launch(false, notice(marker));
            }
            strFailureBody = null;
        }
        if (strFailureBody != null) {
            try {
                writeMarker(file, strFailureBody);
            } catch (IOException unused) {
            }
            return new Launch(false, notice(strFailureBody));
        }
        try {
            writeMarker(file, "pending\n");
            return new Launch(true, null);
        } catch (IOException e) {
            return new Launch(false, "Could not prepare the Vulkan renderer (" + e.getMessage() + "), so this launch uses OpenGL ES.");
        }
    }

    public static String notice(String str) {
        return headline(str) + " (" + describe(str) + "), so the game is using OpenGL ES. To retry, open Settings & tools → Launch arguments and press Save.";
    }

    public static void dropRetiredSetting(SharedPreferences sharedPreferences) {
        if (sharedPreferences.contains(RETIRED_KEY)) {
            sharedPreferences.edit().remove(RETIRED_KEY).apply();
        }
    }

    public static boolean deviceSupportsVulkan(Context context) {
        PackageManager packageManager = context.getPackageManager();
        return packageManager != null && packageManager.hasSystemFeature("android.hardware.vulkan.version", VULKAN_1_1);
    }
}
