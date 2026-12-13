package com.gmodvr.flat;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
final class AddonIconSource {
    static final int ATTEMPTS = 6;
    static final int DETAILS_BATCH = 100;
    static final String DETAILS_URL = "https://api.steampowered.com/ISteamRemoteStorage/GetPublishedFileDetails/v1/";
    static final long IMAGE_LIMIT = 4194304;
    private static final int SPAWNICON_WALK_LIMIT = 2000;

    public interface Decoder<T> {
        T decode(String str, byte[] bArr);
    }

    private AddonIconSource() {
    }

    public static int rank(String str) {
        String lowerCase = str.replace('\\', '/').toLowerCase(Locale.ROOT);
        boolean zEndsWith = lowerCase.endsWith(".png");
        boolean z = lowerCase.endsWith(".jpg") || lowerCase.endsWith(".jpeg");
        boolean zEndsWith2 = lowerCase.endsWith(".vtf");
        if (inside(lowerCase, "maps/thumb/") && (zEndsWith || z)) {
            return 0;
        }
        if (inside(lowerCase, "maps/") && zEndsWith) {
            return 1;
        }
        if (inside(lowerCase, "materials/entities/") && zEndsWith) {
            return 2;
        }
        if (inside(lowerCase, "materials/vgui/entities/") && zEndsWith) {
            return 3;
        }
        if (inside(lowerCase, "materials/vgui/entities/") && zEndsWith2) {
            return 4;
        }
        return (lowerCase.startsWith("materials/spawnicons/") && zEndsWith) ? 5 : -1;
    }

    private static boolean inside(String str, String str2) {
        return str.startsWith(str2) && str.indexOf(47, str2.length()) < 0 && str.length() > str2.length();
    }

