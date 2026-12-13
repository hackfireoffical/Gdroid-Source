package com.gmodvr.flat;

import com.android.tools.r8.RecordTag;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/* JADX INFO: loaded from: classes.dex */
final class GameStorageTransfer {
    private static final String SOURCE_CHANGED = "Game files changed during the move. Retry when they are idle.";
    private static final List<String> OWNED = Arrays.asList("garrysmod", ContentComponent.SOURCEENGINE_DIR);
    private static final List<String> REQUIRED = Arrays.asList("garrysmod", ContentComponent.SOURCEENGINE_DIR, ContentComponent.PLATFORM_DIR);
    static final List<String> MOUNTED_GAMES = Arrays.asList("ep2", ContentComponent.EPISODIC_DIR, "lostcoast", "hl2", "portal", "cstrike", "hl1", "hl1mp", "hl2mp", "dod");
    static final String ORIGIN_FILE = ".gdroid-storage-origin";
    private static final List<String> INSTALL_METADATA = Arrays.asList(".nomedia", ".sourceandroid-complete", ".portal2android-complete", ".sourceandroid-source", ".steam-downloads-join", ".steam-downloads-game", ORIGIN_FILE);

    public static final class Origin extends RecordTag {
        static final String CUSTOM = "custom";
        static final String DEFAULT = "default";
        static final String LEGACY = "legacy";
        static final String LOCATED = "located";
        private final String kind;
        private final String profile;
        private final File root;

        private /* synthetic */ boolean $record$equals(Object obj) {
            if (obj != null && Origin.class == obj.getClass()) {
                return Arrays.equals($record$getFieldsAsObjects(), ((Origin) obj).$record$getFieldsAsObjects());
            }
            return false;
        }

        private /* synthetic */ Object[] $record$getFieldsAsObjects() {
            return new Object[]{this.root, this.kind, this.profile};
        }

        public Origin(File root, String kind, String profile) {
            this.root = root;
            this.kind = kind;
            this.profile = profile;
        }

        public final boolean equals(Object obj) {
            return $record$equals(obj);
        }

        public final int hashCode() {
            return GameStorageTransfer$Entry$$ExternalSyntheticRecord0.m(Origin.class, $record$getFieldsAsObjects());
        }

        public String kind() {
            return this.kind;
        }

        public String profile() {
            return this.profile;
        }

        public File root() {
            return this.root;
        }

        public final String toString() {
            return GameStorageTransfer$Entry$$ExternalSyntheticRecord1.m($record$getFieldsAsObjects(), Origin.class, "root;kind;profile");
        }

        public boolean returnsHere() {
            return CUSTOM.equals(this.kind) || LOCATED.equals(this.kind);
        }

        public boolean custom() {
            return CUSTOM.equals(this.kind);
        }
    }

    public static List<String> depots(File file) {
        ArrayList arrayList = new ArrayList(REQUIRED);
        if (file != null) {
            Iterator<String> it = GameFolder.GMOD_HL2_PACKS.iterator();
            while (it.hasNext()) {
                if ("hl2".equals(GameFolder.hl2PackFolder(file, it.next()))) {
                    arrayList.add("hl2");
                    break;
                }
            }
        }
        return arrayList;
    }

    public static List<String> keptCopies(File file) {
        ArrayList arrayList = new ArrayList();
        if (file == null) {
            return arrayList;
        }
        for (String str : depots(file)) {
            if (!OWNED.contains(str) && Files.isDirectory(new File(file, str).toPath(), LinkOption.NOFOLLOW_LINKS)) {
                arrayList.add(str);
            }
        }
        return arrayList;
    }

    public static List<String> gamesLeftInPlace(File file) {
        ArrayList arrayList = new ArrayList();
        if (file == null) {
            return arrayList;
        }
        List<String> listDepots = depots(file);
        for (String str : MOUNTED_GAMES) {
            if (!listDepots.contains(str) && new File(file, str).isDirectory()) {
                arrayList.add(str);
            }
        }
        return arrayList;
    }

