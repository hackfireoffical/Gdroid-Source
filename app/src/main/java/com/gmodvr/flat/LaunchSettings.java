package com.gmodvr.flat;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
final class LaunchSettings {
    static final boolean DEFAULT_HW_SCALER = true;
    static final int DEFAULT_MENU_CURSOR_SPEED = 100;
    static final int DEFAULT_RENDER_SCALE = 100;
    static final boolean DEFAULT_SCRIPT_ERRORS = true;
    static final int DEFAULT_UI_SCALE = 100;
    static final String HW_SCALER_KEY = "hw_scaler";
    static final int MAX_MENU_CURSOR_SPEED = 300;
    static final int MAX_UI_SCALE = 200;
    static final String MENU_CURSOR_KEY = "touch_menu_cursor";
    static final String MENU_CURSOR_SPEED_KEY = "touch_menu_cursor_speed";
    static final int MENU_CURSOR_SPEED_STEP = 5;
    static final int MIN_MENU_CURSOR_SPEED = 25;
    static final int MIN_UI_SCALE = 50;
    static final String RENDER_SCALE_KEY = "render_scale";
    static final String SCRIPT_ERRORS_KEY = "show_script_errors";
    static final String SHOW_JOYSTICK_KEY = "touch_show_joystick";
    static final String SPRINT_TOGGLE_KEY = "touch_sprint_toggle";
    static final String UI_SCALE_KEY = "ui_scale_percent";
    static final String VULKAN_HW_SCALER_KEY = "vulkan_hw_scaler";
    private static final Pattern PITCH = setting("touch_pitch");
    private static final Pattern TOUCH_ENABLE = setting("touch_enable");
    static final int[] RENDER_SCALES = {100, 90, 80, 75, 67, 50};

    public static int uiScalePercent(int i) {
        return Math.max(50, Math.min(200, i));
    }

    public static int menuCursorSpeed(int i) {
        return Math.round(Math.max(25, Math.min(MAX_MENU_CURSOR_SPEED, i)) / 5.0f) * 5;
    }

    public static String menuCursorArgs(int i) {
        int iMenuCursorSpeed = menuCursorSpeed(i);
        if (iMenuCursorSpeed == 100) {
            return "-touch_menu_cursor";
        }
        return "-touch_menu_cursor -touch_menu_cursor_speed " + iMenuCursorSpeed;
    }

    private static Pattern setting(String str) {
        return Pattern.compile("(?im)^([ \\t]*" + Pattern.quote(str) + "[ \\t]+)\\\"?([-+]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+))\\\"?([ \\t]*(?://[^\\r\\n]*)?)$");
    }

    public static String config(int i, int i2, int i3, boolean z, boolean z2) {
        StringBuilder sb = new StringBuilder();
        sb.append("// Generated from the GDroid launcher settings.\nfps_max ");
        sb.append(i);
        sb.append("\ntouch_opacity ");
        sb.append(Math.max(0, Math.min(100, i2)) / 100.0f);
        sb.append("\ntouch_show_joystick ");
        sb.append(z ? "1" : "0");
        sb.append("\ntouch_sprint_toggle ");
        sb.append(z2 ? "1" : "0");
        sb.append("\nvgui_ui_scale ");
        sb.append(uiScalePercent(i3) / 100.0f);
        sb.append("\nvr_mainmenu 0\n");
        return sb.toString();
    }

    public static boolean useHardwareScaler(String[] strArr, boolean z, boolean z2) {
        return z && (z2 || !RendererChoice.selectsVulkan(strArr));
    }

    public static int clampRenderScale(int i) {
        return Math.max(50, Math.min(100, i));
    }

    public static String renderScaleConfig(int i) {
        return "mat_viewportscale " + String.format(Locale.ROOT, "%.2f", Float.valueOf(clampRenderScale(i) / 100.0f)) + "\nmat_viewportupscale 1\n";
    }

    public static String pacingConfig(int i, float f) {
        if (f <= 0.0f || !Float.isFinite(f)) {
            f = 0.0f;
        }
        return "flat_display_hz " + String.format(Locale.ROOT, "%.2f", Float.valueOf(f)) + "\nandroid_perf_target_fps " + DisplayPacing.hintTargetFps(i, f) + "\n";
    }

    public static String scriptErrorsConfig(boolean z) {
        StringBuilder sb = new StringBuilder();
        sb.append("gmod_show_error_notifications ");
        sb.append(z ? "1" : "0");
        sb.append("\n");
        return sb.toString();
    }

    public static String read(File file) throws IOException {
        return file.isFile() ? new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8) : "";
    }

    private static Float value(Pattern pattern, String str) {
        Matcher matcher = pattern.matcher(str);
        Float fValueOf = null;
        while (matcher.find()) {
            float f = Float.parseFloat(matcher.group(2));
            if (Float.isFinite(f)) {
                fValueOf = Float.valueOf(f);
            }
        }
        return fValueOf;
    }

    private static String with(Pattern pattern, String str, String str2, String str3) {
        Matcher matcher = pattern.matcher(str2);
        StringBuffer stringBuffer = new StringBuffer();
        boolean z = false;
        while (matcher.find()) {
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(matcher.group(1) + "\"" + str3 + "\"" + matcher.group(3)));
            z = true;
        }
        matcher.appendTail(stringBuffer);
        if (!z) {
            if (stringBuffer.length() > 0 && stringBuffer.charAt(stringBuffer.length() - 1) != '\n') {
                stringBuffer.append('\n');
            }
            stringBuffer.append(str);
            stringBuffer.append(" \"");
            stringBuffer.append(str3);
            stringBuffer.append("\"\n");
        }
        return stringBuffer.toString();
    }

    public static Float pitch(String str) {
        return value(PITCH, str);
    }

    public static String withPitch(String str, float f) {
        return with(PITCH, "touch_pitch", str, String.valueOf(f));
    }

    public static void applyPitchInversion(File file, boolean z) throws IOException {
        File file2 = new File(file, "cfg/config.cfg");
        String str = read(file2);
        File file3 = new File(file, "cfg/" + TouchLayout.profileFile(str));
        File[] fileArr = file3.isFile() ? new File[]{file2, file3} : new File[]{file2};
        int length = fileArr.length;
        boolean z2 = false;
        for (int i = 0; i < length; i++) {
            File file4 = fileArr[i];
            String str2 = file4 == file2 ? str : read(file4);
            Float fPitch = pitch(str2);
            if (fPitch != null) {
                if (fPitch.floatValue() != 0.0f) {
                    if ((fPitch.floatValue() < 0.0f) != z) {
                        Storage.atomicText(file4, withPitch(str2, -fPitch.floatValue()));
                    }
                }
                z2 = true;
            }
        }
        if (z2 || !z) {
            return;
        }
        Storage.atomicText(file2, withPitch(str, -90.0f));
    }

    public static void applyTouchEnable(File file, boolean z) throws IOException {
        File file2 = new File(file, "cfg/.gmodvr_touch_enable_v1");
        String str = z ? "1\n" : "0\n";
        if (read(file2).equals(str)) {
            return;
        }
        File file3 = new File(file, "cfg/config.cfg");
        Storage.atomicText(file3, with(TOUCH_ENABLE, "touch_enable", read(file3), z ? "1" : "0"));
        Storage.atomicText(file2, str);
    }

    public static Float touchEnable(String str) {
        return value(TOUCH_ENABLE, str);
    }
}
