package com.gmodvr.flat;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.function.IntPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
final class AddonPresets {
    static final String COLLECTION_URL = "https://api.steampowered.com/ISteamRemoteStorage/GetCollectionDetails/v1/";
    static final String DISABLE = "disable";
    static final String ENABLE = "enable";
    static final String FILE = "settings/addonpresets.txt";
    static final long LIMIT = 16777216;
    static final String NOTHING = "";

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$isWorkshopSource$1(int i) {
        return i >= 48 && i <= 57;
    }

    private static int lower(char c) {
        return (c < 'A' || c > 'Z') ? c : c + ' ';
    }

    private AddonPresets() {
    }

    public static final class Preset {
        final List<String> disabled;
        final List<String> enabled;
        final String key;
        final String name;
        final String newAction;

        public Preset(String str, String str2, String str3, List<String> list, List<String> list2) {
            this.key = str;
            this.name = str2;
            this.newAction = str3 == null ? "" : str3;
            this.enabled = Collections.unmodifiableList(new ArrayList(list));
            this.disabled = Collections.unmodifiableList(new ArrayList(list2));
        }

        public Preset named(String str, String str2) {
            return new Preset(str, str, str2, this.enabled, this.disabled);
        }
    }

    public static final class Stored {
        final File file;
        final List<Preset> presets;
        final boolean unreadable;

        public Stored(File file, List<Preset> list, boolean z) {
            this.file = file;
            this.presets = Collections.unmodifiableList(new ArrayList(list));
            this.unreadable = z;
        }

        public Preset find(String str) {
            for (Preset preset : this.presets) {
                if (preset.key.equals(str)) {
                    return preset;
                }
            }
            return null;
        }
    }

