package com.gmodvr.flat;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.io.SequenceInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongConsumer;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.tukaani.xz.common.Util;

/* JADX INFO: loaded from: classes.dex */
final class SteamWorkshop {
    private static final long MAX_EXPANDED = 107374182400L;
    static final long PACKED_LIMIT_ARMV7 = 2147483647L;
    private static final long RESERVE = 536870912;
    private boolean addonsOnly;
    private int archiveDepth;
    private final List<WorkshopIntegrity.Entry> checksums;
    private int entries;
    private long expanded;
    private GmaArchive.Info gmaInfo;
    private boolean keepPacked;
    private long limit;
    private int packedArchives;
    private long packedLimit;
    private final GameContentProfile profile;
    private final LongConsumer progress;
    private final Set<String> written;

    public SteamWorkshop() {
        this(null);
    }

    public SteamWorkshop(GameContentProfile gameContentProfile) {
        this(gameContentProfile, null);
    }

    public SteamWorkshop(GameContentProfile gameContentProfile, LongConsumer longConsumer) {
        this.written = new HashSet();
        this.checksums = new ArrayList();
        this.limit = MAX_EXPANDED;
        this.packedLimit = Util.VLI_MAX;
        this.profile = gameContentProfile;
        this.progress = longConsumer;
    }

    public SteamWorkshop limit(long j) {
        this.limit = Math.max(0L, Math.min(j, MAX_EXPANDED));
        return this;
    }

    public SteamWorkshop addonsOnly() {
        this.addonsOnly = true;
        return this;
    }

    public SteamWorkshop keepPacked(boolean z) {
        this.keepPacked = z;
        return this;
    }

    public SteamWorkshop packedLimit(long j) {
        this.packedLimit = j;
        return this;
    }

    public boolean packed() {
        return this.packedArchives > 0;
    }

