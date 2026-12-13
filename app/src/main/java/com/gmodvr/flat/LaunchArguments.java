package com.gmodvr.flat;

import android.app.ActivityManager;
import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
final class LaunchArguments {
    static final String ACTION_MAP = "map";
    static final String ACTION_MENU = "menu";
    static final String MODEL_TEXTURE_PRESSURE_CVAR = "mat_model_texture_pressure_lod";
    static final String MULTICORE_KEY = "multicore_rendering";
    static final String MULTICORE_OFF_ARG = "-multicore_off";
    static final String MUTE_FAILED_GRAB_KEY = "gmod_mute_failed_grab";
    static final String NPC_WALKTHROUGH_KEY = "gmod_npc_walkthrough";
    static final String START_AT_DEFAULT = "menu";
    static final String START_AT_KEY = "gmod_start_at";
    static final String START_AT_MAP = "map";
    static final String START_AT_MENU = "menu";
    static final String TEXTURE_MEMORY_GUARD_CVAR = "mat_texture_load_headroom";
    static final String TEXTURE_MEMORY_GUARD_KEY = "texture_memory_guard";
    static final String WALK_ANIM_KEY = "gmod_walk_anim";

    public static String[] withMulticore(String[] strArr, boolean z) {
        return z ? strArr : withExtra(strArr, MULTICORE_OFF_ARG);
    }

    public static String[] withTextureMemoryGuard(String[] strArr, boolean z) {
        return z ? strArr : withExtra(strArr, "+mat_texture_load_headroom 0 +mat_model_texture_pressure_lod 0");
    }

    public static String gameToggleArgs(boolean z, boolean z2, boolean z3) {
        StringBuilder sb = new StringBuilder();
        sb.append("+hlvr_disable_player_ally_collisions ");
        sb.append(z ? 2 : 0);
        sb.append(" +gmodvr_walk_anim ");
        sb.append(z2 ? 1 : 0);
        sb.append(" +snd_flat_mute_use_deny ");
        sb.append(z3 ? 1 : 0);
        return sb.toString();
    }

    public static String startAt(String str) {
        return ("map".equals(str) || "menu".equals(str)) ? str : "menu";
    }

    public static String startAction(String str) {
        return "map".equals(startAt(str)) ? "map" : "menu";
    }