    public static final class Plan extends RecordTag {
        private final List<String> copied;
        private final long copiedBytes;
        private final List<String> inPlace;
        private final List<String> kept;
        private final long keptBytes;

        private /* synthetic */ boolean $record$equals(Object obj) {
            if (obj != null && Plan.class == obj.getClass()) {
                return Arrays.equals($record$getFieldsAsObjects(), ((Plan) obj).$record$getFieldsAsObjects());
            }
            return false;
        }

        private /* synthetic */ Object[] $record$getFieldsAsObjects() {
            return new Object[]{this.copied, Long.valueOf(this.copiedBytes), this.kept, Long.valueOf(this.keptBytes), this.inPlace};
        }

        public Plan(List<String> copied, long copiedBytes, List<String> kept, long keptBytes, List<String> inPlace) {
            this.copied = copied;
            this.copiedBytes = copiedBytes;
            this.kept = kept;
            this.keptBytes = keptBytes;
            this.inPlace = inPlace;
        }

        public List<String> copied() {
            return this.copied;
        }

        public long copiedBytes() {
            return this.copiedBytes;
        }

        public final boolean equals(Object obj) {
            return $record$equals(obj);
        }

        public final int hashCode() {
            return GameStorageTransfer$Entry$$ExternalSyntheticRecord0.m(Plan.class, $record$getFieldsAsObjects());
        }

        public List<String> inPlace() {
            return this.inPlace;
        }

        public List<String> kept() {
            return this.kept;
        }

        public long keptBytes() {
            return this.keptBytes;
        }

        public final String toString() {
            return GameStorageTransfer$Entry$$ExternalSyntheticRecord1.m($record$getFieldsAsObjects(), Plan.class, "copied;copiedBytes;kept;keptBytes;inPlace");
        }
    }

    public static Plan plan(File file) throws IOException {
        ArrayList arrayList = new ArrayList();
        List<String> listKeptCopies = keptCopies(file);
        for (String str : depots(file)) {
            if (new File(file, str).isDirectory()) {
                arrayList.add(str);
            }
        }
        return new Plan(arrayList, size(file, arrayList), listKeptCopies, size(file, listKeptCopies), gamesLeftInPlace(file));
    }

