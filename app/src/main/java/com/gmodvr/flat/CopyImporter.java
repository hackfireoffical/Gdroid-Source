package com.gmodvr.flat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/* JADX INFO: loaded from: classes.dex */
final class CopyImporter {
    private long completed;
    private final ArrayList<Item> items;
    private long lastUpdate;
    private final GameContentProfile profile;
    private final MoveImporter.Progress progress;
    private final Source source;
    private long total;
    private boolean unknown;

    public interface Source {
        String identity();

        List<Entry> list(String str) throws IOException;

        InputStream open(String str) throws IOException;

        String root();
    }

    public static final class Entry {
        final boolean directory;
        final String id;
        final long modified;
        final String name;
        final long size;

        public Entry(String str, String str2, boolean z, long j, long j2) {
            this.id = str;
            this.name = str2;
            this.directory = z;
            this.size = j;
            this.modified = j2;
        }
    }

    public static final class Item {
        final Entry entry;
        final String path;

        public Item(Entry entry, String str) {
            this.entry = entry;
            this.path = str;
        }

        public String stamp() {
            return CopyImporter.encode(this.path) + " " + CopyImporter.encode(this.entry.id) + " " + this.entry.size + " " + this.entry.modified;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String encode(String str) {
        return Base64.getEncoder().encodeToString(str.getBytes(StandardCharsets.UTF_8));
    }

    public static File staging(File file) {
        return new File(file.getParentFile(), ".sourceandroid-copy-" + file.getName());
    }

    public static void discard(File file) throws IOException {
        File canonicalFile = file.getCanonicalFile();
        File fileStaging = staging(canonicalFile);
        if (fileStaging.exists()) {
            File file2 = new File(canonicalFile, ".sourceandroid-move/.plan");
            if (file2.isFile()) {
                List<String> allLines = Files.readAllLines(file2.toPath(), StandardCharsets.UTF_8);
                if (!allLines.isEmpty() && allLines.get(0).equals(fileStaging.getPath())) {
                    throw new IOException("This copy is already being installed. Select the same source folder to finish it.");
                }
            }
            Storage.delete(fileStaging);
        }
    }

    public CopyImporter(Source source, MoveImporter.Progress progress) {
        this(GameContentProfile.DEFAULT, source, progress);
    }

    public CopyImporter(GameContentProfile gameContentProfile, Source source, MoveImporter.Progress progress) {
        this.items = new ArrayList<>();
        this.profile = gameContentProfile == null ? GameContentProfile.DEFAULT : gameContentProfile;
        this.source = source;
        this.progress = progress;
    }

    private void report(String str, int i, boolean z) throws IOException {
        long jNanoTime = System.nanoTime();
        if (z || jNanoTime - this.lastUpdate > 250000000) {
            this.lastUpdate = jNanoTime;
            this.progress.update(str, i);
        }
    }

    private List<Entry> children(String str) throws IOException {
        List<Entry> list = this.source.list(str);
        HashSet hashSet = new HashSet();
        for (Entry entry : list) {
            String str2 = entry.name;
            if (str2 == null || str2.isEmpty() || entry.name.equals(".") || entry.name.equals("..") || entry.name.contains("/") || entry.name.contains("\\") || entry.name.indexOf(0) >= 0 || !hashSet.add(entry.name)) {
                throw new IOException("Invalid or duplicate filename in selected folder.");
            }
        }
        return list;
    }

    private Map<String, Entry> gameFolders() throws IOException {
        String str;
        HashMap map = new HashMap();
        Source source = this.source;
        for (Entry entry : source.list(source.root())) {
            if (entry.directory && (str = entry.name) != null && GameFolder.destination(str) != null && map.put(entry.name, entry) != null) {
                throw new IOException("Duplicate game folder in selected folder: " + entry.name);
            }
        }
        TreeMap treeMap = new TreeMap();
        for (String str2 : GameFolder.select(map.keySet())) {
            treeMap.put(GameFolder.destination(str2), (Entry) map.get(str2));
        }
        return treeMap;
    }

    private void scan(String str, String str2, int i) throws IOException {
        if (i > 32) {
            throw new IOException("Selected folders are nested too deeply.");
        }
        report("Scanning files · " + this.items.size() + " found…", -1, false);
        for (Entry entry : children(str)) {
            String str3 = str2 + "/" + entry.name;
            if (entry.directory) {
                scan(entry.id, str3, 1 + i);
            } else {
                if (this.items.size() >= 200000) {
                    throw new IOException("Too many files in selected folder.");
                }
                this.items.add(new Item(entry, str3));
                long j = entry.size;
                if (j < 0) {
                    this.unknown = true;
                } else {
                    this.total = Math.addExact(this.total, j);
                }
            }
        }
    }

    private boolean has(String str) {
        for (Item item : this.items) {
            if (item.path.equals(str) && item.entry.size != 0) {
                return true;
            }
        }
        return false;
    }

    private void checkGarrysMod(File file) throws IOException {
        if (!has("garrysmod/gameinfo.txt")) {
            throw new IOException("Missing core game file: garrysmod/gameinfo.txt");
        }
        Iterator<Item> it = this.items.iterator();
        boolean z = false;
        while (it.hasNext()) {
            if (it.next().path.startsWith("hl2/")) {
                z = true;
            }
        }
        Iterator<String> it2 = GameFolder.GMOD_HL2_PACKS.iterator();
        while (it2.hasNext()) {
            String str = it2.next() + "_dir.vpk";
            File file2 = new File(file, "hl2/" + str);
            if (!has("sourceengine/" + str)) {
                if (!has("hl2/" + str) && (z || file2.length() == 0)) {
                    throw new IOException("Missing core game file: sourceengine/" + str);
                }
            }
        }
    }

    /* JADX WARN: Bottom block not found for handler: all -> 0x03cb */
    /* JADX WARN: Code duplicated, block: B:154:0x0422 A[Catch: all -> 0x0484, TryCatch #1 {all -> 0x0484, blocks: (B:151:0x0417, B:152:0x0419, B:154:0x0422, B:159:0x0472, B:158:0x0454), top: B:213:0x0417, outer: #3 }] */
    /* JADX WARN: Code duplicated, block: B:156:0x044a  */
    /* JADX WARN: Code duplicated, block: B:158:0x0454 A[Catch: all -> 0x0484, TryCatch #1 {all -> 0x0484, blocks: (B:151:0x0417, B:152:0x0419, B:154:0x0422, B:159:0x0472, B:158:0x0454), top: B:213:0x0417, outer: #3 }] */
    /* JADX WARN: Code duplicated, block: B:255:0x0487 A[EDGE_INSN: B:255:0x0487->B:163:0x0487 BREAK  A[LOOP:8: B:152:0x0419->B:160:0x0475], SYNTHETIC] */
    /* JADX WARN: Code restructure failed: missing block: B:274:?, code lost:
    
        throw r0;
     */
    /* JADX WARN: Instruction removed from duplicated block: B:154:0x0422, please report this as an issue */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void copy(File file) throws IOException {
        int i;
        File file2;
        String str;
        String str2;
        String str3;
        File file3;
        String str4;
        File file4;
        String str5;
        Iterator<ContentComponent> it;
        boolean z;
        boolean z2;
        Iterator<Item> it2;
        String str6;
        InputStream inputStreamOpen;
        FileOutputStream fileOutputStream;
        byte[] bArr;
        int i2;
        HashMap map;
        int iMin;
        Iterator it3;
        String str7;
        String str8;
        String str9;
        File canonicalFile = file.getCanonicalFile();
        File fileStaging = staging(canonicalFile);
        String str10 = ".copy-origin";
        File file5 = new File(fileStaging, ".copy-origin");
        String str11 = ".copy-ready";
        File file6 = new File(fileStaging, ".copy-ready");
        String str12 = ".copy-files";
        File file7 = new File(fileStaging, ".copy-files");
        String str13 = ".copy-published";
        File file8 = new File(fileStaging, ".copy-published");
        if (fileStaging.isDirectory() && fileStaging.list() != null && fileStaging.list().length == 0) {
            Files.delete(fileStaging.toPath());
        }
        File file9 = new File(canonicalFile, ".sourceandroid-move/.plan");
        if (file9.isFile()) {
            List<String> allLines = Files.readAllLines(file9.toPath(), StandardCharsets.UTF_8);
            if (allLines.isEmpty() || !allLines.get(0).equals(fileStaging.getPath())) {
                throw new IOException("Finish the interrupted move using its original folder before starting a copy.");
            }
        }
        if (file5.isFile() && !new String(Files.readAllBytes(file5.toPath()), StandardCharsets.UTF_8).equals(this.source.identity())) {
            throw new IOException("A copy is paused. Select the same source folder to resume it.");
        }
        if (file8.isFile() && !new String(Files.readAllBytes(file8.toPath()), StandardCharsets.UTF_8).equals(this.source.identity())) {
            throw new IOException("Finish the previous copy using its original source folder.");
        }
        if (fileStaging.exists() && !file5.isFile() && !file8.isFile()) {
            throw new IOException("Unrecognized copy staging folder; files preserved at " + fileStaging);
        }
        if (file6.isFile() || file8.isFile()) {
            i = 0;
            file2 = fileStaging;
            str = ".copy-origin";
            str2 = ".copy-ready";
            str3 = ".copy-files";
            file3 = file8;
            str4 = ".copy-published";
            file4 = canonicalFile;
        } else {
            report("Scanning game folders…", -1, true);
            Map<String, Entry> mapGameFolders = gameFolders();
            Set<String> setKeySet = mapGameFolders.keySet();
            if (!GameFolder.complete(this.profile, setKeySet)) {
                throw new IOException("Missing required game folders for " + this.profile.displayName);
            }
            for (Map.Entry<String, Entry> entry : mapGameFolders.entrySet()) {
                scan(entry.getValue().id, entry.getKey(), 0);
            }
            if ("portal2".equals(this.profile.id)) {
                Iterator it4 = Arrays.asList("portal2", ContentComponent.PORTAL2_DLC1_DIR, ContentComponent.PORTAL2_DLC2_DIR).iterator();
                while (it4.hasNext()) {
                    String str14 = (String) it4.next();
                    Iterator<Item> it5 = this.items.iterator();
                    while (true) {
                        it3 = it4;
                        if (!it5.hasNext()) {
                            throw new IOException("Missing core game file: " + str14 + "/pak01_dir.vpk");
                        }
                        Iterator<Item> it6 = it5;
                        Item next = it5.next();
                        str7 = str10;
                        str8 = str11;
                        if (next.path.equals(str14 + "/pak01_dir.vpk")) {
                            str9 = str13;
                            if (next.entry.size != 0) {
                                break;
                            }
                        } else {
                            str9 = str13;
                        }
                        str13 = str9;
                        str10 = str7;
                        it4 = it3;
                        it5 = it6;
                        str11 = str8;
                    }
                    str13 = str9;
                    str10 = str7;
                    it4 = it3;
                    str11 = str8;
                }
                str = str10;
                str2 = str11;
                str5 = str13;
            } else {
                str = ".copy-origin";
                str2 = ".copy-ready";
                str5 = ".copy-published";
                Iterator<ContentComponent> it7 = this.profile.depots.iterator();
                while (it7.hasNext()) {
                    ContentComponent next2 = it7.next();
                    if (next2.coreVpkRelPath != null) {
                        Iterator<Item> it8 = this.items.iterator();
                        while (true) {
                            if (!it8.hasNext()) {
                                it = it7;
                                z = false;
                                break;
                            }
                            Item next3 = it8.next();
                            it = it7;
                            if (next3.path.equals(next2.coreVpkRelPath) && next3.entry.size != 0) {
                                z = true;
                                break;
                            }
                            it7 = it;
                        }
                        if (z) {
                            z2 = z;
                            break;
                        }
                        Iterator<Item> it9 = this.items.iterator();
                        while (true) {
                            if (!it9.hasNext()) {
                                z2 = z;
                                break;
                            }
                            String str15 = it9.next().path;
                            StringBuilder sb = new StringBuilder();
                            boolean z3 = z;
                            sb.append(next2.dirName);
                            sb.append("/gameinfo.txt");
                            if (str15.equals(sb.toString())) {
                                z2 = true;
                                break;
                            }
                            z = z3;
                        }
                        if (!z2) {
                            throw new IOException("Missing core game file: " + next2.coreVpkRelPath);
                        }
                    } else {
                        it = it7;
                    }
                    it7 = it;
                }
                if ("garrysmod".equals(this.profile.id)) {
                    checkGarrysMod(canonicalFile);
                }
            }
            Storage.mkdir(fileStaging);
            Storage.atomicText(file5, this.source.identity());
            Iterator<String> it10 = setKeySet.iterator();
            while (it10.hasNext()) {
                GameMedia.hide(new File(fileStaging, it10.next()));
            }
            HashMap map2 = new HashMap();
            if (file7.isFile()) {
                for (String str16 : Files.readAllLines(file7.toPath(), StandardCharsets.UTF_8)) {
                    String[] strArrSplit = str16.split(" ");
                    if (strArrSplit.length == 4) {
                        try {
                            Base64.getDecoder().decode(strArrSplit[0]);
                            Base64.getDecoder().decode(strArrSplit[1]);
                            Long.parseLong(strArrSplit[2]);
                            Long.parseLong(strArrSplit[3]);
                            map2.put(strArrSplit[0], str16);
                        } catch (IllegalArgumentException unused) {
                        }
                    }
                }
            }
            HashSet hashSet = new HashSet();
            Iterator<Item> it11 = this.items.iterator();
            while (it11.hasNext()) {
                hashSet.add(encode(it11.next().path));
            }
            Iterator it12 = map2.values().iterator();
            while (it12.hasNext()) {
                String str17 = ((String) it12.next()).split(" ", 2)[0];
                if (!hashSet.contains(str17)) {
                    File fileChild = Storage.child(fileStaging, new String(Base64.getDecoder().decode(str17), StandardCharsets.UTF_8));
                    if (fileChild.exists()) {
                        Storage.delete(fileChild);
                    }
                }
            }
            FileOutputStream fileOutputStream2 = new FileOutputStream(file7, true);
            Iterator<Item> it13 = this.items.iterator();
            while (it13.hasNext()) {
                Item next4 = it13.next();
                String strStamp = next4.stamp();
                File fileChild2 = Storage.child(fileStaging, next4.path);
                if (map2.containsKey(encode(next4.path)) && ((String) map2.get(encode(next4.path))).equals(strStamp) && fileChild2.isFile()) {
                    if (next4.entry.size >= 0) {
                        it2 = it13;
                        str6 = str5;
                        if (fileChild2.length() != next4.entry.size) {
                            Storage.mkdir(fileChild2.getParentFile());
                            File file10 = new File(fileChild2.getPath() + ".part");
                            inputStreamOpen = this.source.open(next4.entry.id);
                            fileOutputStream = new FileOutputStream(file10);
                            bArr = new byte[262144];
                            while (true) {
                                i2 = inputStreamOpen.read(bArr);
                                map = map2;
                                if (i2 != -1) {
                                    break;
                                    break;
                                }
                                fileOutputStream.write(bArr, 0, i2);
                                String str18 = str12;
                                File file11 = file8;
                                byte[] bArr2 = bArr;
                                this.completed += (long) i2;
                                String str19 = "Copying " + next4.entry.name;
                                if (this.unknown) {
                                    iMin = -1;
                                } else {
                                    iMin = (int) Math.min(99L, (this.completed * 100) / Math.max(1L, this.total));
                                }
                                report(str19, iMin, false);
                                str12 = str18;
                                canonicalFile = canonicalFile;
                                map2 = map;
                                file8 = file11;
                                bArr = bArr2;
                                fileStaging = fileStaging;
                                file6 = file6;
                                next4 = next4;
                            }
                            File file12 = fileStaging;
                            File file13 = file6;
                            String str20 = str12;
                            File file14 = file8;
                            File file15 = canonicalFile;
                            fileOutputStream.close();
                            inputStreamOpen.close();
                            Files.move(file10.toPath(), fileChild2.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            fileOutputStream2.write((strStamp + "\n").getBytes(StandardCharsets.UTF_8));
                            fileOutputStream2.getFD().sync();
                            str12 = str20;
                            canonicalFile = file15;
                            str5 = str6;
                            it13 = it2;
                            map2 = map;
                            file8 = file14;
                            fileStaging = file12;
                            file6 = file13;
                        }
                    } else {
                        it2 = it13;
                        str6 = str5;
                    }
                    this.completed += fileChild2.length();
                    str5 = str6;
                    it13 = it2;
                } else {
                    it2 = it13;
                    str6 = str5;
                    Storage.mkdir(fileChild2.getParentFile());
                    File file16 = new File(fileChild2.getPath() + ".part");
                    inputStreamOpen = this.source.open(next4.entry.id);
                    try {
                        fileOutputStream = new FileOutputStream(file16);
                        try {
                            bArr = new byte[262144];
                            while (true) {
                                i2 = inputStreamOpen.read(bArr);
                                map = map2;
                                if (i2 != -1) {
                                    break;
                                }
                                fileOutputStream.write(bArr, 0, i2);
                                String str110 = str12;
                                File file17 = file8;
                                byte[] bArr3 = bArr;
                                this.completed += (long) i2;
                                String str111 = "Copying " + next4.entry.name;
                                if (this.unknown) {
                                    iMin = -1;
                                } else {
                                    iMin = (int) Math.min(99L, (this.completed * 100) / Math.max(1L, this.total));
                                }
                                report(str111, iMin, false);
                                str12 = str110;
                                canonicalFile = canonicalFile;
                                map2 = map;
                                file8 = file17;
                                bArr = bArr3;
                                fileStaging = fileStaging;
                                file6 = file6;
                                next4 = next4;
                            }
                            File file18 = fileStaging;
                            File file19 = file6;
                            String str21 = str12;
                            File file110 = file8;
                            File file111 = canonicalFile;
                            fileOutputStream.close();
                            inputStreamOpen.close();
                            Files.move(file16.toPath(), fileChild2.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            fileOutputStream2.write((strStamp + "\n").getBytes(StandardCharsets.UTF_8));
                            fileOutputStream2.getFD().sync();
                            str12 = str21;
                            canonicalFile = file111;
                            str5 = str6;
                            it13 = it2;
                            map2 = map;
                            file8 = file110;
                            fileStaging = file18;
                            file6 = file19;
                        } catch (Throwable th) {
                            try {
                                fileOutputStream.close();
                                throw th;
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                                throw th;
                            }
                        }
                    } catch (Throwable th3) {
                        if (inputStreamOpen == null) {
                            throw th3;
                        }
                        try {
                            inputStreamOpen.close();
                            throw th3;
                        } catch (Throwable th4) {
                            th3.addSuppressed(th4);
                            throw th3;
                        }
                    }
                }
            }
            file2 = fileStaging;
            str4 = str5;
            str3 = str12;
            file3 = file8;
            i = 0;
            file4 = canonicalFile;
            fileOutputStream2.close();
            Storage.atomicText(file6, "ready\n");
        }
        File file20 = file2;
        MoveImporter.move(file20, file4, this.profile, new MoveImporter.Progress() { // from class: com.gmodvr.flat.CopyImporter$$ExternalSyntheticLambda0
            @Override // com.gmodvr.flat.MoveImporter.Progress
            public final void update(String str22, int i3) throws IOException {
                this.f$0.lambda$copy$0(str22, i3);
            }
        });
        File file21 = file3;
        Storage.atomicText(file21, this.source.identity());
        String[] list = file20.list();
        if (list == null) {
            throw new IOException("Cannot inspect completed copy records.");
        }
        int length = list.length;
        int i3 = i;
        while (i3 < length) {
            String str22 = str;
            String str23 = str4;
            String str24 = str2;
            if (!Arrays.asList(str22, str3, str24, ".copy-part", str23).contains(list[i3])) {
                throw new IOException("Unexpected files in completed copy staging; preserved at " + file20);
            }
            i3++;
            str = str22;
            str2 = str24;
            str4 = str23;
        }
        String str25 = str4;
        int length2 = list.length;
        while (i < length2) {
            String str26 = list[i];
            if (!str26.equals(str25)) {
                Files.deleteIfExists(new File(file20, str26).toPath());
            }
            i++;
        }
        Files.deleteIfExists(file21.toPath());
        Files.delete(file20.toPath());
        this.progress.update("Copy complete. Source files were kept.", 100);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$copy$0(String str, int i) throws IOException {
        this.progress.update(str, (i / 10) + 90);
    }
}