    public static <T> T find(File file, Decoder<T> decoder) {
        if (Files.isSymbolicLink(file.toPath())) {
            return null;
        }
        if (file.isFile()) {
            return (T) fromArchive(file, decoder);
        }
        T t = (T) fromFolder(file, decoder);
        if (t != null) {
            return t;
        }
        File[] fileArrListFiles = file.listFiles(new FilenameFilter() { // from class: com.gmodvr.flat.AddonIconSource$$ExternalSyntheticLambda1
            @Override // java.io.FilenameFilter
            public final boolean accept(File file2, String str) {
                return AddonIconSource.lambda$find$0(file2, str);
            }
        });
        if (fileArrListFiles == null) {
            return null;
        }
        Arrays.sort(fileArrListFiles);
        for (File file2 : fileArrListFiles) {
            T t2 = (T) fromArchive(file2, decoder);
            if (t2 != null) {
                return t2;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$find$0(File file, String str) {
        return GmaArchive.isArchiveName(str);
    }

    private static <T> T fromFolder(File file, Decoder<T> decoder) {
        HashMap map = new HashMap();
        String[] strArr = {"maps/thumb", "maps", "materials/entities", "materials/vgui/entities"};
        int i = 0;
        int i2 = 0;
        while (true) {
            if (i2 >= 4) {
                break;
            }
            String str = strArr[i2];
            File fileChild = child(file, str);
            String[] list = fileChild != null ? fileChild.list() : null;
            if (list != null) {
                for (String str2 : list) {
                    String str3 = str + "/" + str2.toLowerCase(Locale.ROOT);
                    if (rank(str3) >= 0) {
                        map.putIfAbsent(str3, new File(fileChild, str2));
                    }
                }
            }
            i2++;
        }
        File fileChild2 = child(file, "materials/spawnicons");
        if (fileChild2 != null) {
            ArrayDeque arrayDeque = new ArrayDeque();
            arrayDeque.add(new Object[]{"materials/spawnicons", fileChild2});
            int i3 = 0;
            int i4 = 0;
            while (!arrayDeque.isEmpty()) {
                int i5 = SPAWNICON_WALK_LIMIT;
                if (i3 >= SPAWNICON_WALK_LIMIT || i4 >= 6) {
                    break;
                }
                Object[] objArr = (Object[]) arrayDeque.poll();
                File file2 = (File) objArr[1];
                String[] list2 = file2.list();
                if (list2 != null) {
                    Arrays.sort(list2);
                    int length = list2.length;
                    int i6 = i;
                    while (i6 < length) {
                        String str4 = list2[i6];
                        i3++;
                        if (i3 > i5) {
                            break;
                        }
                        String str5 = objArr[i] + "/" + str4.toLowerCase(Locale.ROOT);
                        File file3 = new File(file2, str4);
                        if (!Files.isSymbolicLink(file3.toPath())) {
                            if (rank(str5) >= 0) {
                                map.putIfAbsent(str5, file3);
                                i4++;
                            } else if (str4.indexOf(46) < 0 && file3.isDirectory()) {
                                arrayDeque.add(new Object[]{str5, file3});
                            }
                        }
                        i6++;
                        i = 0;
                        i5 = SPAWNICON_WALK_LIMIT;
                    }
                    i = 0;
                }
            }
        }
        ArrayList<String> arrayList = new ArrayList(map.keySet());
        sort(arrayList);
        int i7 = 0;
        for (String str6 : arrayList) {
            File file4 = (File) map.get(str6);
            if (!Files.isSymbolicLink(file4.toPath()) && file4.isFile() && file4.length() <= IMAGE_LIMIT) {
                int i8 = i7 + 1;
                if (i7 >= 6) {
                    break;
                }
                try {
                    try {
                        T tDecode = decoder.decode(str6, Files.readAllBytes(file4.toPath()));
                        if (tDecode != null) {
                            return tDecode;
                        }
                    } catch (IOException | RuntimeException unused) {
                    }
                } catch (IOException | RuntimeException unused2) {
                }
                i7 = i8;
            }
        }
        return null;
    }

    private static File child(File file, String str) {
        for (String str2 : str.split("/")) {
            File file2 = new File(file, str2);
            if (!file2.isDirectory() || Files.isSymbolicLink(file2.toPath())) {
                File[] fileArrListFiles = file.listFiles();
                if (fileArrListFiles == null) {
                    file = null;
                    break;
                }
                int length = fileArrListFiles.length;
                int i = 0;
                while (true) {
                    if (i >= length) {
                        file = null;
                        break;
                    }
                    File file3 = fileArrListFiles[i];
                    if (file3.getName().equalsIgnoreCase(str2) && file3.isDirectory() && !Files.isSymbolicLink(file3.toPath())) {
                        file = file3;
                        break;
                    }
                    i++;
                }
            } else {
                file = file2;
            }
            if (file == null) {
                return null;
            }
        }
        return file;
    }

    private static <T> T fromArchive(File file, Decoder<T> decoder) {
        try {
            if (file.length() >= 5 && GmaArchive.format(file) == GmaArchive.Format.RAW) {
                GmaArchive.Info info = GmaArchive.readInfo(file);
                HashMap map = new HashMap();
                ArrayList arrayList = new ArrayList();
                for (GmaArchive.Entry entry : info.entries) {
                    if (rank(entry.archivePath) >= 0) {
                        long j = entry.size;
                        if (j > 0 && j <= IMAGE_LIMIT && map.putIfAbsent(entry.archivePath, entry) == null) {
                            arrayList.add(entry.archivePath);
                        }
                    }
                }
                sort(arrayList);
                RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r");
                for (int i = 0; i < Math.min(6, arrayList.size()); i++) {
                    try {
                        GmaArchive.Entry entry2 = (GmaArchive.Entry) map.get(arrayList.get(i));
                        byte[] bArr = new byte[(int) entry2.size];
                        randomAccessFile.seek(info.dataStart + entry2.offset);
                        randomAccessFile.readFully(bArr);
                        try {
                            T tDecode = decoder.decode(entry2.archivePath, bArr);
                            if (tDecode != null) {
                                randomAccessFile.close();
                                return tDecode;
                            }
                        } catch (RuntimeException unused) {
                        }
                    } catch (Throwable th) {
                        try {
                            randomAccessFile.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                }
                randomAccessFile.close();
            }
        } catch (IOException | RuntimeException unused2) {
        }
        return null;
    }

    private static void sort(List<String> list) {
        list.sort(new Comparator() { // from class: com.gmodvr.flat.AddonIconSource$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return AddonIconSource.lambda$sort$1((String) obj, (String) obj2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$sort$1(String str, String str2) {
        int iCompare = Integer.compare(rank(str), rank(str2));
        return iCompare != 0 ? iCompare : str.compareToIgnoreCase(str2);
    }

    public static String workshopId(GmodAddons.Addon addon) {
        if (addon.builtin) {
            return "";
        }
        GmodAddons.Kind kind = addon.kind;
        if (kind == GmodAddons.Kind.WORKSHOP) {
            return plausibleId(addon.id) ? addon.id : "";
        }
        GmodAddons.Kind kind2 = GmodAddons.Kind.LOCAL_GMA;
        String strArchiveStem = kind == kind2 ? GmaArchive.archiveStem(addon.id) : addon.id;
        if (plausibleId(strArchiveStem)) {
            return strArchiveStem;
        }
        if (addon.kind != kind2) {
            return "";
        }
        String strSubstring = strArchiveStem.substring(strArchiveStem.lastIndexOf(95) + 1);
        return plausibleId(strSubstring) ? strSubstring : "";
    }

    public static boolean plausibleId(String str) {
        return (str == null || !str.matches("[0-9]{6,20}") || str.matches("0+")) ? false : true;
    }

    public static String detailsRequest(List<String> list) {
        StringBuilder sb = new StringBuilder("itemcount=");
        sb.append(list.size());
        for (int i = 0; i < list.size(); i++) {
            if (!plausibleId(list.get(i))) {
                throw new IllegalArgumentException("Not a Workshop id: " + list.get(i));
            }
            sb.append("&publishedfileids%5B");
            sb.append(i);
            sb.append("%5D=");
            sb.append(list.get(i));
        }
        return sb.toString();
    }

    public static Map<String, String> previews(String str) throws JSONException {
        HashMap map = new HashMap();
        JSONArray jSONArrayOptJSONArray = new JSONObject(str).getJSONObject("response").optJSONArray("publishedfiledetails");
        if (jSONArrayOptJSONArray == null) {
            return map;
        }
        for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
            JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
            if (jSONObjectOptJSONObject != null) {
                String strOptString = jSONObjectOptJSONObject.optString("publishedfileid", "");
                if (plausibleId(strOptString)) {
                    String strOptString2 = jSONObjectOptJSONObject.optInt("result", 0) == 1 ? jSONObjectOptJSONObject.optString("preview_url", "") : "";
                    map.put(strOptString, allowedImage(strOptString2) ? strOptString2 : "");
                }
            }
        }
        return map;
    }

    public static boolean allowedImage(String str) {
        if (str == null || !str.startsWith("https://")) {
            return false;
        }
        try {
            URI uri = new URI(str);
            String lowerCase = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            if (uri.getUserInfo() == null && uri.getPort() == -1) {
                return lowerCase.endsWith(".steamusercontent.com") || lowerCase.endsWith(".steamstatic.com") || lowerCase.endsWith(".steamcontent.com") || lowerCase.endsWith(".akamaihd.net");
            }
            return false;
        } catch (URISyntaxException unused) {
            return false;
        }
    }

    public static String thumbnail(String str, int i) {
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append(str.indexOf(63) < 0 ? "?" : "&");
        sb.append("imw=");
        sb.append(i);
        sb.append("&imh=");
        sb.append(i);
        sb.append("&ima=fit&impolicy=Letterbox&letterbox=false");
        return sb.toString();
    }

    public static String typeName(JSONObject jSONObject) {
        String strType = type(jSONObject);
        strType.hashCode();
        switch (strType) {
            case "effects":
                return "Effects";
            case "gamemode":
                return "Gamemode";
            case "weapon":
                return "Weapon";
            case "map":
                return "Map";
            case "npc":
                return "NPC";
            case "dupe":
                return "Dupe";
            case "save":
                return "Save";
            case "tool":
                return "Tool";
            case "model":
                return "Model";
            case "servercontent":
                return "Server content";
            case "vehicle":
                return "Vehicle";
            default:
                return "";
        }
    }

    public static String tileLabel(JSONObject jSONObject, String str) {
        String strType = type(jSONObject);
        strType.hashCode();
        switch (strType) {
            case "effects":
                return "FX";
            case "gamemode":
                return "GM";
            case "weapon":
                return "WPN";
            case "map":
                return "MAP";
            case "npc":
                return "NPC";
            case "dupe":
                return "DUPE";
            case "save":
                return "SAVE";
            case "tool":
                return "TOOL";
            case "model":
                return "MDL";
            case "servercontent":
                return "SRV";
            case "vehicle":
                return "CAR";
            default:
                return initial(str);
        }
    }

    public static String initial(String str) {
        if (str != null) {
            int iCharCount = 0;
            while (iCharCount < str.length()) {
                int iCodePointAt = str.codePointAt(iCharCount);
                if (Character.isLetterOrDigit(iCodePointAt)) {
                    return new String(Character.toChars(Character.toUpperCase(iCodePointAt)));
                }
                iCharCount += Character.charCount(iCodePointAt);
            }
            return "+";
        }
        return "+";
    }

    public static int hue(String str, String str2) {
        str.hashCode();
        switch (str) {
            case "FX":
                return 175;
            case "GM":
                return 330;
            case "CAR":
                return 205;
            case "COL":
            case "DIR":
            case "MIX":
            case "SRV":
            case "VPK":
                return -1;
            case "MAP":
                return 135;
            case "MDL":
                return 228;
            case "NPC":
                return 285;
            case "WPN":
                return 18;
            case "DUPE":
            case "SAVE":
                return 95;
            case "TOOL":
                return 48;
            default:
                if (str2 != null) {
                    str = str2.toLowerCase(Locale.ROOT);
                }
                return Math.floorMod(str.hashCode(), 360);
        }
    }

    private static String type(JSONObject jSONObject) {
        if (jSONObject == null) {
            return "";
        }
        String lowerCase = jSONObject.optString("type", "").trim().toLowerCase(Locale.ROOT);
        if (!typeKnown(lowerCase)) {
            lowerCase = "";
        }
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("tags");
        if (lowerCase.isEmpty() && jSONArrayOptJSONArray != null) {
            for (int i = 0; i < jSONArrayOptJSONArray.length() && lowerCase.isEmpty(); i++) {
                String strReplace = jSONArrayOptJSONArray.optString(i, "").trim().toLowerCase(Locale.ROOT).replace(" ", "");
                if (typeKnown(strReplace)) {
                    lowerCase = strReplace;
                }
            }
        }
        return lowerCase;
    }

    private static boolean typeKnown(String str) {
        str.hashCode();
        switch (str) {
            case "effects":
            case "gamemode":
            case "weapon":
            case "map":
            case "npc":
            case "dupe":
            case "save":
            case "tool":
            case "model":
            case "servercontent":
            case "vehicle":
                return true;
            default:
                return false;
        }
    }
}
