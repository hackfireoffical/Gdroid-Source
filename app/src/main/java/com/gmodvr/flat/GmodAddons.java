package com.gmodvr.flat;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bouncycastle.i18n.MessageBundle;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
final class GmodAddons {
    static final String COLLECTIONS = "collections";
    private static final String COPY_PREFIX = ".gmodvr-copy-";
    static final String DISABLED_DIR = "addons_disabled";
    static final String ENABLED_DIR = "addons";
    static final String GAME_DIR = "garrysmod";
    static final String JOIN_CACHE_DIR = "cache/workshop_join";
    static final String META = "workshop.json";
    private static final long META_LIMIT = 1048576;
    static final String MOUNT_PREFS = "data/gmodvr_addon_mount.txt";
    private static final long MOUNT_PREFS_LIMIT = 8388608;
    static final Set<String> BUILTIN = Collections.unmodifiableSet(new HashSet(Arrays.asList("gmodvr", "vrmod")));
    static Rename installMove = new Rename() { // from class: com.gmodvr.flat.GmodAddons$$ExternalSyntheticLambda3
        @Override // com.gmodvr.flat.GmodAddons.Rename
        public final void move(Path path, Path path2) throws IOException {
            GmodAddons.lambda$static$0(path, path2);
        }
    };
    static Rename rename = new Rename() { // from class: com.gmodvr.flat.GmodAddons$$ExternalSyntheticLambda4
        @Override // com.gmodvr.flat.GmodAddons.Rename
        public final void move(Path path, Path path2) throws IOException {
            GmodAddons.lambda$static$4(path, path2);
        }
    };

    public enum Kind {
        WORKSHOP,
        LOCAL_FOLDER,
        LOCAL_GMA
    }

    public interface Rename {
        void move(Path path, Path path2) throws IOException;
    }

    private GmodAddons() {
    }

    public static File enabledRoot(File file) {
        return new File(new File(file, "garrysmod"), ENABLED_DIR);
    }

    public static File disabledRoot(File file) {
        return new File(new File(file, "garrysmod"), DISABLED_DIR);
    }

    public static File joinCacheRoot(File file) {
        return new File(new File(file, "garrysmod"), JOIN_CACHE_DIR);
    }

    public static final class Addon {
        final boolean builtin;
        final boolean conflict;
        final boolean enabled;
        final File folder;
        final String id;
        final Kind kind;
        final JSONObject meta;
        final boolean serverCache;
        final long size;

        public Addon(String str, File file, boolean z, JSONObject jSONObject, boolean z2, long j) {
            this(Kind.WORKSHOP, str, file, z, jSONObject, z2, j, false);
        }

        public Addon(Kind kind, String str, File file, boolean z, JSONObject jSONObject, boolean z2, long j, boolean z3) {
            this(kind, str, file, z, jSONObject, z2, j, z3, false);
        }

        public Addon(Kind kind, String str, File file, boolean z, JSONObject jSONObject, boolean z2, long j, boolean z3, boolean z4) {
            this.kind = kind;
            this.id = str;
            this.folder = file;
            this.enabled = z;
            this.meta = jSONObject;
            this.conflict = z2;
            this.size = j;
            this.builtin = z3;
            this.serverCache = z4;
        }

        public boolean local() {
            return this.kind != Kind.WORKSHOP;
        }

        public String title() {
            String strTrim = this.meta.optString(MessageBundle.TITLE_ENTRY, "").trim();
            if (strTrim.isEmpty()) {
                return this.kind == Kind.LOCAL_GMA ? GmaArchive.archiveStem(this.id) : this.id;
            }
            return strTrim;
        }

        public String author() {
            return this.meta.optString("author", "");
        }
    }