    public static long size(File file, List<String> list) throws IOException {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            scan(file.toPath(), it.next(), linkedHashMap);
        }
        Iterator it2 = linkedHashMap.values().iterator();
        long j = 0;
        while (it2.hasNext()) {
            j += ((Entry) it2.next()).size;
        }
        return j;
    }

    public static boolean activatePrivate(File file, File file2, boolean z, Origin origin, File file3, MoveImporter.Progress progress) throws IOException {
        File fileStaging = staging(file2);
        Storage.delete(fileStaging);
        try {
            List<String> listDepots = depots(file);
            Map<Path, Entry> mapCopy = copy(file, fileStaging, listDepots, progress);
            if (origin != null) {
                writeOrigin(fileStaging, origin);
            }
            linkGames(fileStaging, file3);
            progress.update("Switching to private game storage…", 99);
            if (!snapshot(file, listDepots).equals(mapCopy)) {
                throw new IOException(SOURCE_CHANGED);
            }
            Files.move(fileStaging.toPath(), file2.toPath(), StandardCopyOption.ATOMIC_MOVE);
            boolean z2 = !z || file == null || removeCopied(file.toPath(), mapCopy);
            Storage.delete(fileStaging);
            return z2;
        } catch (Throwable th) {
            Storage.delete(fileStaging);
            throw th;
        }
    }

    public static void copyToShared(File file, File file2, MoveImporter.Progress progress) throws IOException {
        if (!snapshot(file, null).equals(copy(file, file2, null, progress))) {
            throw new IOException(SOURCE_CHANGED);
        }
    }

    /* JADX WARN: Code duplicated, block: B:51:0x00ad A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:57:0x002d A[SYNTHETIC] */
    public static void linkGames(File file, File file2) {
        if (file.isDirectory()) {
            Iterator<String> it = GameFolder.GMOD_HL2_PACKS.iterator();
            boolean zEquals = true;
            while (it.hasNext()) {
                zEquals &= ContentComponent.SOURCEENGINE_DIR.equals(GameFolder.hl2PackFolder(file, it.next()));
            }
            for (String str : MOUNTED_GAMES) {
                Path path = new File(file, str).toPath();
                File file3 = file2 == null ? null : new File(file2, str);
                boolean z = file3 != null && file3.isDirectory() && (zEquals || !"hl2".equals(str)) && !file3.getAbsoluteFile().toPath().normalize().startsWith(file.getAbsoluteFile().toPath().normalize());
                try {
                    if (Files.isSymbolicLink(path)) {
                        if (!z || !Files.readSymbolicLink(path).equals(file3.getAbsoluteFile().toPath())) {
                            Files.delete(path);
                            if (z) {
                                Files.createSymbolicLink(path, file3.getAbsoluteFile().toPath(), new FileAttribute[0]);
                            }
                        }
                    } else if (!Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
                        if (z) {
                            Files.createSymbolicLink(path, file3.getAbsoluteFile().toPath(), new FileAttribute[0]);
                        }
                    }
                } catch (IOException | SecurityException | UnsupportedOperationException unused) {
                }
            }
        }
    }

    private static void writeOrigin(File file, Origin origin) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("root", origin.root().getAbsolutePath());
        properties.setProperty("kind", origin.kind());
        if (origin.profile() != null) {
            properties.setProperty("profile", origin.profile());
        }
        OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(new File(file, ORIGIN_FILE)), StandardCharsets.UTF_8);
        try {
            properties.store(outputStreamWriter, (String) null);
            outputStreamWriter.close();
        } catch (Throwable th) {
            try {
                outputStreamWriter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static Origin origin(File file) {
        File file2 = new File(file, ORIGIN_FILE);
        if (!file2.isFile()) {
            return null;
        }
        Properties properties = new Properties();
        try {
            InputStreamReader inputStreamReader = new InputStreamReader(new FileInputStream(file2), StandardCharsets.UTF_8);
            try {
                properties.load(inputStreamReader);
                inputStreamReader.close();
                String property = properties.getProperty("root");
                String property2 = properties.getProperty("kind");
                if (property == null || property.isEmpty() || property2 == null) {
                    return null;
                }
                return new Origin(new File(property), property2, properties.getProperty("profile"));
            } catch (Throwable th) {
                try {
                    inputStreamReader.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException | IllegalArgumentException unused) {
            return null;
        }
    }

    public static File returnRoot(File file, File file2) {
        Origin origin = origin(file);
        if (origin != null && origin.returnsHere() && origin.root().isDirectory()) {
            Path path = new File(origin.root(), ".gdroid-write-test").toPath();
            try {
                Files.deleteIfExists(path);
                Files.createFile(path, new FileAttribute[0]);
                Files.delete(path);
                return origin.root();
            } catch (IOException | SecurityException unused) {
            }
        }
        return file2;
    }

    private static File retired(File file) {
        return new File(file.getParentFile(), ".srceng-storage-retired");
    }

    private static File staging(File file) {
        return new File(file.getParentFile(), ".srceng-storage-pending");
    }

    public static void cleanUp(File file) throws IOException {
        Storage.delete(retired(file));
        Storage.delete(staging(file));
    }

    public static boolean deactivatePrivate(File file) throws IOException {
        File fileRetired = retired(file);
        Storage.delete(fileRetired);
        Files.move(file.toPath(), fileRetired.toPath(), StandardCopyOption.ATOMIC_MOVE);
        try {
            Storage.delete(fileRetired);
            return true;
        } catch (IOException | SecurityException unused) {
            return false;
        }
    }

    public static final class Entry extends RecordTag {
        private final boolean directory;
        private final FileTime modified;
        private final long size;

        public final /* synthetic */ boolean $record$equals(Object obj) {
            if (obj != null && Entry.class == obj.getClass()) {
                return Arrays.equals($record$getFieldsAsObjects(), ((Entry) obj).$record$getFieldsAsObjects());
            }
            return false;
        }

        public final /* synthetic */ Object[] $record$getFieldsAsObjects() {
            return new Object[]{Boolean.valueOf(this.directory), Long.valueOf(this.size), this.modified};
        }

        private Entry(boolean directory, long size, FileTime modified) {
            this.directory = directory;
            this.size = size;
            this.modified = modified;
        }

        public boolean directory() {
            return this.directory;
        }

        public final boolean equals(Object obj) {
            return $record$equals(obj);
        }

        public final int hashCode() {
            return GameStorageTransfer$Entry$$ExternalSyntheticRecord0.m(Entry.class, $record$getFieldsAsObjects());
        }

        public FileTime modified() {
            return this.modified;
        }

        public long size() {
            return this.size;
        }

        public final String toString() {
            return GameStorageTransfer$Entry$$ExternalSyntheticRecord1.m($record$getFieldsAsObjects(), Entry.class, "directory;size;modified");
        }
    }

    private static boolean removeCopied(Path path, Map<Path, Entry> map) {
        ArrayList<Path> arrayList = new ArrayList(map.keySet());
        Collections.reverse(arrayList);
        boolean z = true;
        for (Path path2 : arrayList) {
            if (OWNED.contains(path2.getName(0).toString())) {
                Path pathResolve = path.resolve(path2);
                Entry entry = map.get(path2);
                try {
                    BasicFileAttributes attributes = Files.readAttributes(pathResolve, (Class<BasicFileAttributes>) BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (entry.directory) {
                        if (attributes.isDirectory()) {
                            Files.delete(pathResolve);
                        } else {
                            z = false;
                        }
                    } else if (attributes.isRegularFile() && attributes.size() == entry.size && attributes.lastModifiedTime().equals(entry.modified)) {
                        Files.delete(pathResolve);
                    } else {
                        z = false;
                    }
                } catch (NoSuchFileException unused) {
                } catch (IOException | SecurityException unused2) {
                }
            }
        }
        return z;
    }

    private static void scan(final Path path, String str, final Map<Path, Entry> map) throws IOException {
        Path pathResolve = path.resolve(str);
        if (Files.notExists(pathResolve, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        Files.walkFileTree(pathResolve, new SimpleFileVisitor<Path>() { // from class: com.gmodvr.flat.GameStorageTransfer.1
            @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
            public FileVisitResult preVisitDirectory(Path path2, BasicFileAttributes basicFileAttributes) {
                map.put(path.relativize(path2), new Entry(true, 0L, null));
                return FileVisitResult.CONTINUE;
            }

            @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
            public FileVisitResult visitFile(Path path2, BasicFileAttributes basicFileAttributes) throws IOException {
                if (!basicFileAttributes.isRegularFile()) {
                    throw new IOException("Cannot transfer a link or special file: " + path2);
                }
                map.put(path.relativize(path2), new Entry(false, basicFileAttributes.size(), basicFileAttributes.lastModifiedTime()));
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static Map<Path, Entry> snapshot(File file, List<String> list) throws IOException {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (file != null && file.isDirectory()) {
            if (list == null) {
                DirectoryStream<Path> directoryStreamNewDirectoryStream = Files.newDirectoryStream(file.toPath());
                try {
                    for (Path path : directoryStreamNewDirectoryStream) {
                        String string = path.getFileName().toString();
                        if (!INSTALL_METADATA.contains(string) && !Files.isSymbolicLink(path)) {
                            scan(file.toPath(), string, linkedHashMap);
                        }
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
            } else {
                Iterator<String> it = list.iterator();
                while (it.hasNext()) {
                    scan(file.toPath(), it.next(), linkedHashMap);
                }
            }
        }
        return linkedHashMap;
    }

    private static IOException conflict(Path path) {
        return new IOException("A different game file or folder already exists at " + path + ". Move the conflicting shared folder elsewhere, then retry.");
    }

    /* JADX WARN: Code duplicated, block: B:109:0x0263 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:143:? A[Catch: all -> 0x018a, SYNTHETIC, TRY_LEAVE, TryCatch #2 {all -> 0x018a, blocks: (B:52:0x0155, B:53:0x0160, B:55:0x0166, B:57:0x0182, B:60:0x018d, B:80:0x022f, B:82:0x023a, B:83:0x024e, B:84:0x0253, B:99:0x026c, B:98:0x0269, B:61:0x01a5, B:79:0x022c, B:92:0x0260, B:91:0x025d, B:87:0x0257, B:63:0x01b0, B:67:0x01c0, B:69:0x01c8, B:71:0x01db, B:76:0x021b, B:77:0x0220, B:78:0x0221, B:94:0x0263), top: B:111:0x0155, inners: #0, #1 }] */
    private static Map<Path, Entry> copy(File file, File file2, List<String> list, MoveImporter.Progress progress) throws IOException {
        progress.update("Checking game storage…", -1);
        boolean z = file != null && GameFolder.garrysModReady(file);
        Map<Path, Entry> mapSnapshot = snapshot(file, list);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Path path = file2.toPath();
        for (String str : OWNED) {
            Entry entry = mapSnapshot.get(Paths.get(str, new String[0]));
            if (entry != null) {
                if (!entry.directory) {
                    throw new IOException("Expected a game folder at " + new File(file, str));
                }
                LinkedHashMap linkedHashMap2 = new LinkedHashMap();
                scan(path, str, linkedHashMap2);
                for (Path path2 : linkedHashMap2.keySet()) {
                    if (!mapSnapshot.containsKey(path2)) {
                        throw conflict(path.resolve(path2));
                    }
                }
            }
        }
        byte[] bArr = new byte[262144];
        byte[] bArr2 = new byte[262144];
        long j = 0;
        for (Map.Entry<Path, Entry> entry2 : mapSnapshot.entrySet()) {
            Path key = entry2.getKey();
            Path pathResolve = path.resolve(key);
            Entry value = entry2.getValue();
            LinkOption linkOption = LinkOption.NOFOLLOW_LINKS;
            if (Files.notExists(pathResolve, linkOption)) {
                linkedHashMap.put(key, value);
                j += value.size;
                bArr2 = bArr2;
                z = z;
            } else {
                if (value.directory) {
                    if (!Files.isDirectory(pathResolve, linkOption)) {
                        throw conflict(pathResolve);
                    }
                } else {
                    if (Files.isRegularFile(pathResolve, linkOption) && Files.size(pathResolve) == value.size) {
                        if (!identical(file.toPath().resolve(key), pathResolve, value.size, bArr, bArr2, progress)) {
                        }
                    }
                    throw conflict(pathResolve);
                }
                j = j;
            }
            z = z;
            bArr2 = bArr2;
        }
        boolean z2 = z;
        long j2 = j;
        Storage.mkdir(file2);
        Path pathResolve2 = path.resolve(".gdroid-storage-transfer.part");
        Files.deleteIfExists(pathResolve2);
        long usableSpace = file2.getUsableSpace();
        if (j2 > usableSpace) {
            throw new IOException("Not enough free space to move the game. About " + GmodAddons.sizeText(j2) + " is needed, with " + GmodAddons.sizeText(usableSpace) + " available.");
        }
        try {
            Iterator it = linkedHashMap.entrySet().iterator();
            long j3 = 0;
            long j4 = 0;
            while (it.hasNext()) {
                Map.Entry entry3 = (Map.Entry) it.next();
                Path path3 = (Path) entry3.getKey();
                Path pathResolve3 = path.resolve(path3);
                Entry entry4 = (Entry) entry3.getValue();
                if (entry4.directory) {
                    Storage.mkdir(pathResolve3.toFile());
                } else {
                    Iterator it2 = it;
                    Files.createFile(pathResolve2, new FileAttribute[0]);
                    long j5 = j3;
                    InputStream inputStreamNewInputStream = Files.newInputStream(file.toPath().resolve(path3), new OpenOption[0]);
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(pathResolve2.toFile());
                        long j6 = 0;
                        while (true) {
                            try {
                                int i = inputStreamNewInputStream.read(bArr);
                                Path path4 = path;
                                if (i == -1) {
                                    long j7 = j4;
                                    byte[] bArr3 = bArr;
                                    fileOutputStream.getFD().sync();
                                    fileOutputStream.close();
                                    inputStreamNewInputStream.close();
                                    if (j6 != entry4.size) {
                                        throw new IOException(SOURCE_CHANGED);
                                    }
                                    Files.move(pathResolve2, pathResolve3, new CopyOption[0]);
                                    j4 = j7 + j6;
                                    it = it2;
                                    path = path4;
                                    bArr = bArr3;
                                    j3 = j5;
                                    break;
                                }
                                byte[] bArr4 = bArr;
                                j6 += (long) i;
                                if (j6 > entry4.size) {
                                    throw new IOException(SOURCE_CHANGED);
                                }
                                fileOutputStream.write(bArr4, 0, i);
                                long jNanoTime = System.nanoTime();
                                if (jNanoTime - j5 > 250000000) {
                                    progress.update("Copying " + path3.getFileName(), (int) (((j4 + j6) * 98.0d) / Math.max(1L, j2)));
                                    j5 = jNanoTime;
                                }
                                path = path4;
                                bArr = bArr4;
                                j4 = j4;
                            } catch (Throwable th) {
                                try {
                                    fileOutputStream.close();
                                    throw th;
                                } catch (Throwable th2) {
                                    th.addSuppressed(th2);
                                    throw th;
                                }
                            }
                            if (inputStreamNewInputStream != null) {
                                throw th;
                            }
                            try {
                                inputStreamNewInputStream.close();
                                throw th;
                            } catch (Throwable th3) {
                                th.addSuppressed(th3);
                                throw th;
                            }
                        }
                    } catch (Throwable th4) {
                        if (inputStreamNewInputStream != null) {
                            throw th4;
                        }
                        inputStreamNewInputStream.close();
                        throw th4;
                    }
                }
            }
            Files.deleteIfExists(pathResolve2);
            if (z2) {
                GameFolder.checkGarrysMod(file2);
            }
            return mapSnapshot;
        } catch (Throwable th5) {
            Files.deleteIfExists(pathResolve2);
            throw th5;
        }
    }

    private static boolean identical(Path path, Path path2, long j, byte[] bArr, byte[] bArr2, MoveImporter.Progress progress) throws IOException {
        boolean z = false;
        DataInputStream dataInputStream = new DataInputStream(Files.newInputStream(path, new OpenOption[0]));
        try {
            DataInputStream dataInputStream2 = new DataInputStream(Files.newInputStream(path2, new OpenOption[0]));
            long j2 = j;
            long j3 = 0;
            while (j2 > 0) {
                try {
                    int iMin = (int) Math.min(bArr.length, j2);
                    dataInputStream.readFully(bArr, 0, iMin);
                    dataInputStream2.readFully(bArr2, 0, iMin);
                    if (Arrays.equals(bArr, bArr2)) {
                        j2 -= (long) iMin;
                        long jNanoTime = System.nanoTime();
                        if (jNanoTime - j3 > 250000000) {
                            progress.update("Checking files already in shared storage…", -1);
                            j3 = jNanoTime;
                        }
                    } else {
                        dataInputStream2.close();
                        dataInputStream.close();
                        return false;
                    }
                } catch (Throwable th) {
                    try {
                        dataInputStream2.close();
                        throw th;
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                        throw th;
                    }
                }
            }
            if (dataInputStream.read() == -1 && dataInputStream2.read() == -1) {
                z = true;
            }
            dataInputStream2.close();
            dataInputStream.close();
            return z;
        } catch (Throwable th3) {
            try {
                dataInputStream.close();
                throw th3;
            } catch (Throwable th4) {
                th3.addSuppressed(th4);
                throw th3;
            }
        }
    }
}