    public void unpack(File file, File file2) throws Exception {
        SteamFiles.mkdir(file2);
        if (file.isDirectory()) {
            File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles == null) {
                throw new IOException("Cannot read Workshop content");
            }
            Arrays.sort(fileArrListFiles);
            for (File file3 : fileArrListFiles) {
                unpackEntry(file, file3, file2);
            }
        } else {
            unpackEntry(file.getParentFile(), file, file2);
        }
        if (this.entries == 0) {
            throw new IOException("This Workshop item contains no supported game content");
        }
    }

    private void unpackEntry(File file, File file2, File file3) throws Exception {
        String strReplace = file.toPath().relativize(file2.toPath()).toString().replace('\\', '/');
        SteamFiles.inside(file, strReplace);
        if (file2.isDirectory()) {
            File[] fileArrListFiles = file2.listFiles();
            if (fileArrListFiles == null) {
                throw new IOException("Cannot read Workshop folder");
            }
            for (File file4 : fileArrListFiles) {
                unpackEntry(file, file4, file3);
            }
            return;
        }
        if (strReplace.endsWith(".part") || strReplace.matches("(?i).*_[0-9]{3}\\.vpk")) {
            return;
        }
        int iMagic = magic(file2);
        if (this.addonsOnly) {
            addon(file2, strReplace, file3, iMagic);
            return;
        }
        if (iMagic == 1437209140) {
            vpk(file2, file3);
            return;
        }
        if (iMagic == 67324752) {
            zip(file2, file3);
            return;
        }
        String strContentPath = contentPath(strReplace, this.profile);
        if (this.profile == GameContentProfile.GARRYSMOD) {
            if (gmodContent(file2, strReplace, file3, iMagic)) {
                return;
            }
            if (iMagic == 1095588428 || ((strContentPath == null && (iMagic & 255) == 93) || strReplace.toLowerCase(Locale.ROOT).endsWith(".gma"))) {
                compressedGmodContent(file2, file3, iMagic == 1095588428);
                return;
            }
        }
        if (iMagic == 1347633750 && !strReplace.startsWith("maps/")) {
            String strReplaceAll = file2.getName().replaceAll("[^a-zA-Z0-9_.-]", "_");
            StringBuilder sb = new StringBuilder();
            sb.append("maps/");
            if (!strReplaceAll.endsWith(".bsp")) {
                strReplaceAll = strReplaceAll + ".bsp";
            }
            sb.append(strReplaceAll);
            strReplace = sb.toString();
        }
        String strContentPath2 = contentPath(strReplace, this.profile);
        if (strContentPath2 == null) {
            return;
        }
        FileInputStream fileInputStream = new FileInputStream(file2);
        try {
            write(file3, strContentPath2, fileInputStream, file2.length(), null);
            fileInputStream.close();
        } catch (Throwable th) {
            try {
                fileInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static String contentPath(String str) throws IOException {
        return contentPath(str, null);
    }

    public static String contentPath(String str, GameContentProfile gameContentProfile) throws IOException {
        String strRelative = SteamFiles.relative(str);
        String[] strArrSplit = strRelative.split("/");
        HashSet hashSet = new HashSet(Arrays.asList("maps", "models", "materials", "sound", "scripts", "resource", "particles", "scenes", "media", "expressions", "shaders", "gfx", "fonts"));
        if (gameContentProfile == GameContentProfile.GARRYSMOD) {
            Collections.addAll(hashSet, "lua", "gamemodes", "data_static", "saves", "dupes");
        }
        int i = 0;
        while (true) {
            if (i >= strArrSplit.length - 1) {
                i = -1;
                break;
            }
            if (hashSet.contains(strArrSplit[i].toLowerCase(Locale.ROOT))) {
                break;
            }
            i++;
        }
        if (i >= 0) {
            String strJoin = String.join("/", (CharSequence[]) Arrays.copyOfRange(strArrSplit, i, strArrSplit.length));
            String lowerCase = strJoin.toLowerCase(Locale.ROOT);
            if (GmaArchive.nativeBinary(lowerCase)) {
                throw new IOException("Workshop item requires native code, which this headset cannot load");
            }
            GameContentProfile gameContentProfile2 = GameContentProfile.GARRYSMOD;
            if (gameContentProfile == gameContentProfile2 && GmaArchive.isArchiveName(lowerCase)) {
                return null;
            }
            return gameContentProfile == gameContentProfile2 ? lowerCase : strJoin;
        }
        if (strArrSplit.length != 1 || !strRelative.toLowerCase(Locale.ROOT).endsWith(".bsp")) {
            return null;
        }
        return "maps/" + strRelative;
    }

    public GmaArchive.Info gmaInfo() {
        return this.gmaInfo;
    }

    public List<WorkshopIntegrity.Entry> checksums() {
        return new ArrayList(this.checksums);
    }

    private void addon(File file, String str, File file2, int i) throws Exception {
        if (i == 1145130311) {
            gma(file, file2);
            return;
        }
        if (i == 1095588428 || (i & 255) == 93) {
            File fileInside = SteamFiles.inside(file.getParentFile(), ".steam-gma-" + UUID.randomUUID());
            SteamFiles.mkdir(fileInside);
            try {
                File file3 = new File(fileInside, "content.bin");
                GmaArchive.decompress(file, i == 1095588428, file3, this.progress, this.limit - this.expanded);
                if (magic(file3) == 1145130311) {
                    gma(file3, file2);
                }
            } finally {
                SteamFiles.deleteTree(fileInside);
            }
        }
    }

    private void gma(File file, final File file2) throws Exception {
        if (this.keepPacked && file.length() <= this.packedLimit) {
            packedGma(file, file2);
            return;
        }
        GmaArchive.Info infoExtract = GmaArchive.extract(file, new GmaArchive$$ExternalSyntheticLambda1(), new GmaArchive.Writer() { // from class: com.gmodvr.flat.SteamWorkshop.1
            @Override // com.gmodvr.flat.GmaArchive.Writer
            public void write(String str, InputStream inputStream, long j, Long l) throws Exception {
                SteamWorkshop.this.write(file2, str, inputStream, j, l);
            }

            @Override // com.gmodvr.flat.GmaArchive.Writer
            public void skip(InputStream inputStream, long j) throws Exception {
                SteamWorkshop.this.drain(inputStream);
            }
        }, this.progress);
        if (this.gmaInfo == null) {
            this.gmaInfo = infoExtract;
        }
    }

    private void packedGma(File file, File file2) throws Exception {
        long j = this.expanded;
        long length = file.length();
        if (length > this.limit - j) {
            throw new IOException("Workshop archive is too large");
        }
        GmaArchive.Info infoExtract = GmaArchive.extract(file, new GmaArchive$$ExternalSyntheticLambda1(), new GmaArchive.Writer() { // from class: com.gmodvr.flat.SteamWorkshop.2
            private final byte[] buffer = new byte[Enums.EProtoAppType.k_EAppTypeBeta_VALUE];
            private final CRC32 crc = new CRC32();

            @Override // com.gmodvr.flat.GmaArchive.Writer
            public void write(String str, InputStream inputStream, long j2, Long l) throws Exception {
                SteamWorkshop steamWorkshop = SteamWorkshop.this;
                int i = steamWorkshop.entries + 1;
                steamWorkshop.entries = i;
                if (i > 200000 || !SteamWorkshop.this.written.add(str.toLowerCase(Locale.ROOT))) {
                    throw new IOException("Workshop archive has too many or conflicting files");
                }
                this.crc.reset();
                long j3 = 0;
                while (true) {
                    int i2 = inputStream.read(this.buffer);
                    if (i2 == -1) {
                        break;
                    }
                    SteamWorkshop.this.account(i2);
                    j3 += (long) i2;
                    this.crc.update(this.buffer, 0, i2);
                }
                if (j3 != j2 || (l != null && this.crc.getValue() != l.longValue())) {
                    throw new IOException("Workshop archive integrity check failed");
                }
            }

            @Override // com.gmodvr.flat.GmaArchive.Writer
            public void skip(InputStream inputStream, long j2) throws Exception {
                while (true) {
                    int i = inputStream.read(this.buffer);
                    if (i == -1) {
                        return;
                    } else {
                        SteamWorkshop.this.account(i);
                    }
                }
            }
        }, this.progress);
        if (infoExtract.keptFiles() == 0) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("content_");
        int i = this.packedArchives + 1;
        this.packedArchives = i;
        sb.append(i);
        sb.append(".gma");
        String string = sb.toString();
        Files.move(file.toPath(), SteamFiles.inside(file2, string).toPath(), new CopyOption[0]);
        this.checksums.add(new WorkshopIntegrity.Entry(string, length, infoExtract.fileCrc));
        this.expanded = j + length;
        if (this.gmaInfo == null) {
            this.gmaInfo = infoExtract;
        }
    }

    private boolean gmodContent(File file, String str, File file2, int i) throws Exception {
        String str2;
        String str3;
        if (i == 1145130311) {
            gma(file, file2);
            return true;
        }
        boolean z = i == 861097287;
        boolean z2 = i == 1144147016;
        if (!z && !z2 && i != 860902724) {
            return false;
        }
        if (z) {
            str2 = ".gms";
        } else {
            str2 = z2 ? ".dem" : ".dupe";
        }
        String strReplaceAll = new File(str).getName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
        if (!strReplaceAll.endsWith(str2)) {
            strReplaceAll = strReplaceAll.replaceAll("\\.[^.]*$", "") + str2;
        }
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            StringBuilder sb = new StringBuilder();
            if (z) {
                str3 = "saves/";
            } else {
                str3 = z2 ? "demos/" : "dupes/";
            }
            sb.append(str3);
            sb.append(strReplaceAll);
            write(file2, sb.toString(), fileInputStream, file.length(), null);
            fileInputStream.close();
            return true;
        } catch (Throwable th) {
            try {
                fileInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private void compressedGmodContent(File file, File file2, boolean z) throws Exception {
        File fileInside = SteamFiles.inside(file.getParentFile(), ".steam-gma-" + UUID.randomUUID());
        SteamFiles.mkdir(fileInside);
        try {
            File file3 = new File(fileInside, "content.bin");
            long jDecompress = GmaArchive.decompress(file, z, file3, this.progress, this.limit - this.expanded);
            if (!this.keepPacked) {
                this.expanded += jDecompress;
            }
            if (this.expanded > this.limit) {
                throw new IOException("Workshop archive is too large");
            }
            if (!gmodContent(file3, file.getName(), file2, magic(file3))) {
                throw new IOException("Workshop payload is not a GMA addon, save, dupe or demo");
            }
            SteamFiles.deleteTree(fileInside);
        } catch (Throwable th) {
            SteamFiles.deleteTree(fileInside);
            throw th;
        }
    }

    private void zip(File file, File file2) throws Exception {
        int i = this.archiveDepth + 1;
        this.archiveDepth = i;
        if (i > 3) {
            throw new IOException("Workshop archives are nested too deeply");
        }
        File file3 = new File(file.getParentFile(), ".steam-zip-" + UUID.randomUUID());
        SteamFiles.mkdir(file3);
        try {
            SteamWorkshop steamWorkshop = new SteamWorkshop(null, this.progress);
            ZipInputStream zipInputStream = new ZipInputStream(new BufferedInputStream(new FileInputStream(file)));
            while (true) {
                try {
                    ZipEntry nextEntry = zipInputStream.getNextEntry();
                    if (nextEntry == null) {
                        break;
                    }
                    String name = nextEntry.getName();
                    if (nextEntry.isDirectory()) {
                        SteamFiles.relative(name.replaceAll("/+$", ""));
                    } else {
                        steamWorkshop.write(file3, SteamFiles.relative(name), zipInputStream, nextEntry.getSize(), null);
                        zipInputStream.closeEntry();
                    }
                } catch (Throwable th) {
                    try {
                        zipInputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            }
            zipInputStream.close();
            long j = this.expanded + steamWorkshop.expanded;
            this.expanded = j;
            if (j > this.limit) {
                throw new IOException("Workshop archive is too large");
            }
            File[] fileArrListFiles = file3.listFiles();
            if (fileArrListFiles == null) {
                throw new IOException("Cannot read unpacked Workshop archive");
            }
            Arrays.sort(fileArrListFiles);
            for (File file4 : fileArrListFiles) {
                unpackEntry(file3, file4, file2);
            }
            this.archiveDepth--;
            SteamFiles.deleteTree(file3);
        } catch (Throwable th3) {
            this.archiveDepth--;
            SteamFiles.deleteTree(file3);
            throw th3;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drain(InputStream inputStream) throws Exception {
        byte[] bArr = new byte[Enums.EProtoAppType.k_EAppTypeBeta_VALUE];
        while (true) {
            int i = inputStream.read(bArr);
            if (i == -1) {
                return;
            } else {
                account(i);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void write(File file, String str, InputStream inputStream, long j, Long l) throws Exception {
        int i = this.entries + 1;
        this.entries = i;
        if (i > 200000 || !this.written.add(str.toLowerCase(Locale.ROOT))) {
            throw new IOException("Workshop archive has too many or conflicting files");
        }
        File fileInside = SteamFiles.inside(file, str);
        SteamFiles.mkdir(fileInside.getParentFile());
        if (j > this.limit - this.expanded) {
            throw new IOException("Workshop archive is too large");
        }
        if (j > 0 && fileInside.getParentFile().getUsableSpace() < j + RESERVE) {
            throw new IOException("Not enough free space to unpack the Workshop item");
        }
        CRC32 crc32 = new CRC32();
        FileOutputStream fileOutputStream = new FileOutputStream(fileInside);
        try {
            byte[] bArr = new byte[Enums.EProtoAppType.k_EAppTypeBeta_VALUE];
            long j2 = 0;
            while (true) {
                int i2 = inputStream.read(bArr);
                if (i2 != -1) {
                    account(i2);
                    j2 += (long) i2;
                    if (j >= 0 && j2 > j) {
                        throw new IOException("Workshop archive size mismatch");
                    }
                    if (fileInside.getParentFile().getUsableSpace() < RESERVE) {
                        throw new IOException("Not enough space for Workshop content");
                    }
                    fileOutputStream.write(bArr, 0, i2);
                    crc32.update(bArr, 0, i2);
                } else {
                    fileOutputStream.getFD().sync();
                    fileOutputStream.close();
                    if ((j >= 0 && j2 != j) || (l != null && crc32.getValue() != l.longValue())) {
                        throw new IOException("Workshop archive integrity check failed");
                    }
                    if (this.profile == GameContentProfile.GARRYSMOD) {
                        this.checksums.add(new WorkshopIntegrity.Entry(str, j2, crc32.getValue()));
                        return;
                    }
                    return;
                }
            }
        } catch (Throwable th) {
            try {
                fileOutputStream.close();
                throw th;
            } catch (Throwable th2) {
                th.addSuppressed(th2);
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void account(int i) throws Exception {
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException();
        }
        long j = i;
        long j2 = this.expanded + j;
        this.expanded = j2;
        if (j2 > this.limit) {
            throw new IOException("Workshop archive is too large");
        }
        LongConsumer longConsumer = this.progress;
        if (longConsumer != null) {
            longConsumer.accept(j);
        }
    }

    public static int magic(File file) throws IOException {
        RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r");
        try {
            int iReverseBytes = file.length() < 4 ? 0 : Integer.reverseBytes(randomAccessFile.readInt());
            randomAccessFile.close();
            return iReverseBytes;
        } catch (Throwable th) {
            try {
                randomAccessFile.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private void vpk(File file, File file2) throws Exception {
        String str;
        File fileInside;
        String str2 = " ";
        RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r");
        try {
            try {
                if (u32(randomAccessFile) != 1437209140) {
                    throw new IOException("Invalid VPK");
                }
                long jU32 = u32(randomAccessFile);
                long jU33 = u32(randomAccessFile);
                if (jU32 == 1 || jU32 == 2) {
                    if (jU33 <= 67108864) {
                        long j = jU32 == 1 ? 12L : 28L;
                        long j2 = jU33 + j;
                        if (j2 > randomAccessFile.length()) {
                            throw new IOException("Truncated VPK directory");
                        }
                        randomAccessFile.seek(j);
                        while (true) {
                            String strString = string(randomAccessFile, j2);
                            if (strString.isEmpty()) {
                                if (randomAccessFile.getFilePointer() != j2) {
                                    throw new IOException("Invalid VPK tree boundary");
                                }
                                randomAccessFile.close();
                                return;
                            }
                            while (true) {
                                String strString2 = string(randomAccessFile, j2);
                                if (!strString2.isEmpty()) {
                                    while (true) {
                                        String strString3 = string(randomAccessFile, j2);
                                        if (!strString3.isEmpty()) {
                                            long jU34 = u32(randomAccessFile);
                                            int iU16 = u16(randomAccessFile);
                                            int iU17 = u16(randomAccessFile);
                                            long jU35 = u32(randomAccessFile);
                                            long jU36 = u32(randomAccessFile);
                                            if (u16(randomAccessFile) == 65535) {
                                                long j3 = iU16;
                                                if (randomAccessFile.getFilePointer() + j3 <= j2) {
                                                    byte[] bArr = new byte[iU16];
                                                    randomAccessFile.readFully(bArr);
                                                    StringBuilder sb = new StringBuilder();
                                                    String str3 = "";
                                                    if (strString2.equals(str2)) {
                                                        str = "";
                                                    } else {
                                                        str = strString2 + "/";
                                                    }
                                                    sb.append(str);
                                                    sb.append(strString3);
                                                    if (!strString.equals(str2)) {
                                                        str3 = "." + strString;
                                                    }
                                                    sb.append(str3);
                                                    String strContentPath = contentPath(sb.toString(), this.profile);
                                                    if (strContentPath != null) {
                                                        long j4 = j2 + jU35;
                                                        if (iU17 != 32767) {
                                                            String name = file.getName();
                                                            if (!name.endsWith("_dir.vpk")) {
                                                                throw new IOException("Split VPK is missing its directory filename");
                                                            }
                                                            fileInside = SteamFiles.inside(file.getParentFile(), name.substring(0, name.length() - 8) + String.format(Locale.ROOT, "_%03d.vpk", Integer.valueOf(iU17)));
                                                        } else {
                                                            fileInside = file;
                                                            jU35 = j4;
                                                        }
                                                        RandomAccessFile randomAccessFile2 = new RandomAccessFile(fileInside, "r");
                                                        try {
                                                            if (jU35 > randomAccessFile2.length() || jU36 > randomAccessFile2.length() - jU35) {
                                                                throw new IOException("VPK data is truncated");
                                                            }
                                                            randomAccessFile2.seek(jU35);
                                                            write(file2, strContentPath, new SequenceInputStream(new ByteArrayInputStream(bArr), slice(randomAccessFile2, jU36)), j3 + jU36, Long.valueOf(jU34));
                                                            randomAccessFile2.close();
                                                            str2 = str2;
                                                            strString = strString;
                                                        } catch (Throwable th) {
                                                            try {
                                                                randomAccessFile2.close();
                                                                throw th;
                                                            } catch (Throwable th2) {
                                                                th.addSuppressed(th2);
                                                                throw th;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            throw new IOException("Invalid VPK entry");
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                throw new IOException("Unsupported VPK header");
            } catch (Throwable th3) {
                th = th3;
                Throwable th4 = th;
                try {
                    randomAccessFile.close();
                    throw th4;
                } catch (Throwable th5) {
                    th4.addSuppressed(th5);
                    throw th4;
                }
            }
        } catch (Throwable th6) {
            th = th6;
        }
    }

    private static long u32(RandomAccessFile randomAccessFile) throws IOException {
        return Integer.toUnsignedLong(Integer.reverseBytes(randomAccessFile.readInt()));
    }

    private static int u16(RandomAccessFile randomAccessFile) throws IOException {
        return Short.toUnsignedInt(Short.reverseBytes(randomAccessFile.readShort()));
    }

    private static String string(RandomAccessFile randomAccessFile, long j) throws IOException {
        return string(randomAccessFile, j, 4096);
    }

    private static String string(RandomAccessFile randomAccessFile, long j, int i) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        while (randomAccessFile.getFilePointer() < j && byteArrayOutputStream.size() < i) {
            int unsignedByte = randomAccessFile.readUnsignedByte();
            if (unsignedByte == 0) {
                return byteArrayOutputStream.toString(StandardCharsets.UTF_8.name());
            }
            byteArrayOutputStream.write(unsignedByte);
        }
        throw new IOException("Invalid Workshop archive string");
    }

    private static InputStream slice(RandomAccessFile randomAccessFile, long j) {
        return new InputStream(j, randomAccessFile) { // from class: com.gmodvr.flat.SteamWorkshop.3
            long remaining;
            final /* synthetic */ RandomAccessFile val$data;
            final /* synthetic */ long val$length;

            {
                this.val$length = j;
                this.val$data = randomAccessFile;
                this.remaining = j;
            }

            @Override // java.io.InputStream
            public int read() throws IOException {
                if (this.remaining == 0) {
                    return -1;
                }
                int i = this.val$data.read();
                if (i < 0) {
                    throw new EOFException();
                }
                this.remaining--;
                return i;
            }

            @Override // java.io.InputStream
            public int read(byte[] bArr, int i, int i2) throws IOException {
                if (i2 == 0) {
                    return 0;
                }
                long j2 = this.remaining;
                if (j2 == 0) {
                    return -1;
                }
                int i3 = this.val$data.read(bArr, i, (int) Math.min(i2, j2));
                if (i3 < 0) {
                    throw new EOFException();
                }
                this.remaining -= (long) i3;
                return i3;
            }
        };
    }
}