    public static File source(File file, File file2) {
        File file3 = file == null ? null : new File(file, FILE);
        if (file3 != null && Files.exists(file3.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            return file3;
        }
        File file4 = new File(new File(file2, "garrysmod"), FILE);
        return (Files.exists(file4.toPath(), LinkOption.NOFOLLOW_LINKS) || file3 == null) ? file4 : file3;
    }

    public static Stored read(File file, File file2) throws IOException {
        File fileSource = source(file, file2);
        if (!Files.exists(fileSource.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            return new Stored(fileSource, Collections.emptyList(), false);
        }
        if (Files.isSymbolicLink(fileSource.toPath()) || !fileSource.isFile()) {
            throw new IOException("settings/addonpresets.txt is not a regular file");
        }
        if (fileSource.length() > LIMIT) {
            return new Stored(fileSource, Collections.emptyList(), true);
        }
        List<Preset> list = parse(new String(Files.readAllBytes(fileSource.toPath()), StandardCharsets.UTF_8));
        return list == null ? new Stored(fileSource, Collections.emptyList(), true) : new Stored(fileSource, list, false);
    }

    public static void write(File file, Collection<Preset> collection, Stored stored) throws IOException {
        File file2 = new File(file, FILE);
        File parentFile = file2.getParentFile();
        if (!parentFile.isDirectory() && !parentFile.mkdirs()) {
            throw new IOException("Cannot create " + parentFile);
        }
        if (stored != null && stored.unreadable && stored.file.equals(file2) && file2.isFile()) {
            Files.copy(file2.toPath(), new File(parentFile, file2.getName() + ".bad").toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        File file3 = new File(parentFile, "." + file2.getName() + ".tmp");
        Files.write(file3.toPath(), serialize(collection).getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        try {
            Files.move(file3.toPath(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.deleteIfExists(file3.toPath());
            throw e;
        }
    }

    public static List<Preset> upsert(Collection<Preset> collection, Preset preset) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Preset preset2 : collection) {
            linkedHashMap.put(preset2.key, preset2);
        }
        linkedHashMap.put(preset.key, preset);
        return sorted(linkedHashMap.values());
    }

    public static List<Preset> remove(Collection<Preset> collection, String str) {
        ArrayList arrayList = new ArrayList();
        for (Preset preset : collection) {
            if (!preset.key.equals(str)) {
                arrayList.add(preset);
            }
        }
        return arrayList;
    }

    public static List<Preset> parse(String str) {
        int i;
        Json json = Json.parse(str);
        if (json == null) {
            return null;
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (json.type == 5) {
            for (int i2 = 0; i2 < json.keys.size(); i2++) {
                Json json2 = json.values.get(i2);
                if (json2.type == 5) {
                    String str2 = json.keys.get(i2);
                    Json jsonFind = json2.find("name");
                    Json jsonFind2 = json2.find("newAction");
                    linkedHashMap.remove(str2);
                    linkedHashMap.put(str2, new Preset(str2, (jsonFind == null || !((i = jsonFind.type) == 3 || i == 2)) ? str2 : jsonFind.text, (jsonFind2 == null || jsonFind2.type != 3) ? "" : jsonFind2.text, ids(json2.find("enabled")), ids(json2.find("disabled"))));
                }
            }
        }
        return sorted(linkedHashMap.values());
    }

    public static String serialize(Collection<Preset> collection) {
        if (collection.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("{");
        boolean z = true;
        for (Preset preset : sorted(collection)) {
            if (!z) {
                sb.append(',');
            }
            string(sb, preset.key);
            sb.append(':');
            serialize(sb, preset);
            z = false;
        }
        sb.append('}');
        return sb.toString();
    }

    public static String serialize(Preset preset) {
        StringBuilder sb = new StringBuilder();
        serialize(sb, preset);
        return sb.toString();
    }

    private static void serialize(StringBuilder sb, Preset preset) {
        sb.append("{\"enabled\":");
        list(sb, preset.enabled);
        sb.append(",\"disabled\":");
        list(sb, preset.disabled);
        sb.append(",\"name\":");
        string(sb, preset.name);
        sb.append(",\"newAction\":");
        string(sb, preset.newAction);
        sb.append('}');
    }

    private static void list(StringBuilder sb, List<String> list) {
        sb.append('[');
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            string(sb, list.get(i));
        }
        sb.append(']');
    }

    private static void string(StringBuilder sb, String str) {
        sb.append('\"');
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt == '\f') {
                sb.append("\\f");
            } else if (cCharAt == '\r') {
                sb.append("\\r");
            } else if (cCharAt == '\"') {
                sb.append("\\\"");
            } else if (cCharAt == '\\') {
                sb.append("\\\\");
            } else {
                switch (cCharAt) {
                    case '\b':
                        sb.append("\\b");
                        break;
                    case '\t':
                        sb.append("\\t");
                        break;
                    case '\n':
                        sb.append("\\n");
                        break;
                    default:
                        if (cCharAt < ' ') {
                            sb.append(String.format(Locale.ROOT, "\\u%04x", Integer.valueOf(cCharAt)));
                        } else {
                            sb.append(cCharAt);
                        }
                        break;
                }
            }
        }
        sb.append('\"');
    }

    private static List<String> ids(Json json) {
        ArrayList arrayList = new ArrayList();
        if (json != null && json.type == 4) {
            for (Json json2 : json.values) {
                int i = json2.type;
                if (i == 3 || i == 2) {
                    arrayList.add(json2.text);
                }
            }
        }
        return arrayList;
    }

    public static List<Preset> sorted(Collection<Preset> collection) {
        ArrayList arrayList = new ArrayList(collection);
        arrayList.sort(new Comparator() { // from class: com.gmodvr.flat.AddonPresets$$ExternalSyntheticLambda1
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return AddonPresets.lambda$sorted$0((AddonPresets.Preset) obj, (AddonPresets.Preset) obj2);
            }
        });
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$sorted$0(Preset preset, Preset preset2) {
        int iMin = Math.min(preset.name.length(), preset2.name.length());
        for (int i = 0; i < iMin; i++) {
            int iLower = lower(preset.name.charAt(i));
            int iLower2 = lower(preset2.name.charAt(i));
            if (iLower != iLower2) {
                return iLower - iLower2;
            }
        }
        return preset.name.length() != preset2.name.length() ? preset.name.length() - preset2.name.length() : preset.key.compareTo(preset2.key);
    }

    public static String workshopId(GmodAddons.Addon addon) {
        if (addon.builtin || addon.serverCache) {
            return "";
        }
        Iterator<String> it = GmodAddons.mountKeys(addon).iterator();
        if (!it.hasNext()) {
            return "";
        }
        String next = it.next();
        return digits(next) ? next : "";
    }

    private static boolean digits(String str) {
        if (str.isEmpty()) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) < '0' || str.charAt(i) > '9') {
                return false;
            }
        }
        return !str.matches("0+");
    }

    public static final class Entry {
        final GmodAddons.Addon addon;
        final String id;

        public Entry(GmodAddons.Addon addon, String str) {
            this.addon = addon;
            this.id = str;
        }
    }

    public static List<Entry> entries(Collection<GmodAddons.Addon> collection) {
        ArrayList arrayList = new ArrayList();
        for (GmodAddons.Addon addon : collection) {
            String strWorkshopId = workshopId(addon);
            if (!strWorkshopId.isEmpty()) {
                arrayList.add(new Entry(addon, strWorkshopId));
            }
        }
        return arrayList;
    }

    public static Map<String, Boolean> installed(Collection<Entry> collection) {
        TreeMap treeMap = new TreeMap(new Comparator() { // from class: com.gmodvr.flat.AddonPresets$$ExternalSyntheticLambda3
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return AddonPresets.numeric((String) obj, (String) obj2);
            }
        });
        for (Entry entry : collection) {
            treeMap.merge(entry.id, Boolean.valueOf(entry.addon.enabled), new BiFunction() { // from class: com.gmodvr.flat.AddonPresets$$ExternalSyntheticLambda4
                @Override // java.util.function.BiFunction
                public final Object apply(Object obj, Object obj2) {
                    return Boolean.valueOf(Boolean.logicalOr(((Boolean) obj).booleanValue(), ((Boolean) obj2).booleanValue()));
                }
            });
        }
        return treeMap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int numeric(String str, String str2) {
        return str.length() != str2.length() ? str.length() - str2.length() : str.compareTo(str2);
    }

    public static Preset create(Collection<Entry> collection, String str, boolean z, boolean z2, String str2) {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (Map.Entry<String, Boolean> entry : installed(collection).entrySet()) {
            if (entry.getValue().booleanValue() && z) {
                arrayList.add(entry.getKey());
            }
            if (!entry.getValue().booleanValue() && z2) {
                arrayList2.add(entry.getKey());
            }
        }
        return new Preset(str, str, str2, arrayList, arrayList2);
    }

    public static final class Changes {
        final List<GmodAddons.Addon> enable = new ArrayList();
        final List<GmodAddons.Addon> disable = new ArrayList();
        final List<GmodAddons.Addon> blocked = new ArrayList();

        public int count() {
            return this.enable.size() + this.disable.size();
        }
    }

    public static Changes changes(Collection<Entry> collection, Preset preset, String str) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator<String> it = preset.disabled.iterator();
        while (it.hasNext()) {
            linkedHashMap.put(it.next(), Boolean.FALSE);
        }
        Iterator<String> it2 = preset.enabled.iterator();
        while (it2.hasNext()) {
            linkedHashMap.put(it2.next(), Boolean.TRUE);
        }
        Changes changes = new Changes();
        for (Entry entry : collection) {
            Boolean boolValueOf = (Boolean) linkedHashMap.get(entry.id);
            if (boolValueOf == null) {
                if (str != null && !str.isEmpty()) {
                    boolValueOf = Boolean.valueOf(ENABLE.equals(str));
                }
            }
            boolean zBooleanValue = boolValueOf.booleanValue();
            GmodAddons.Addon addon = entry.addon;
            if (zBooleanValue != addon.enabled) {
                if (addon.conflict) {
                    changes.blocked.add(addon);
                } else {
                    (boolValueOf.booleanValue() ? changes.enable : changes.disable).add(entry.addon);
                }
            }
        }
        return changes;
    }