    /* JADX WARN: Code duplicated, block: B:19:0x0038  */
    public static List<String> parse(String str) {
        ArrayList<String> arrayList = new ArrayList();
        StringBuilder sb = new StringBuilder();
        int length = 0;
        char c = 0;
        boolean z = false;
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt == 0 || (Character.isISOControl(cCharAt) && !Character.isWhitespace(cCharAt))) {
                throw new IllegalArgumentException("Remove control characters from the launch arguments.");
            }
            if (cCharAt != '\'' && cCharAt != '\"') {
                if (c == 0) {
                }
                sb.append(cCharAt);
                z = true;
            } else if (c == 0) {
                c = cCharAt;
                z = true;
            } else if (c == cCharAt) {
                c = 0;
            } else if (c == 0 || !Character.isWhitespace(cCharAt)) {
                sb.append(cCharAt);
                z = true;
            } else if (z) {
                arrayList.add(sb.toString());
                sb.setLength(0);
                z = false;
            }
        }
        if (c != 0) {
            throw new IllegalArgumentException("Close the quotation mark before saving.");
        }
        if (z) {
            arrayList.add(sb.toString());
        }
        for (String str2 : arrayList) {
            if (str2.indexOf(34) >= 0) {
                throw new IllegalArgumentException("Double quotes can group words, but cannot appear inside an argument.");
            }
            length += str2.getBytes(StandardCharsets.UTF_8).length + 3;
        }
        if (length > 1200 || arrayList.size() > 96) {
            throw new IllegalArgumentException("Use fewer launch arguments (up to 1,200 bytes / 96 words).");
        }
        return arrayList;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:34:0x006c  */
    public static String defaultMap(GameContentProfile gameContentProfile, String str) {
        byte b;
        if (gameContentProfile == null) {
            gameContentProfile = GameContentProfile.DEFAULT;
        }
        if ("host".equals(str) && "portal2".equals(gameContentProfile.id)) {
            return "mp_coop_start";
        }
        switch (gameContentProfile.id) {
            case "portal":
                b = 5;
                break;
            case "portal2":
                b = 6;
                break;
            case "ep1":
                b = 2;
                break;
            case "ep2":
                b = 3;
                break;
            case "hl2":
                b = 1;
                break;
            case "lostcoast":
                b = 4;
                break;
            case "garrysmod":
                b = 0;
                break;
            default:
                b = -1;
                break;
        }
        if (b == 0) {
            return "gm_construct";
        }
        if (b == 1) {
            return "d1_trainstation_01";
        }
        if (b == 2) {
            return "ep1_citadel_00";
        }
        if (b == 3) {
            return "ep2_outland_01";
        }
        if (b == 4) {
            return "d2_lostcoast";
        }
        if (b == 5) {
            return "testchmb_a_00";
        }
        return "sp_a1_intro1";
    }

    public static String[] build(GameContentProfile gameContentProfile, int i, int i2, String str, String str2, String str3) {
        return build(gameContentProfile, i, i2, str, str2, str3, false, 0);
    }

    public static String[] build(GameContentProfile gameContentProfile, int i, int i2, String str, String str2, String str3, boolean z) {
        return build(gameContentProfile, i, i2, str, str2, str3, z, 0);
    }

    public static int heapSizeMB(Context context) {
        ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        if (activityManager == null) {
            return 512;
        }
        activityManager.getMemoryInfo(memoryInfo);
        return (int) Math.max(256L, Math.min(1536L, (memoryInfo.availMem / 1048576) - 768));
    }

    public static boolean lowRamDevice(Context context) {
        ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
        return activityManager != null && activityManager.isLowRamDevice();
    }

    public static String[] build(GameContentProfile gameContentProfile, int i, int i2, String str, String str2, String str3, boolean z, int i3) {
        return build(gameContentProfile, i, i2, str, str2, str3, z, i3, false);
    }

    public static String[] build(GameContentProfile gameContentProfile, int i, int i2, String str, String str2, String str3, File file, int i3, boolean z) {
        return build(gameContentProfile, i, i2, str, str2, str3, (file == null || savedVideoSize(file) == null) ? false : true, i3, z);
    }

    public static String[] build(GameContentProfile gameContentProfile, int i, int i2, String str, String str2, String str3, boolean z, int i3, boolean z2) {
        int i4;
        List<String> list = parse(str3);
        if ("workshop".equals(str)) {
            int i5 = 0;
            while (i5 < list.size()) {
                if (Arrays.asList("+map", "+load", "+connect").contains(list.get(i5).toLowerCase(Locale.ROOT))) {
                    list.remove(i5);
                    while (i5 < list.size() && !list.get(i5).startsWith("+") && !list.get(i5).startsWith("-")) {
                        list.remove(i5);
                    }
                } else if (list.get(i5).equalsIgnoreCase("-nocustom")) {
                    list.remove(i5);
                } else {
                    i5++;
                }
            }
        }
        GameContentProfile gameContentProfile2 = GameContentProfile.DEFAULT;
        String str4 = gameContentProfile2.gameDir;
        if (gameContentProfile != null && gameContentProfile != gameContentProfile2) {
            throw new IllegalArgumentException("This build supports " + gameContentProfile2.displayName + " only.");
        }
        for (int i6 = 0; i6 < list.size(); i6++) {
            if ("-game".equalsIgnoreCase(list.get(i6)) && ((i4 = i6 + 1) == list.size() || !str4.equals(list.get(i4)))) {
                throw new IllegalArgumentException("This build supports -game " + str4 + " only.");
            }
        }
        ArrayList arrayList = new ArrayList();
        defaults(arrayList, list, "-game", gameContentProfile != null ? gameContentProfile.gameDir : GameContentProfile.DEFAULT.gameDir);
        boolean zEquals = "garrysmod".equals((gameContentProfile != null ? gameContentProfile : GameContentProfile.DEFAULT).id);
        if (zEquals) {
            defaults(arrayList, list, "-steam");
        } else {
            defaults(arrayList, list, "-nosteam");
            defaults(arrayList, list, "-insecure");
        }
        Iterator it = Arrays.asList("-nouserclip", "-novid", "-hushasserts").iterator();
        while (it.hasNext()) {
            defaults(arrayList, list, (String) it.next());
        }
        if (gameContentProfile != null && "garrysmod".equals(gameContentProfile.id)) {
            defaults(arrayList, list, "-mobile");
            if (i3 > 0) {
                defaults(arrayList, list, "-heapsize", Integer.toString(i3));
            }
        }
        if (!list.contains("-windowed") && !list.contains("-window") && !list.contains("-sw")) {
            defaults(arrayList, list, "-fullscreen");
        }
        if (!z) {
            if (!list.contains("-width")) {
                defaults(arrayList, list, "-w", Integer.toString(i));
            }
            if (!list.contains("-height")) {
                defaults(arrayList, list, "-h", Integer.toString(i2));
            }
        }
        arrayList.add("+exec");
        arrayList.add("android_settings.cfg");
        if (zEquals && z2) {
            defaults(arrayList, list, "+datacachesize", "128");
        }
        boolean z3 = list.contains("+map") || list.contains("+load") || list.contains("+connect");
        if ("host".equals(str) && !z3) {
            defaults(arrayList, list, "+maxplayers", (gameContentProfile == null || !"garrysmod".equals(gameContentProfile.id)) ? "2" : "8");
            defaults(arrayList, list, "+sv_lan", "1");
        }
        arrayList.addAll(list);
        if (!z3) {
            if ("map".equals(str) || "workshop".equals(str) || ("host".equals(str) && str2 != null)) {
                if (str2 == null || !str2.matches("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*")) {
                    throw new IllegalArgumentException("Choose a valid starting map for this mod.");
                }
                arrayList.add("+map");
                arrayList.add(str2);
            } else if ("load".equals(str) && str2 != null && str2.matches("[A-Za-z0-9_/-]+") && !str2.contains("..")) {
                arrayList.add("+load");
                arrayList.add(str2);
            } else if ("connect".equals(str) && str2 != null && str2.matches("[A-Za-z0-9.:-]{1,253}")) {
                arrayList.add("+connect");
                arrayList.add(str2);
            } else if (!"menu".equals(str)) {
                arrayList.add("+map");
                arrayList.add(defaultMap(gameContentProfile, str));
            }
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static String[] build(int i, int i2, String str, String str2, String str3) {
        return build(GameContentProfile.DEFAULT, i, i2, str, str2, str3);
    }

    public static List<String> splitExtra(String str) {
        ArrayList arrayList = new ArrayList();
        if (str == null) {
            return arrayList;
        }
        for (String str2 : str.trim().split("\\s+")) {
            if (!str2.isEmpty()) {
                arrayList.add(str2);
            }
        }
        return arrayList;
    }

    public static String[] withExtra(String[] strArr, String str) {
        List<String> listSplitExtra = splitExtra(str);
        if (listSplitExtra.isEmpty()) {
            return strArr;
        }
        ArrayList arrayList = new ArrayList(Arrays.asList(strArr));
        int size = arrayList.size();
        if (size >= 2 && Arrays.asList("+map", "+load", "+connect").contains(arrayList.get(size - 2))) {
            size -= 2;
        }
        arrayList.addAll(size, listSplitExtra);
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static String[] withPlayerName(String[] strArr, String str) {
        return withPlayerName(strArr, str, false);
    }

    public static String[] withPlayerName(String[] strArr, String str, boolean z) {
        if (str == null && !z) {
            return strArr;
        }
        if (str != null) {
            PlayerName.validate(str);
        }
        ArrayList arrayList = new ArrayList(Arrays.asList(strArr));
        int i = 0;
        while (str != null && i < arrayList.size()) {
            if ("+name".equalsIgnoreCase((String) arrayList.get(i))) {
                arrayList.remove(i);
                while (i < arrayList.size() && !((String) arrayList.get(i)).startsWith("+") && !((String) arrayList.get(i)).startsWith("-")) {
                    arrayList.remove(i);
                }
            } else {
                i++;
            }
        }
        int size = arrayList.size();
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            if (Arrays.asList("+map", "+load", "+connect").contains(((String) arrayList.get(i2)).toLowerCase(Locale.ROOT))) {
                size = i2;
                break;
            }
        }
        arrayList.addAll(size, Arrays.asList("+exec", "android_player_name.cfg"));
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static String[] withLanguage(String[] strArr, String str) {
        if (str == null || str.isEmpty() || !SteamLanguages.known(str)) {
            return strArr;
        }
        ArrayList arrayList = new ArrayList(Arrays.asList(strArr));
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            if ("-language".equalsIgnoreCase((String) it.next())) {
                return strArr;
            }
        }
        int size = arrayList.size();
        for (int i = 0; i < arrayList.size(); i++) {
            if (((String) arrayList.get(i)).startsWith("+")) {
                size = i;
                break;
            }
        }
        arrayList.addAll(size, Arrays.asList("-language", str));
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static int[] requestedSize(String[] strArr) {
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        while (strArr != null) {
            int i4 = i + 1;
            if (i4 >= strArr.length) {
                break;
            }
            String str = strArr[i];
            try {
                if (str.equals("-w") || str.equals("-width")) {
                    i2 = Integer.parseInt(strArr[i4]);
                } else if (str.equals("-h") || str.equals("-height")) {
                    i3 = Integer.parseInt(strArr[i4]);
                }
            } catch (NumberFormatException unused) {
            }
            i = i4;
        }
        if (i2 < 320 || i3 < 240) {
            return null;
        }
        return new int[]{i2, i3};
    }

    public static int[] savedVideoSize(File file) {
        try {
            String str = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            String[][] strArr = {new String[]{"ScreenWidth", "ScreenHeight"}, new String[]{"setting\\.defaultres", "setting\\.defaultresheight"}};
            for (int i = 0; i < 2; i++) {
                String[] strArr2 = strArr[i];
                Matcher matcher = Pattern.compile("\"" + strArr2[0] + "\"\\s+\"(\\d+)\"", 2).matcher(str);
                Matcher matcher2 = Pattern.compile("\"" + strArr2[1] + "\"\\s+\"(\\d+)\"", 2).matcher(str);
                if (matcher.find() && matcher2.find()) {
                    int i2 = Integer.parseInt(matcher.group(1));
                    int i3 = Integer.parseInt(matcher2.group(1));
                    if (i2 < 320 || i3 < 240) {
                        return null;
                    }
                    return new int[]{i2, i3};
                }
            }
        } catch (IOException | NumberFormatException unused) {
        }
        return null;
    }

    public static int[] renderSize(String[] strArr, File file) {
        int[] iArrRequestedSize = requestedSize(strArr);
        return (iArrRequestedSize == null && file != null && file.isFile()) ? savedVideoSize(file) : iArrRequestedSize;
    }

    private static void defaults(List<String> list, List<String> list2, String... strArr) {
        if (list2.contains(strArr[0])) {
            return;
        }
        list.addAll(Arrays.asList(strArr));
    }
}