    public static JSONObject metadata(String str, String str2, long j, Collection<String> collection, GmaArchive.Info info, long j2) throws JSONException {
        String strPlaceholder;
        String strPlaceholder2;
        long j3;
        String str3 = "";
        String strTrim = str2 == null ? "" : str2.trim();
        if (strTrim.isEmpty() && info != null) {
            strTrim = info.title.trim();
        }
        if (info == null) {
            strPlaceholder = "";
        } else {
            strPlaceholder = placeholder(info.author.trim(), "author", "author name", "no author provided");
        }
        if (info == null) {
            strPlaceholder2 = "";
        } else {
            strPlaceholder2 = placeholder(info.description.trim(), "description", "no description provided");
        }
        if (j > 0) {
            j3 = j;
        } else {
            j3 = info == null ? 0L : info.timestamp;
        }
        long jCrc = info != null ? info.crc() : 0L;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (collection != null) {
            for (String str4 : collection) {
                if (str4 != null && !str4.trim().isEmpty()) {
                    linkedHashMap.putIfAbsent(str4.trim().toLowerCase(Locale.ROOT), str4.trim());
                }
            }
        }
        if (info != null) {
            for (String str5 : info.tags) {
                linkedHashMap.putIfAbsent(str5.toLowerCase(Locale.ROOT), str5);
            }
            if (!info.type.isEmpty()) {
                linkedHashMap.putIfAbsent(info.type.toLowerCase(Locale.ROOT), info.type);
            }
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("id", str);
        jSONObject.put(MessageBundle.TITLE_ENTRY, strTrim);
        jSONObject.put("author", strPlaceholder);
        jSONObject.put("description", strPlaceholder2);
        jSONObject.put("tags", new JSONArray(linkedHashMap.values()));
        jSONObject.put("time", j3);
        jSONObject.put("gma_crc", jCrc);
        if (info != null) {
            str3 = info.type;
        }
        jSONObject.put("type", str3);
        jSONObject.put("size", j2);
        return jSONObject;
    }

    private static String placeholder(String str, String... strArr) {
        for (String str2 : strArr) {
            if (str.equalsIgnoreCase(str2)) {
                return "";
            }
        }
        return str;
    }

    public static void writeMeta(File file, JSONObject jSONObject) throws IOException {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(file, META));
            try {
                fileOutputStream.write(jSONObject.toString(1).getBytes(StandardCharsets.UTF_8));
                fileOutputStream.getFD().sync();
                fileOutputStream.close();
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (JSONException e) {
            throw new IOException("Could not encode workshop.json", e);
        }
    }

    public static JSONObject readMeta(File file) {
        File file2 = new File(file, META);
        try {
            if (file2.isFile() && !Files.isSymbolicLink(file2.toPath()) && file2.length() <= META_LIMIT) {
                return new JSONObject(new String(Files.readAllBytes(file2.toPath()), StandardCharsets.UTF_8));
            }
        } catch (IOException | JSONException unused) {
        }
        return null;
    }

    public static long treeSize(File file) throws IOException {
        long jTreeSize = 0;
        if (Files.isSymbolicLink(file.toPath())) {
            return 0L;
        }
        if (file.isFile()) {
            return file.length();
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return 0L;
        }
        for (File file2 : fileArrListFiles) {
            jTreeSize += treeSize(file2);
        }
        return jTreeSize;
    }

    public static void install(File file, SteamDownloads.WorkshopItem workshopItem) throws Exception {
        install(file, workshopItem, null);
    }

    public static void install(File file, SteamDownloads.WorkshopItem workshopItem, WorkshopIntegrity.Progress progress) throws Exception {
        install(file, workshopItem, progress, false);
    }

    public static void install(File file, SteamDownloads.WorkshopItem workshopItem, WorkshopIntegrity.Progress progress, boolean z) throws Exception {
        String unsignedString = Long.toUnsignedString(workshopItem.id);
        File fileEnabledRoot = enabledRoot(file);
        File fileDisabledRoot = disabledRoot(file);
        SteamFiles.mkdir(fileEnabledRoot);
        SteamFiles.mkdir(fileDisabledRoot);
        File fileInside = SteamFiles.inside(fileEnabledRoot, unsignedString);
        File fileInside2 = SteamFiles.inside(fileDisabledRoot, unsignedString);
        File fileInside3 = SteamFiles.inside(fileDisabledRoot, ".backup-" + unsignedString + "-enabled");
        File fileInside4 = SteamFiles.inside(fileDisabledRoot, ".backup-" + unsignedString + "-disabled");
        recoverCopy(fileInside3);
        recoverCopy(fileInside4);
        recoverCopy(fileInside);
        recoverCopy(fileInside2);
        reconcile(fileInside3, fileInside, fileInside2, unsignedString);
        reconcile(fileInside4, fileInside2, fileInside, unsignedString);
        boolean zExists = exists(fileInside);
        boolean zExists2 = exists(fileInside2);
        if (zExists && zExists2) {
            throw new IOException("Addon " + unsignedString + " exists both enabled and disabled; remove one first");
        }
        if (zExists) {
            requireOwned(fileInside, unsignedString);
        }
        if (zExists2) {
            requireOwned(fileInside2, unsignedString);
        }
        File fileLegacyFolder = legacyFolder(file, unsignedString);
        if (fileLegacyFolder != null && ((fileLegacyFolder.getName().startsWith(CustomContentName.DISABLED_PREFIX) || new File(fileLegacyFolder, CustomContentName.DISABLED_MARKER).exists()) && !zExists)) {
            zExists2 = true;
        }
        boolean z2 = (!z || fileLegacyFolder != null || zExists || zExists2) ? zExists2 : true;
        JSONObject jSONObjectMetadata = workshopItem.metadata;
        if (jSONObjectMetadata == null) {
            jSONObjectMetadata = metadata(unsignedString, workshopItem.title, 0L, null, null, 0L);
        }
        jSONObjectMetadata.put("size", treeSize(workshopItem.folder));
        jSONObjectMetadata.put("id", unsignedString);
        WorkshopIntegrity.write(workshopItem.folder, workshopItem.checksums, progress);
        if (z2) {
            fileInside = fileInside2;
        }
        JSONObject meta = exists(fileInside) ? readMeta(fileInside) : null;
        JSONArray jSONArrayMergeCollections = mergeCollections(jSONObjectMetadata.optJSONArray(COLLECTIONS), meta != null ? meta.optJSONArray(COLLECTIONS) : null);
        if (jSONArrayMergeCollections.length() > 0) {
            jSONObjectMetadata.put(COLLECTIONS, jSONArrayMergeCollections);
        } else {
            jSONObjectMetadata.remove(COLLECTIONS);
        }
        writeMeta(workshopItem.folder, jSONObjectMetadata);
        if (z2) {
            fileInside3 = fileInside4;
        }
        publish(workshopItem.folder, fileInside, fileInside3, progress);
        if (fileLegacyFolder != 0 && exists(fileLegacyFolder)) {
            SteamFiles.deleteTree(fileLegacyFolder);
        }
        try {
            SteamFiles.deleteTree(SteamFiles.inside(joinCacheRoot(file), unsignedString));
        } catch (IOException unused) {
        }
    }

    private static boolean userInstalled(File file, String str) throws IOException {
        File fileDisabledRoot = disabledRoot(file);
        if (!isWorkshopFolder(new File(enabledRoot(file), str)) && !isWorkshopFolder(new File(fileDisabledRoot, str))) {
            if (!exists(SteamFiles.inside(fileDisabledRoot, ".backup-" + str + "-enabled"))) {
                if (!exists(SteamFiles.inside(fileDisabledRoot, ".backup-" + str + "-disabled")) && legacyFolder(file, str) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void installForJoin(File file, SteamDownloads.WorkshopItem workshopItem, WorkshopIntegrity.Progress progress) throws Exception {
        String unsignedString = Long.toUnsignedString(workshopItem.id);
        if (userInstalled(file, unsignedString)) {
            install(file, workshopItem, progress);
            return;
        }
        File fileJoinCacheRoot = joinCacheRoot(file);
        SteamFiles.mkdir(fileJoinCacheRoot);
        File fileInside = SteamFiles.inside(fileJoinCacheRoot, unsignedString);
        File fileInside2 = SteamFiles.inside(fileJoinCacheRoot, ".backup-" + unsignedString);
        recoverCopy(fileInside2);
        recoverCopy(fileInside);
        reconcile(fileInside2, fileInside, fileInside, unsignedString);
        JSONObject jSONObjectMetadata = workshopItem.metadata;
        if (jSONObjectMetadata == null) {
            jSONObjectMetadata = metadata(unsignedString, workshopItem.title, 0L, null, null, 0L);
        }
        jSONObjectMetadata.put("size", treeSize(workshopItem.folder));
        jSONObjectMetadata.put("id", unsignedString);
        jSONObjectMetadata.remove(COLLECTIONS);
        WorkshopIntegrity.write(workshopItem.folder, workshopItem.checksums, progress);
        writeMeta(workshopItem.folder, jSONObjectMetadata);
        publish(workshopItem.folder, fileInside, fileInside2, progress);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$static$0(Path path, Path path2) throws IOException {
        SteamFiles.move(path.toFile(), path2.toFile());
    }

    private static void publish(File file, File file2, File file3, WorkshopIntegrity.Progress progress) throws Exception {
        Thread threadCurrentThread;
        File fileInside = SteamFiles.inside(file2.getParentFile(), ".incoming-" + file2.getName());
        SteamFiles.deleteTree(fileInside);
        try {
            try {
                installMove.move(file.toPath(), fileInside.toPath());
            } catch (Exception e) {
                try {
                    SteamFiles.deleteTree(fileInside);
                } catch (IOException e2) {
                    e.addSuppressed(e2);
                }
                throw e;
            }
        } catch (IOException e3) {
            if (exists(fileInside)) {
                throw e3;
            }
            try {
                new InstallCopy(file, progress).copy(file, fileInside);
            } catch (Exception e4) {
                e4.addSuppressed(e3);
                throw e4;
            }
        }
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException();
        }
        boolean zExists = exists(file2);
        if (zExists) {
            try {
                if (moveOrCopy(file2, file3, progress, false)) {
                    File fileMarkCopy = markCopy(file2);
                    SteamFiles.deleteTree(file2);
                    Files.delete(fileMarkCopy.toPath());
                }
            } catch (Exception e5) {
                boolean zInterrupted = Thread.interrupted();
                try {
                    try {
                        recoverCopy(file2);
                        if (zExists && !exists(file2) && exists(file3)) {
                            moveOrCopy(file3, file2, null, false);
                            SteamFiles.deleteTree(file3);
                        }
                        if (zInterrupted) {
                            threadCurrentThread = Thread.currentThread();
                            threadCurrentThread.interrupt();
                        }
                    } catch (Throwable th) {
                        if (zInterrupted) {
                            Thread.currentThread().interrupt();
                        }
                        throw th;
                    }
                } catch (Exception e6) {
                    e5.addSuppressed(e6);
                    if (zInterrupted) {
                        threadCurrentThread = Thread.currentThread();
                        threadCurrentThread.interrupt();
                    }
                }
                throw e5;
            }
        }
        moveOrCopy(fileInside, file2, progress, true);
        if (zExists) {
            SteamFiles.deleteTree(file3);
        }
        SteamFiles.deleteTree(fileInside);
    }

    private static File copyMarker(File file) {
        return new File(file.getParentFile(), COPY_PREFIX + file.getName());
    }

    private static File markCopy(File file) throws IOException {
        File fileInside = SteamFiles.inside(file.getParentFile(), COPY_PREFIX + file.getName());
        Files.createFile(fileInside.toPath(), new FileAttribute[0]);
        return fileInside;
    }

    private static void recoverCopy(File file) throws IOException {
        File fileInside = SteamFiles.inside(file.getParentFile(), COPY_PREFIX + file.getName());
        if (exists(fileInside)) {
            if (!Files.isRegularFile(fileInside.toPath(), LinkOption.NOFOLLOW_LINKS) || fileInside.length() != 0) {
                throw new IOException("Invalid Workshop copy marker: " + fileInside);
            }
            SteamFiles.deleteTree(file);
            Files.delete(fileInside.toPath());
        }
    }

    private static boolean moveOrCopy(File file, File file2, WorkshopIntegrity.Progress progress, boolean z) throws Exception {
        try {
            installMove.move(file.toPath(), file2.toPath());
            return false;
        } catch (IOException e) {
            if (!(e instanceof FileSystemException) || exists(file2)) {
                throw e;
            }
            File fileMarkCopy = markCopy(file2);
            try {
                new InstallCopy(file, progress).copy(file, file2);
                if (z && !WorkshopIntegrity.verify(file2, progress)) {
                    throw new IOException("Copied Workshop addon failed verification");
                }
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException();
                }
                Files.delete(fileMarkCopy.toPath());
                return true;
            } catch (Exception e2) {
                try {
                    SteamFiles.deleteTree(file2);
                    Files.delete(fileMarkCopy.toPath());
                } catch (IOException e3) {
                    e2.addSuppressed(e3);
                }
                e2.addSuppressed(e);
                throw e2;
            }
        }
    }

    public static final class InstallCopy {
        private final byte[] buffer = new byte[Enums.EProtoAppType.k_EAppTypeBeta_VALUE];
        private long done;
        private final WorkshopIntegrity.Progress progress;
        private final Path root;
        private final long total;

        public InstallCopy(File file, WorkshopIntegrity.Progress progress) throws IOException {
            this.root = file.toPath();
            this.total = GmodAddons.treeSize(file);
            this.progress = progress;
        }

        public void copy(File file, File file2) throws Exception {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            Path path = file.toPath();
            LinkOption linkOption = LinkOption.NOFOLLOW_LINKS;
            if (Files.isDirectory(path, linkOption)) {
                if (!file2.mkdir()) {
                    throw new IOException("Cannot create " + file2);
                }
                File[] fileArrListFiles = file.listFiles();
                if (fileArrListFiles == null) {
                    throw new IOException("Cannot read " + file);
                }
                for (File file3 : fileArrListFiles) {
                    copy(file3, new File(file2, file3.getName()));
                }
                return;
            }
            if (!Files.isRegularFile(file.toPath(), linkOption)) {
                throw new IOException("Addon contains a symbolic link or invalid file");
            }
            String strReplace = this.root.relativize(file.toPath()).toString().replace(File.separatorChar, '/');
            InputStream inputStreamNewInputStream = Files.newInputStream(file.toPath(), new OpenOption[0]);
            try {
                OutputStream outputStreamNewOutputStream = Files.newOutputStream(file2.toPath(), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        int i = inputStreamNewInputStream.read(this.buffer);
                        if (i != -1) {
                            outputStreamNewOutputStream.write(this.buffer, 0, i);
                            long jAddExact = Math.addExact(this.done, i);
                            this.done = jAddExact;
                            WorkshopIntegrity.Progress progress = this.progress;
                            if (progress != null) {
                                progress.update(strReplace, jAddExact, this.total);
                            }
                        } else {
                            if (outputStreamNewOutputStream != null) {
                                outputStreamNewOutputStream.close();
                            }
                            inputStreamNewInputStream.close();
                            file2.setLastModified(file.lastModified());
                            return;
                        }
                    } catch (Throwable th) {
                        if (outputStreamNewOutputStream != null) {
                            try {
                                outputStreamNewOutputStream.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                        }
                        throw th;
                    }
                }
                throw new InterruptedException();
            } catch (Throwable th3) {
                if (inputStreamNewInputStream != null) {
                    try {
                        inputStreamNewInputStream.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                }
                throw th3;
            }
        }
    }

    public static List<Addon> listJoinCache(File file) {
        JSONObject meta;
        long j;
        ArrayList arrayList = new ArrayList();
        File[] fileArrListFiles = joinCacheRoot(file).listFiles();
        if (fileArrListFiles != null && !Files.isSymbolicLink(joinCacheRoot(file).toPath())) {
            Arrays.sort(fileArrListFiles);
            for (File file2 : fileArrListFiles) {
                if (isWorkshopFolder(file2) && (meta = readMeta(file2)) != null) {
                    long jOptLong = meta.optLong("size", -1L);
                    if (jOptLong < 0) {
                        try {
                            jOptLong = treeSize(file2);
                        } catch (IOException unused) {
                            j = 0;
                        }
                    }
                    j = jOptLong;
                    arrayList.add(new Addon(Kind.WORKSHOP, file2.getName(), file2, false, meta, false, j, false, true));
                }
            }
        }
        return arrayList;
    }

    public static List<Addon> listForJoin(File file) {
        ArrayList arrayList = new ArrayList(list(file));
        HashSet hashSet = new HashSet();
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            hashSet.add(((Addon) it.next()).id);
        }
        for (Addon addon : listJoinCache(file)) {
            if (hashSet.add(addon.id)) {
                arrayList.add(addon);
            }
        }
        return arrayList;
    }

    public static Addon forJoin(File file, String str) {
        JSONObject meta;
        long j;
        JSONObject meta2;
        long j2;
        boolean[] zArr = {true, false};
        boolean z = false;
        Addon addon = null;
        for (int i = 0; i < 2; i++) {
            boolean z2 = zArr[i];
            File file2 = new File(z2 ? enabledRoot(file) : disabledRoot(file), str);
            if (isWorkshopFolder(file2) && (meta2 = readMeta(file2)) != null) {
                if (addon != null) {
                    z = true;
                } else {
                    long jOptLong = meta2.optLong("size", -1L);
                    if (jOptLong < 0) {
                        try {
                            jOptLong = treeSize(file2);
                        } catch (IOException unused) {
                            j2 = 0;
                        }
                    }
                    j2 = jOptLong;
                    addon = new Addon(str, file2, z2, meta2, false, j2);
                }
            }
        }
        if (addon != null) {
            return z ? new Addon(addon.id, addon.folder, addon.enabled, addon.meta, true, addon.size) : addon;
        }
        File fileJoinCacheRoot = joinCacheRoot(file);
        File file3 = new File(fileJoinCacheRoot, str);
        if (Files.isSymbolicLink(fileJoinCacheRoot.toPath()) || !isWorkshopFolder(file3) || (meta = readMeta(file3)) == null) {
            return null;
        }
        long jOptLong2 = meta.optLong("size", -1L);
        if (jOptLong2 < 0) {
            try {
                jOptLong2 = treeSize(file3);
            } catch (IOException unused2) {
                j = 0;
            }
        }
        j = jOptLong2;
        return new Addon(Kind.WORKSHOP, str, file3, false, meta, false, j, false, true);
    }

    public static long joinCacheSize(File file) {
        try {
            return treeSize(joinCacheRoot(file));
        } catch (IOException unused) {
            return 0L;
        }
    }

    public static void clearJoinCache(File file) throws IOException {
        File fileJoinCacheRoot = joinCacheRoot(file);
        if (exists(fileJoinCacheRoot)) {
            File file2 = new File(fileJoinCacheRoot.getParentFile(), ".removing-workshop_join-" + UUID.randomUUID());
            Files.move(fileJoinCacheRoot.toPath(), file2.toPath(), new CopyOption[0]);
            SteamFiles.deleteTree(file2);
        }
    }

    public static JSONArray mergeCollections(JSONArray jSONArray, JSONArray jSONArray2) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        JSONArray[] jSONArrayArr = {jSONArray, jSONArray2};
        for (int i = 0; i < 2; i++) {
            JSONArray jSONArray3 = jSONArrayArr[i];
            if (jSONArray3 != null) {
                for (int i2 = 0; i2 < jSONArray3.length(); i2++) {
                    JSONObject jSONObjectOptJSONObject = jSONArray3.optJSONObject(i2);
                    String strOptString = jSONObjectOptJSONObject == null ? "" : jSONObjectOptJSONObject.optString("id", "");
                    if (strOptString.matches("[0-9]{1,20}") && !linkedHashMap.containsKey(strOptString)) {
                        try {
                            linkedHashMap.put(strOptString, new JSONObject().put("id", strOptString).put(MessageBundle.TITLE_ENTRY, jSONObjectOptJSONObject.optString(MessageBundle.TITLE_ENTRY, "")));
                        } catch (JSONException e) {
                            throw new IllegalStateException(e);
                        }
                    }
                }
            }
        }
        return new JSONArray(linkedHashMap.values());
    }

    public static boolean addCollections(File file, String str, JSONArray jSONArray) throws IOException {
        JSONObject meta;
        if (jSONArray != null && jSONArray.length() != 0) {
            File[] fileArr = {enabledRoot(file), disabledRoot(file)};
            for (int i = 0; i < 2; i++) {
                File file2 = new File(fileArr[i], str);
                if (file2.isDirectory() && !Files.isSymbolicLink(file2.toPath()) && (meta = readMeta(file2)) != null && str.equals(meta.optString("id"))) {
                    JSONArray jSONArrayMergeCollections = mergeCollections(meta.optJSONArray(COLLECTIONS), jSONArray);
                    if (jSONArrayMergeCollections.length() == (meta.optJSONArray(COLLECTIONS) != null ? meta.optJSONArray(COLLECTIONS).length() : 0)) {
                        return true;
                    }
                    try {
                        meta.put(COLLECTIONS, jSONArrayMergeCollections);
                        replaceMeta(file2, meta);
                        return true;
                    } catch (JSONException e) {
                        throw new IllegalStateException(e);
                    }
                }
            }
        }
        return false;
    }

    public static Map<Long, long[]> installed(File file) {
        HashMap map = new HashMap();
        for (Addon addon : list(file)) {
            if (!addon.local()) {
                try {
                    map.put(Long.valueOf(Long.parseUnsignedLong(addon.id)), new long[]{addon.meta.optLong("time", 0L), addon.size});
                } catch (NumberFormatException unused) {
                }
            }
        }
        return map;
    }

    private static void replaceMeta(File file, JSONObject jSONObject) throws IOException {
        File file2 = new File(file, ".workshop.json.tmp");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                fileOutputStream.write(jSONObject.toString(1).getBytes(StandardCharsets.UTF_8));
                fileOutputStream.getFD().sync();
                fileOutputStream.close();
                Files.move(file2.toPath(), new File(file, META).toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (JSONException e) {
            throw new IOException("Could not encode workshop.json", e);
        }
    }

    public static final class Group {
        final List<Addon> addons = new ArrayList();
        final String id;
        final String title;

        public Group(String str, String str2) {
            this.id = str;
            this.title = str2;
        }

        public String name() {
            if (!this.title.trim().isEmpty()) {
                return this.title;
            }
            return "Collection " + this.id;
        }

        public int enabled() {
            Iterator<Addon> it = this.addons.iterator();
            int i = 0;
            while (it.hasNext()) {
                if (it.next().enabled) {
                    i++;
                }
            }
            return i;
        }

        public long size() {
            Iterator<Addon> it = this.addons.iterator();
            long j = 0;
            while (it.hasNext()) {
                j += it.next().size;
            }
            return j;
        }

        public int shared() {
            Iterator<Addon> it = this.addons.iterator();
            int i = 0;
            while (it.hasNext()) {
                if (GmodAddons.mergeCollections(it.next().meta.optJSONArray(GmodAddons.COLLECTIONS), null).length() > 1) {
                    i++;
                }
            }
            return i;
        }
    }

    public static List<Group> groups(List<Addon> list) {
        JSONArray jSONArrayOptJSONArray;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Addon addon : list) {
            if (!addon.local() && !addon.serverCache && !addon.builtin && (jSONArrayOptJSONArray = addon.meta.optJSONArray(COLLECTIONS)) != null) {
                for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                    JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
                    String strOptString = jSONObjectOptJSONObject == null ? "" : jSONObjectOptJSONObject.optString("id", "");
                    if (strOptString.matches("[0-9]{1,20}")) {
                        Group group = (Group) linkedHashMap.get(strOptString);
                        if (group == null) {
                            group = new Group(strOptString, jSONObjectOptJSONObject.optString(MessageBundle.TITLE_ENTRY, ""));
                            linkedHashMap.put(strOptString, group);
                        }
                        if (!group.addons.contains(addon)) {
                            group.addons.add(addon);
                        }
                    }
                }
            }
        }
        ArrayList arrayList = new ArrayList(linkedHashMap.values());
        arrayList.sort(new Comparator() { // from class: com.gmodvr.flat.GmodAddons$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return GmodAddons.lambda$groups$1((GmodAddons.Group) obj, (GmodAddons.Group) obj2);
            }
        });
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$groups$1(Group group, Group group2) {
        int iCompare = String.CASE_INSENSITIVE_ORDER.compare(group.name(), group2.name());
        return iCompare != 0 ? iCompare : group.id.compareTo(group2.id);
    }

    public static List<Addon> ungrouped(List<Addon> list) {
        ArrayList arrayList = new ArrayList();
        for (Addon addon : list) {
            if (!addon.local() && !addon.serverCache && !addon.builtin && mergeCollections(addon.meta.optJSONArray(COLLECTIONS), null).length() == 0) {
                arrayList.add(addon);
            }
        }
        return arrayList;
    }

    public static int removeGroup(File file, File file2, Group group, boolean z) throws IOException {
        ArrayList arrayList = new ArrayList();
        int i = 0;
        int i2 = 0;
        for (Addon addon : group.addons) {
            try {
                if (addon.local() || addon.serverCache || addon.builtin) {
                    throw new IOException("Not an installed Workshop addon");
                }
                File file3 = new File(addon.enabled ? enabledRoot(file) : disabledRoot(file), addon.id);
                if (!file3.getAbsoluteFile().equals(addon.folder.getAbsoluteFile()) || !exists(file3) || Files.isSymbolicLink(file3.toPath())) {
                    throw new IOException("Addon changed while the menu was open");
                }
                if (!addon.conflict) {
                    if (!exists(new File(addon.enabled ? disabledRoot(file) : enabledRoot(file), addon.id))) {
                        requireOwned(file3, addon.id);
                        JSONObject meta = readMeta(file3);
                        if (meta == null) {
                            throw new IOException("Addon metadata changed while the menu was open");
                        }
                        JSONArray jSONArrayMergeCollections = mergeCollections(meta.optJSONArray(COLLECTIONS), null);
                        JSONArray jSONArray = new JSONArray();
                        boolean z2 = false;
                        for (int i3 = 0; i3 < jSONArrayMergeCollections.length(); i3++) {
                            JSONObject jSONObject = jSONArrayMergeCollections.getJSONObject(i3);
                            if (group.id.equals(jSONObject.getString("id"))) {
                                z2 = true;
                            } else {
                                jSONArray.put(jSONObject);
                            }
                        }
                        if (!z2) {
                            throw new IOException("Addon no longer belongs to this collection");
                        }
                        if (z || jSONArray.length() == 0) {
                            try {
                                remove(file, file2, addon);
                                i++;
                            } catch (Exception e) {
                                e = e;
                                arrayList.add(addon.title() + ": " + e.getMessage());
                            }
                        } else {
                            meta.put(COLLECTIONS, jSONArray);
                            replaceMeta(file3, meta);
                            i2++;
                        }
                    }
                }
                throw new IOException("Addon exists both enabled and disabled; remove one copy first");
            } catch (Exception e2) {
                e = e2;
            }
        }
        if (arrayList.isEmpty()) {
            return i;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Deleted ");
        sb.append(i);
        sb.append(" addon(s), kept ");
        sb.append(i2);
        sb.append(" shared; ");
        sb.append(arrayList.size());
        sb.append(" could not be changed (");
        sb.append(String.join("; ", arrayList.subList(0, Math.min(3, arrayList.size()))));
        sb.append(arrayList.size() > 3 ? "; …" : "");
        sb.append(")");
        throw new IOException(sb.toString());
    }

    public static int setGroupEnabled(File file, Group group, boolean z) throws IOException {
        return setGroupEnabled(file, null, group, z);
    }

    public static int setGroupEnabled(File file, File file2, Group group, boolean z) throws IOException {
        ArrayList arrayList = new ArrayList();
        int i = 0;
        for (Addon addon : group.addons) {
            if (addon.enabled == z) {
                try {
                    clearMountChoices(file, file2, mountKeys(addon));
                } catch (IOException e) {
                    arrayList.add(addon.title() + ": " + e.getMessage());
                }
            } else {
                try {
                    setEnabled(file, file2, addon, z);
                    i++;
                } catch (IOException e2) {
                    arrayList.add(addon.title() + ": " + e2.getMessage());
                }
            }
        }
        if (arrayList.isEmpty()) {
            return i;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(z ? "Enabled " : "Disabled ");
        sb.append(i);
        sb.append("; ");
        sb.append(arrayList.size());
        sb.append(" could not be changed (");
        sb.append(String.join("; ", arrayList.subList(0, Math.min(3, arrayList.size()))));
        sb.append(arrayList.size() > 3 ? "; …" : "");
        sb.append(")");
        throw new IOException(sb.toString());
    }

    private static boolean exists(File file) {
        return Files.exists(file.toPath(), LinkOption.NOFOLLOW_LINKS);
    }

    private static void reconcile(File file, File file2, File file3, String str) throws Exception {
        if (exists(file)) {
            requireOwned(file, str);
            if (!exists(file2) && !exists(file3)) {
                moveOrCopy(file, file2, null, false);
                SteamFiles.deleteTree(file);
            } else {
                SteamFiles.deleteTree(file);
            }
        }
    }

    private static void requireOwned(File file, String str) throws IOException {
        JSONObject meta = readMeta(file);
        if (!file.isDirectory() || meta == null) {
            throw new IOException("Addon folder " + file.getName() + " was not installed by the launcher; rename it before installing");
        }
        if (!str.equals(meta.optString("id"))) {
            throw new IOException("Addon folder belongs to another item");
        }
    }

    private static File legacyFolder(File file, String str) {
        File file2 = new File(new File(file, "garrysmod"), "custom");
        String[] strArr = {"workshop_" + str, ".sourceandroid-disabled-workshop_" + str};
        for (int i = 0; i < 2; i++) {
            File file3 = new File(file2, strArr[i]);
            File file4 = new File(file3, ".sourceandroid-workshop.json");
            if (!file4.isFile()) {
                file4 = new File(file3, ".sourcevr-workshop.json");
            }
            try {
                if (file3.isDirectory() && !Files.isSymbolicLink(file3.toPath()) && file4.isFile() && file4.length() <= 65536 && str.equals(new JSONObject(new String(Files.readAllBytes(file4.toPath()), StandardCharsets.UTF_8)).optString("id"))) {
                    return file3;
                }
            } catch (IOException | JSONException unused) {
            }
        }
        return null;
    }

    public static boolean isWorkshopFolder(File file) {
        JSONObject meta;
        String name = file.getName();
        return (name.startsWith(".") || !name.matches("[0-9]{1,20}") || exists(copyMarker(file)) || Files.isSymbolicLink(file.toPath()) || !file.isDirectory() || (meta = readMeta(file)) == null || !name.equals(meta.optString("id"))) ? false : true;
    }

    public static List<Addon> list(File file) {
        JSONObject meta;
        TreeMap treeMap = new TreeMap();
        HashSet hashSet = new HashSet();
        boolean[] zArr = {true, false};
        int i = 0;
        for (int i2 = 2; i < i2; i2 = 2) {
            boolean z = zArr[i];
            File[] fileArrListFiles = (z ? enabledRoot(file) : disabledRoot(file)).listFiles();
            if (fileArrListFiles != null) {
                int length = fileArrListFiles.length;
                int i3 = 0;
                while (i3 < length) {
                    File file2 = fileArrListFiles[i3];
                    String name = file2.getName();
                    if (isWorkshopFolder(file2) && (meta = readMeta(file2)) != null) {
                        if (treeMap.containsKey(name)) {
                            hashSet.add(name);
                        } else {
                            long jOptLong = meta.optLong("size", -1L);
                            if (jOptLong < 0) {
                                try {
                                    jOptLong = treeSize(file2);
                                } catch (IOException unused) {
                                    jOptLong = 0;
                                }
                            }
                            treeMap.put(name, new Addon(name, file2, z, meta, false, jOptLong));
                        }
                    }
                    i3++;
                    length = length;
                    zArr = zArr;
                }
            }
            i++;
            zArr = zArr;
        }
        ArrayList arrayList = new ArrayList();
        for (Addon addon : treeMap.values()) {
            if (hashSet.contains(addon.id)) {
                addon = new Addon(addon.id, addon.folder, addon.enabled, addon.meta, true, addon.size);
            }
            arrayList.add(addon);
        }
        arrayList.sort(new Comparator() { // from class: com.gmodvr.flat.GmodAddons$$ExternalSyntheticLambda1
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return GmodAddons.lambda$list$2((GmodAddons.Addon) obj, (GmodAddons.Addon) obj2);
            }
        });
        return Collections.unmodifiableList(arrayList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$list$2(Addon addon, Addon addon2) {
        int iCompare = String.CASE_INSENSITIVE_ORDER.compare(addon.title(), addon2.title());
        return iCompare != 0 ? iCompare : addon.id.compareTo(addon2.id);
    }

    public static Addon setEnabled(File file, Addon addon, boolean z) throws IOException {
        return setEnabled(file, null, addon, z);
    }

    public static Addon setEnabled(File file, File file2, Addon addon, boolean z) throws IOException {
        Set<String> setMountKeys = mountKeys(addon);
        Addon addonMoveEnabled = moveEnabled(file, addon, z);
        try {
            clearMountChoices(file, file2, setMountKeys);
            return addonMoveEnabled;
        } catch (IOException e) {
            StringBuilder sb = new StringBuilder();
            sb.append(addonMoveEnabled.title());
            sb.append(" was ");
            sb.append(z ? "enabled" : "disabled");
            sb.append(", but the game's own saved on/off choice for it could not be cleared (");
            sb.append(e.getMessage());
            sb.append(")");
            throw new IOException(sb.toString(), e);
        }
    }

    private static Addon moveEnabled(File file, Addon addon, boolean z) throws IOException {
        if (addon.local()) {
            return setLocalEnabled(file, addon, z);
        }
        if (addon.conflict) {
            throw new IOException("Addon " + addon.id + " exists both enabled and disabled");
        }
        boolean z2 = addon.enabled;
        if (z2 == z) {
            return addon;
        }
        File fileEnabledRoot = z2 ? enabledRoot(file) : disabledRoot(file);
        File fileEnabledRoot2 = z ? enabledRoot(file) : disabledRoot(file);
        File file2 = new File(fileEnabledRoot, addon.id);
        File file3 = new File(fileEnabledRoot2, addon.id);
        if (!file2.getAbsoluteFile().equals(addon.folder.getAbsoluteFile()) || !exists(file2)) {
            throw new IOException("Addon changed while the menu was open");
        }
        if (Files.isSymbolicLink(file2.toPath()) || !file2.isDirectory()) {
            throw new IOException("Addon changed while the menu was open");
        }
        if (!exists(file3)) {
            SteamFiles.mkdir(fileEnabledRoot2);
            relocate(file2, file3);
            return new Addon(addon.id, file3, z, addon.meta, false, addon.size);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Addon ");
        sb.append(addon.id);
        sb.append(" already exists in the ");
        sb.append(z ? "enabled" : "disabled");
        sb.append(" list");
        throw new IOException(sb.toString());
    }

    public static void remove(File file, File file2, Addon addon) throws Exception {
        Set<String> setMountKeys = mountKeys(addon);
        remove(file, addon);
        try {
            clearMountChoices(file, file2, setMountKeys);
        } catch (IOException unused) {
        }
    }

    public static void remove(File file, Addon addon) throws Exception {
        if (addon.local()) {
            removeLocal(file, addon);
            return;
        }
        File file2 = new File(addon.enabled ? enabledRoot(file) : disabledRoot(file), addon.id);
        if (!file2.getAbsoluteFile().equals(addon.folder.getAbsoluteFile())) {
            throw new IOException("Addon changed while the menu was open");
        }
        if (exists(file2)) {
            requireOwned(file2, addon.id);
            File fileDisabledRoot = disabledRoot(file);
            SteamFiles.mkdir(fileDisabledRoot);
            File fileInside = SteamFiles.inside(fileDisabledRoot, ".removing-" + addon.id);
            if (exists(fileInside)) {
                SteamFiles.deleteTree(fileInside);
            }
            Files.move(file2.toPath(), fileInside.toPath(), new CopyOption[0]);
            SteamFiles.deleteTree(fileInside);
        }
    }

    public static Set<String> mountKeys(Addon addon) {
        String strSubstring;
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        Kind kind = addon.kind;
        if (kind == Kind.WORKSHOP) {
            linkedHashSet.add(addon.id);
        } else if (kind == Kind.LOCAL_GMA) {
            if (addon.id.lastIndexOf(46) >= 0) {
                String str = addon.id;
                strSubstring = str.substring(0, str.lastIndexOf(46));
            } else {
                strSubstring = addon.id;
            }
            String strSubstring2 = strSubstring.substring(strSubstring.lastIndexOf(95) + 1);
            if (strSubstring.matches("[0-9]+")) {
                linkedHashSet.add(strSubstring);
            } else if (strSubstring2.matches("[0-9]+")) {
                linkedHashSet.add(strSubstring2);
            } else {
                linkedHashSet.add(asciiLower("addons/" + addon.id));
            }
        } else {
            JSONObject meta = readMeta(addon.folder);
            String strOptString = meta != null ? meta.optString("id", "") : "";
            if (strOptString.matches("[0-9]+")) {
                linkedHashSet.add(strOptString);
            } else {
                linkedHashSet.add(asciiLower(addon.id));
            }
        }
        return linkedHashSet;
    }

    public static void clearMountChoices(File file, File file2, Set<String> set) throws IOException {
        if (file2 != null) {
            clearMountChoices(new File(file2, MOUNT_PREFS), set);
        }
        clearMountChoices(new File(new File(file, "garrysmod"), MOUNT_PREFS), set);
    }

    public static boolean clearMountChoices(File file, Set<String> set) throws IOException {
        int i;
        Path path = file.toPath();
        if (set.isEmpty() || Files.isSymbolicLink(path) || !Files.isRegularFile(path, new LinkOption[0]) || Files.size(path) > MOUNT_PREFS_LIMIT) {
            return false;
        }
        HashSet hashSet = new HashSet();
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            hashSet.add(asciiLower(new String(it.next().getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1)));
        }
        String str = new String(Files.readAllBytes(path), StandardCharsets.ISO_8859_1);
        StringBuilder sb = new StringBuilder(str.length());
        int i2 = 0;
        boolean z = false;
        while (i2 < str.length()) {
            int i3 = i2;
            while (i3 < str.length() && str.charAt(i3) != '\n' && str.charAt(i3) != '\r') {
                i3++;
            }
            if (i3 < str.length()) {
                i = (str.startsWith("\r\n", i3) ? 2 : 1) + i3;
            } else {
                i = i3;
            }
            String strSubstring = str.substring(i2, i3);
            int iMax = Math.max(strSubstring.lastIndexOf(32), strSubstring.lastIndexOf(9));
            String strReplaceAll = "";
            if (iMax >= 0 && iMax + 1 < strSubstring.length()) {
                strReplaceAll = strSubstring.substring(0, iMax).replaceAll("\\s+$", "");
            }
            if (strReplaceAll.isEmpty() || !hashSet.contains(asciiLower(strReplaceAll))) {
                sb.append((CharSequence) str, i2, i);
            } else {
                z = true;
            }
            i2 = i;
        }
        if (!z) {
            return false;
        }
        File file2 = new File(file.getParentFile(), "." + file.getName() + ".tmp");
        FileOutputStream fileOutputStream = new FileOutputStream(file2);
        try {
            fileOutputStream.write(sb.toString().getBytes(StandardCharsets.ISO_8859_1));
            fileOutputStream.getFD().sync();
            fileOutputStream.close();
            try {
                Files.move(file2.toPath(), path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                return true;
            } catch (IOException e) {
                Files.deleteIfExists(file2.toPath());
                throw e;
            }
        } catch (Throwable th) {
            try {
                fileOutputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private static String asciiLower(String str) {
        StringBuilder sb = new StringBuilder(str.length());
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt >= 'A' && cCharAt <= 'Z') {
                cCharAt = (char) (cCharAt + ' ');
            }
            sb.append(cCharAt);
        }
        return sb.toString();
    }

    public static List<Addon> listAll(File file) {
        ArrayList arrayList = new ArrayList(list(file));
        arrayList.addAll(listLocal(file));
        return Collections.unmodifiableList(arrayList);
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0048  */
    /* JADX WARN: Code duplicated, block: B:35:0x0091  */
    /* JADX WARN: Code duplicated, block: B:36:0x0095  */
    /* JADX WARN: Code duplicated, block: B:38:0x0099  */
    /* JADX WARN: Code duplicated, block: B:44:0x00a9  */
    /* JADX WARN: Code duplicated, block: B:46:0x00b0  */
    /* JADX WARN: Code duplicated, block: B:52:0x00c6  */
    /* JADX WARN: Code duplicated, block: B:68:0x009e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public static List<Addon> listLocal(File file) {
        Kind kind;
        String lowerCase;
        long jTreeSize;
        JSONObject jSONObjectFolderMeta;
        boolean z;
        TreeMap treeMap = new TreeMap();
        HashSet hashSet = new HashSet();
        boolean[] zArr = {true, false};
        int i = 0;
        for (int i2 = 2; i < i2; i2 = 2) {
            boolean z2 = zArr[i];
            File[] fileArrListFiles = (z2 ? enabledRoot(file) : disabledRoot(file)).listFiles();
            if (fileArrListFiles != null) {
                Arrays.sort(fileArrListFiles);
                int i3 = 0;
                for (int length = fileArrListFiles.length; i3 < length; length = length) {
                    File file2 = fileArrListFiles[i3];
                    String name = file2.getName();
                    if (!name.startsWith(".") && !exists(copyMarker(file2))) {
                        try {
                            BasicFileAttributes attributes = Files.readAttributes(file2.toPath(), (Class<BasicFileAttributes>) BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                            if (!attributes.isSymbolicLink()) {
                                if (attributes.isDirectory()) {
                                    if (!isWorkshopFolder(file2)) {
                                        kind = Kind.LOCAL_FOLDER;
                                        lowerCase = name.toLowerCase(Locale.ROOT);
                                        if (treeMap.containsKey(lowerCase)) {
                                            hashSet.add(lowerCase);
                                        } else {
                                            if (kind == Kind.LOCAL_GMA) {
                                                jTreeSize = attributes.size();
                                            } else {
                                                try {
                                                    jTreeSize = treeSize(file2);
                                                } catch (IOException unused) {
                                                    jTreeSize = 0;
                                                }
                                            }
                                            if (kind == Kind.LOCAL_GMA) {
                                                jSONObjectFolderMeta = gmaMeta(file2);
                                            } else {
                                                jSONObjectFolderMeta = folderMeta(file2);
                                            }
                                            JSONObject jSONObject = jSONObjectFolderMeta;
                                            if (kind == Kind.LOCAL_FOLDER || !BUILTIN.contains(lowerCase)) {
                                                z = false;
                                            } else {
                                                z = true;
                                            }
                                            treeMap.put(lowerCase, new Addon(kind, name, file2, z2, jSONObject, false, jTreeSize, z));
                                        }
                                    }
                                } else if (attributes.isRegularFile() && GmaArchive.isArchiveName(name)) {
                                    kind = Kind.LOCAL_GMA;
                                    lowerCase = name.toLowerCase(Locale.ROOT);
                                    if (treeMap.containsKey(lowerCase)) {
                                        hashSet.add(lowerCase);
                                    } else {
                                        if (kind == Kind.LOCAL_GMA) {
                                            jTreeSize = attributes.size();
                                        } else {
                                            jTreeSize = treeSize(file2);
                                        }
                                        if (kind == Kind.LOCAL_GMA) {
                                            jSONObjectFolderMeta = gmaMeta(file2);
                                        } else {
                                            jSONObjectFolderMeta = folderMeta(file2);
                                        }
                                        JSONObject jSONObject2 = jSONObjectFolderMeta;
                                        if (kind == Kind.LOCAL_FOLDER) {
                                            z = false;
                                        } else {
                                            z = false;
                                        }
                                        treeMap.put(lowerCase, new Addon(kind, name, file2, z2, jSONObject2, false, jTreeSize, z));
                                    }
                                }
                            }
                        } catch (IOException unused2) {
                        }
                    }
                    i3++;
                    fileArrListFiles = fileArrListFiles;
                }
            }
            i++;
        }
        ArrayList arrayList = new ArrayList();
        for (Map.Entry entry : treeMap.entrySet()) {
            Addon addon = (Addon) entry.getValue();
            if (hashSet.contains(entry.getKey())) {
                addon = new Addon(addon.kind, addon.id, addon.folder, addon.enabled, addon.meta, true, addon.size, addon.builtin);
            }
            arrayList.add(addon);
        }
        arrayList.sort(new Comparator() { // from class: com.gmodvr.flat.GmodAddons$$ExternalSyntheticLambda2
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return GmodAddons.lambda$listLocal$3((GmodAddons.Addon) obj, (GmodAddons.Addon) obj2);
            }
        });
        return Collections.unmodifiableList(arrayList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$listLocal$3(Addon addon, Addon addon2) {
        int iCompare = String.CASE_INSENSITIVE_ORDER.compare(addon.title(), addon2.title());
        return iCompare != 0 ? iCompare : addon.id.compareTo(addon2.id);
    }

    /* JADX WARN: Code duplicated, block: B:15:0x004b  */
    /* JADX WARN: Code duplicated, block: B:24:0x0089  */
    /* JADX WARN: Code duplicated, block: B:26:0x0091  */
    /* JADX WARN: Code duplicated, block: B:29:0x009c  */
    /* JADX WARN: Code duplicated, block: B:32:0x00ab  */
    public static JSONObject folderMeta(File file) {
        String strReplace;
        String strOptString;
        String strOptString2;
        Matcher matcher;
        String lowerCase;
        String small;
        Map<String, String> mapKeyValues;
        String orDefault;
        String small2 = readSmall(new File(file, "addon.json"));
        if (small2 != null) {
            try {
                JSONObject jSONObject = new JSONObject(small2);
                strReplace = jSONObject.optString(MessageBundle.TITLE_ENTRY, "");
                try {
                    strOptString = jSONObject.optString("author", "");
                    try {
                        strOptString2 = jSONObject.optString("description", "");
                        try {
                            lowerCase = jSONObject.optString("type", "").toLowerCase(Locale.ROOT);
                        } catch (JSONException unused) {
                            matcher = Pattern.compile("\"title\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(small2);
                            if (matcher.find()) {
                                strReplace = matcher.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
                            }
                            lowerCase = "";
                        }
                    } catch (JSONException unused2) {
                        strOptString2 = "";
                    }
                } catch (JSONException unused3) {
                    strOptString = "";
                    strOptString2 = strOptString;
                    matcher = Pattern.compile("\"title\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(small2);
                    if (matcher.find()) {
                        strReplace = matcher.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
                    }
                    lowerCase = "";
                    if (strReplace.trim().isEmpty()) {
                        mapKeyValues = keyValues(small);
                        if (mapKeyValues.containsKey("name")) {
                            orDefault = mapKeyValues.getOrDefault(MessageBundle.TITLE_ENTRY, "");
                        } else {
                            orDefault = mapKeyValues.get("name");
                        }
                        strReplace = orDefault;
                        if (strOptString.isEmpty()) {
                            strOptString = mapKeyValues.getOrDefault("author_name", "");
                        }
                        if (strOptString2.isEmpty()) {
                            strOptString2 = mapKeyValues.getOrDefault("info", "");
                        }
                    }
                    return localMeta(strReplace, strOptString, strOptString2, lowerCase);
                }
            } catch (JSONException unused4) {
                strReplace = "";
                strOptString = strReplace;
            }
        } else {
            lowerCase = "";
            strReplace = lowerCase;
            strOptString = strReplace;
            strOptString2 = strOptString;
        }
        if (strReplace.trim().isEmpty() && (small = readSmall(new File(file, "addon.txt"))) != null) {
            mapKeyValues = keyValues(small);
            if (mapKeyValues.containsKey("name")) {
                orDefault = mapKeyValues.getOrDefault(MessageBundle.TITLE_ENTRY, "");
            } else {
                orDefault = mapKeyValues.get("name");
            }
            strReplace = orDefault;
            if (strOptString.isEmpty()) {
                strOptString = mapKeyValues.getOrDefault("author_name", "");
            }
            if (strOptString2.isEmpty()) {
                strOptString2 = mapKeyValues.getOrDefault("info", "");
            }
        }
        return localMeta(strReplace, strOptString, strOptString2, lowerCase);
    }

    public static JSONObject gmaMeta(File file) {
        try {
            GmaArchive.Info headerAny = GmaArchive.readHeaderAny(file);
            return localMeta(headerAny.title, placeholder(headerAny.author.trim(), "author", "author name", "no author provided"), placeholder(headerAny.description.trim(), "description", "no description provided"), headerAny.type);
        } catch (IOException | RuntimeException unused) {
            return localMeta("", "", "", "");
        }
    }

    private static JSONObject localMeta(String str, String str2, String str3, String str4) {
        try {
            return new JSONObject().put(MessageBundle.TITLE_ENTRY, clean(str)).put("author", clean(str2)).put("description", str3 == null ? "" : str3.trim()).put("type", clean(str4));
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String clean(String str) {
        if (str == null) {
            return "";
        }
        String strTrim = str.replaceAll("\\p{Cntrl}+", " ").trim();
        return strTrim.length() > 200 ? strTrim.substring(0, 200).trim() : strTrim;
    }

    private static String readSmall(File file) {
        try {
            if (!Files.isSymbolicLink(file.toPath()) && file.isFile() && file.length() <= META_LIMIT) {
                return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            }
        } catch (IOException unused) {
        }
        return null;
    }

    public static Map<String, String> keyValues(String str) {
        String string;
        int i;
        HashMap map = new HashMap();
        int length = str.length();
        int i2 = 0;
        int iMax = 0;
        while (true) {
            String str2 = null;
            while (i2 < length) {
                char cCharAt = str.charAt(i2);
                if (Character.isWhitespace(cCharAt) || cCharAt == 65279) {
                    i2++;
                } else if (cCharAt == '/' && (i = i2 + 1) < length && str.charAt(i) == '/') {
                    while (i2 < length && str.charAt(i2) != '\n') {
                        i2++;
                    }
                } else {
                    if (cCharAt == '{') {
                        iMax++;
                    } else if (cCharAt == '}') {
                        iMax = Math.max(0, iMax - 1);
                    } else {
                        if (cCharAt == '\"') {
                            StringBuilder sb = new StringBuilder();
                            int i3 = i2 + 1;
                            while (i3 < length && str.charAt(i3) != '\"') {
                                int i4 = i3 + 1;
                                char cCharAt2 = str.charAt(i3);
                                if (cCharAt2 == '\\' && i4 < length && (str.charAt(i4) == '\"' || str.charAt(i4) == '\\')) {
                                    i3 += 2;
                                    cCharAt2 = str.charAt(i4);
                                } else {
                                    i3 = i4;
                                }
                                sb.append(cCharAt2);
                            }
                            i2 = i3 + 1;
                            string = sb.toString();
                        } else {
                            int i5 = i2;
                            while (i5 < length && !Character.isWhitespace(str.charAt(i5)) && "{}\"".indexOf(str.charAt(i5)) < 0) {
                                i5++;
                            }
                            String strSubstring = str.substring(i2, i5);
                            if (strSubstring.startsWith("[")) {
                                i2 = i5;
                            } else {
                                int i6 = i5;
                                string = strSubstring;
                                i2 = i6;
                            }
                        }
                        if (str2 == null) {
                            str2 = string;
                        } else if (iMax <= 1) {
                            map.putIfAbsent(str2.toLowerCase(Locale.ROOT), string);
                        }
                    }
                    i2++;
                }
            }
            return map;
        }
    }

    private static File requireLocal(File file, Addon addon) throws IOException {
        File file2 = new File(addon.enabled ? enabledRoot(file) : disabledRoot(file), addon.id);
        if (!file2.getAbsoluteFile().equals(addon.folder.getAbsoluteFile()) || !exists(file2) || Files.isSymbolicLink(file2.toPath()) || (addon.kind != Kind.LOCAL_GMA ? !file2.isDirectory() : !Files.isRegularFile(file2.toPath(), LinkOption.NOFOLLOW_LINKS))) {
            throw new IOException("Addon changed while the menu was open");
        }
        return file2;
    }

    public static Addon setLocalEnabled(File file, Addon addon, boolean z) throws IOException {
        if (addon.builtin) {
            throw new IOException(addon.title() + " is part of GDroid and stays enabled");
        }
        if (addon.conflict) {
            throw new IOException(addon.id + " exists both enabled and disabled; remove one first");
        }
        if (addon.enabled == z) {
            return addon;
        }
        File fileRequireLocal = requireLocal(file, addon);
        File fileEnabledRoot = z ? enabledRoot(file) : disabledRoot(file);
        File file2 = new File(fileEnabledRoot, addon.id);
        if (!exists(file2)) {
            SteamFiles.mkdir(fileEnabledRoot);
            relocate(fileRequireLocal, file2);
            return new Addon(addon.kind, addon.id, file2, z, addon.meta, false, addon.size, false);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(addon.id);
        sb.append(" already exists in the ");
        sb.append(z ? "enabled" : "disabled");
        sb.append(" list");
        throw new IOException(sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$static$4(Path path, Path path2) throws IOException {
        Files.move(path, path2, new CopyOption[0]);
    }

    private static void relocate(File file, File file2) throws IOException {
        try {
            rename.move(file.toPath(), file2.toPath());
        } catch (FileAlreadyExistsException e) {
            throw e;
        } catch (IOException e2) {
            if (exists(file2)) {
                throw e2;
            }
            try {
                copyTree(file, file2);
                try {
                    SteamFiles.deleteTree(file);
                } catch (IOException e3) {
                    throw new IOException(file2.getName() + " was copied into " + file2.getParentFile().getName() + ", but its old copy could not be removed (" + e3.getMessage() + "). Delete " + file.getAbsolutePath() + " by hand.", e3);
                }
            } catch (IOException e4) {
                try {
                    if (exists(file2)) {
                        SteamFiles.deleteTree(file2);
                    }
                } catch (IOException unused) {
                }
                IOException iOException = new IOException("Android refused to move " + file.getName() + " (" + e2.getMessage() + ") and copying it failed (" + e4.getMessage() + ")", e4);
                iOException.addSuppressed(e2);
                throw iOException;
            }
        }
    }

    private static void copyTree(File file, File file2) throws IOException {
        if (Files.isSymbolicLink(file.toPath())) {
            throw new IOException("Symbolic links are not copied: " + file.getName());
        }
        if (!file.isDirectory()) {
            Files.copy(file.toPath(), file2.toPath(), new CopyOption[0]);
            file2.setLastModified(file.lastModified());
            return;
        }
        if (!file2.mkdir()) {
            throw new IOException("Cannot create " + file2.getName());
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            throw new IOException("Cannot read " + file.getName());
        }
        for (File file3 : fileArrListFiles) {
            copyTree(file3, new File(file2, file3.getName()));
        }
    }

    public static void removeLocal(File file, Addon addon) throws IOException {
        if (addon.builtin) {
            throw new IOException(addon.title() + " is part of GDroid and cannot be removed here");
        }
        File fileRequireLocal = requireLocal(file, addon);
        File fileDisabledRoot = disabledRoot(file);
        SteamFiles.mkdir(fileDisabledRoot);
        File[] fileArrListFiles = fileDisabledRoot.listFiles(new FilenameFilter() { // from class: com.gmodvr.flat.GmodAddons$$ExternalSyntheticLambda5
            @Override // java.io.FilenameFilter
            public final boolean accept(File file2, String str) {
                return GmodAddons.lambda$removeLocal$5(file2, str);
            }
        });
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                deleteWithoutFollowing(file2.toPath());
            }
        }
        File file3 = new File(fileDisabledRoot, ".removing-local-" + UUID.randomUUID());
        Files.move(fileRequireLocal.toPath(), file3.toPath(), new CopyOption[0]);
        deleteWithoutFollowing(file3.toPath());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$removeLocal$5(File file, String str) {
        return str.startsWith(".removing-local-");
    }

    private static void deleteWithoutFollowing(Path path) throws IOException {
        try {
            if (Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS).isDirectory()) {
                DirectoryStream<Path> directoryStreamNewDirectoryStream = Files.newDirectoryStream(path);
                try {
                    Iterator<Path> it = directoryStreamNewDirectoryStream.iterator();
                    while (it.hasNext()) {
                        deleteWithoutFollowing(it.next());
                    }
                    directoryStreamNewDirectoryStream.close();
                } catch (Throwable th) {
                    if (directoryStreamNewDirectoryStream != null) {
                        try {
                            directoryStreamNewDirectoryStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
            Files.deleteIfExists(path);
        } catch (NoSuchFileException unused) {
        }
    }

    public static String sizeText(long j) {
        if (j < 1024) {
            return j + " B";
        }
        if (j < META_LIMIT) {
            return String.format(Locale.ROOT, "%.0f KiB", Double.valueOf(j / 1024.0d));
        }
        if (j < 1073741824) {
            return String.format(Locale.ROOT, "%.1f MiB", Double.valueOf(j / 1048576.0d));
        }
        return String.format(Locale.ROOT, "%.2f GiB", Double.valueOf(j / 1.073741824E9d));
    }
}