    public static Set<String> missing(Collection<Entry> collection, Preset preset) {
        return missing(installed(collection), preset);
    }

    public static Set<String> missing(Map<String, Boolean> map, Preset preset) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        for (String str : preset.enabled) {
            if (!map.containsKey(str)) {
                linkedHashSet.add(str);
            }
        }
        for (String str2 : preset.disabled) {
            if (!map.containsKey(str2)) {
                linkedHashSet.add(str2);
            }
        }
        return linkedHashSet;
    }

    public static final class Download {
        final Set<Long> disabled;
        final List<Long> ids;
        final String title;

        public Download(String str, List<Long> list, Set<Long> set) {
            this.title = str;
            this.ids = Collections.unmodifiableList(list);
            this.disabled = Collections.unmodifiableSet(set);
        }
    }

    public static Download download(Collection<Entry> collection, Preset preset) {
        ArrayList arrayList = new ArrayList();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        HashSet hashSet = new HashSet(preset.enabled);
        HashSet hashSet2 = new HashSet();
        for (String str : missing(collection, preset)) {
            if (str.matches("[0-9]{1,20}")) {
                try {
                    long unsignedLong = Long.parseUnsignedLong(str);
                    if (unsignedLong != 0 && hashSet2.add(Long.valueOf(unsignedLong))) {
                        arrayList.add(Long.valueOf(unsignedLong));
                        if (!hashSet.contains(str)) {
                            linkedHashSet.add(Long.valueOf(unsignedLong));
                        }
                    }
                } catch (NumberFormatException unused) {
                }
            }
        }
        return new Download("Preset “" + preset.name + "”", arrayList, linkedHashSet);
    }

    public static boolean isWorkshopSource(String str) {
        return str.startsWith("http") || (!str.isEmpty() && str.chars().allMatch(new IntPredicate() { // from class: com.gmodvr.flat.AddonPresets$$ExternalSyntheticLambda0
            @Override // java.util.function.IntPredicate
            public final boolean test(int i) {
                return AddonPresets.lambda$isWorkshopSource$1(i);
            }
        }));
    }

    public static String workshopSourceId(String str) {
        Matcher matcher = Pattern.compile("https?://steamcommunity\\.com/sharedfiles/filedetails/\\?(?:.*)id=([0-9]+)(?:.*)").matcher(str);
        if (matcher.find()) {
            return matcher.group(1);
        }
        Matcher matcher2 = Pattern.compile("([0-9]+)").matcher(str);
        if (matcher2.find()) {
            return matcher2.group(1);
        }
        return null;
    }

    public static Preset importText(String str, String str2, String str3) {
        Json json = Json.parse(str);
        if (json == null) {
            return null;
        }
        if (json.type == 1 && "null".equals(json.text)) {
            return null;
        }
        return new Preset(str2, str2, str3, ids(json.find("enabled")), ids(json.find("disabled")));
    }

    public static Preset importCollection(List<String> list, String str, String str2) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return new Preset(str, str, str2, list, Collections.emptyList());
    }

    public static List<String> collectionChildren(String str) {
        Json json;
        Json jsonFind;
        Json jsonFind2;
        int i;
        ArrayList arrayList = new ArrayList();
        Json json2 = Json.parse(str);
        Json jsonFind3 = json2 == null ? null : json2.find("response");
        Json jsonFind4 = jsonFind3 != null ? jsonFind3.find("collectiondetails") : null;
        if (jsonFind4 != null && jsonFind4.type == 4 && !jsonFind4.values.isEmpty() && (jsonFind = (json = jsonFind4.values.get(0)).find("result")) != null && "1".equals(jsonFind.text) && (jsonFind2 = json.find("children")) != null && jsonFind2.type == 4) {
            ArrayList arrayList2 = new ArrayList();
            ArrayList arrayList3 = new ArrayList();
            for (Json json3 : jsonFind2.values) {
                Json jsonFind5 = json3.find("publishedfileid");
                if (jsonFind5 != null && ((i = jsonFind5.type) == 3 || i == 2)) {
                    if (digits(jsonFind5.text)) {
                        Json jsonFind6 = json3.find("sortorder");
                        double size = arrayList3.size();
                        if (jsonFind6 != null && jsonFind6.type == 2) {
                            try {
                                size = Double.parseDouble(jsonFind6.text);
                            } catch (NumberFormatException unused) {
                            }
                        }
                        arrayList2.add(new double[]{size, arrayList3.size()});
                        arrayList3.add(jsonFind5.text);
                    }
                }
            }
            arrayList2.sort(new Comparator() { // from class: com.gmodvr.flat.AddonPresets$$ExternalSyntheticLambda2
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return AddonPresets.lambda$collectionChildren$2((double[]) obj, (double[]) obj2);
                }
            });
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            Iterator it = arrayList2.iterator();
            while (it.hasNext()) {
                linkedHashSet.add((String) arrayList3.get((int) ((double[]) it.next())[1]));
            }
            arrayList.addAll(linkedHashSet);
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$collectionChildren$2(double[] dArr, double[] dArr2) {
        double d = dArr[0];
        double d2 = dArr2[0];
        return d != d2 ? Double.compare(d, d2) : Double.compare(dArr[1], dArr2[1]);
    }

    public static String collectionRequest(String str) {
        if (!digits(str)) {
            throw new IllegalArgumentException("Not a Workshop id: " + str);
        }
        return "collectioncount=1&publishedfileids%5B0%5D=" + str;
    }

    public static final class Json {
        static final int ARRAY = 4;
        static final int LITERAL = 1;
        static final int NUMBER = 2;
        static final int OBJECT = 5;
        static final int STRING = 3;
        int type;
        String text = "";
        final List<String> keys = new ArrayList();
        final List<Json> values = new ArrayList();

        public Json find(String str) {
            int size = this.keys.size();
            do {
                size--;
                if (this.type != 5 || size < 0) {
                    return null;
                }
            } while (!this.keys.get(size).equals(str));
            return this.values.get(size);
        }

        public static Json parse(String str) {
            if (str == null) {
                return null;
            }
            Reader reader = new Reader(str);
            Json json = new Json();
            if (!reader.value(json, 0)) {
                return null;
            }
            reader.space();
            if (reader.at == str.length()) {
                return json;
            }
            return null;
        }

        public static final class Reader {
            int at;
            final String s;

            public Reader(String str) {
                this.s = str;
            }

            public void space() {
                while (this.at < this.s.length()) {
                    char cCharAt = this.s.charAt(this.at);
                    if (cCharAt != ' ' && cCharAt != '\t' && cCharAt != '\n' && cCharAt != '\r') {
                        return;
                    } else {
                        this.at++;
                    }
                }
            }

            public boolean eat(char c) {
                space();
                if (this.at >= this.s.length() || this.s.charAt(this.at) != c) {
                    return false;
                }
                this.at++;
                return true;
            }

            public boolean value(Json json, int i) {
                space();
                if (this.at >= this.s.length() || i > 64) {
                    return false;
                }
                char cCharAt = this.s.charAt(this.at);
                if (cCharAt == '{' || cCharAt == '[') {
                    boolean z = cCharAt == '{';
                    json.type = z ? 5 : 4;
                    this.at++;
                    if (eat(z ? '}' : ']')) {
                        return true;
                    }
                    do {
                        if (z) {
                            space();
                            StringBuilder sb = new StringBuilder();
                            if (!string(sb) || !eat(':')) {
                                return false;
                            }
                            json.keys.add(sb.toString());
                        }
                        Json json2 = new Json();
                        if (!value(json2, i + 1)) {
                            return false;
                        }
                        json.values.add(json2);
                    } while (eat(','));
                    return eat(z ? '}' : ']');
                }
                if (cCharAt == '\"') {
                    json.type = 3;
                    StringBuilder sb2 = new StringBuilder();
                    if (!string(sb2)) {
                        return false;
                    }
                    json.text = sb2.toString();
                    return true;
                }
                if (cCharAt == '-' || (cCharAt >= '0' && cCharAt <= '9')) {
                    int i2 = this.at;
                    this.at = i2 + 1;
                    while (this.at < this.s.length() && "0123456789.eE+-".indexOf(this.s.charAt(this.at)) >= 0) {
                        this.at++;
                    }
                    json.type = 2;
                    json.text = this.s.substring(i2, this.at);
                    return true;
                }
                String[] strArr = {"true", "false", "null"};
                for (int i3 = 0; i3 < 3; i3++) {
                    String str = strArr[i3];
                    if (this.s.startsWith(str, this.at)) {
                        this.at += str.length();
                        json.type = 1;
                        json.text = str;
                        return true;
                    }
                }
                return false;
            }

            public boolean string(StringBuilder sb) {
                if (this.at < this.s.length() && this.s.charAt(this.at) == '\"') {
                    this.at++;
                    while (this.at < this.s.length()) {
                        String str = this.s;
                        int i = this.at;
                        this.at = i + 1;
                        char cCharAt = str.charAt(i);
                        if (cCharAt == '\"') {
                            return true;
                        }
                        if (cCharAt != '\\') {
                            sb.append(cCharAt);
                        } else {
                            if (this.at >= this.s.length()) {
                                return false;
                            }
                            String str2 = this.s;
                            int i2 = this.at;
                            this.at = i2 + 1;
                            char cCharAt2 = str2.charAt(i2);
                            if (cCharAt2 == '\"' || cCharAt2 == '/' || cCharAt2 == '\\') {
                                sb.append(cCharAt2);
                            } else if (cCharAt2 == 'b') {
                                sb.append('\b');
                            } else if (cCharAt2 == 'f') {
                                sb.append('\f');
                            } else if (cCharAt2 == 'n') {
                                sb.append('\n');
                            } else if (cCharAt2 == 'r') {
                                sb.append('\r');
                            } else if (cCharAt2 == 't') {
                                sb.append('\t');
                            } else {
                                if (cCharAt2 != 'u' || this.at + 4 > this.s.length()) {
                                    return false;
                                }
                                try {
                                    String str3 = this.s;
                                    int i3 = this.at;
                                    sb.append((char) Integer.parseInt(str3.substring(i3, i3 + 4), 16));
                                    this.at += 4;
                                } catch (NumberFormatException unused) {
                                    return false;
                                }
                            }
                        }
                    }
                }
                return false;
            }
        }
    }
}
