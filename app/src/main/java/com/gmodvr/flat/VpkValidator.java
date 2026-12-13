package com.gmodvr.flat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;

/* JADX INFO: loaded from: classes.dex */
final class VpkValidator {
    private static final Map<String, Extents> CACHE = new HashMap();

    public static final class Extents {
        final long length;
        final long modified;
        final Map<Integer, Long> required;

        public Extents(long j, long j2, Map<Integer, Long> map) {
            this.length = j;
            this.modified = j2;
            this.required = map;
        }
    }

    public static void validate(File file) throws IOException {
        File fileMissingArchive = missingArchive(file, extents(file));
        if (fileMissingArchive == null) {
            return;
        }
        throw new IOException("Missing or incomplete archive: " + fileMissingArchive.getName());
    }

    public static File damaged(File file) {
        try {
            return missingArchive(file, extents(file));
        } catch (IOException unused) {
            return file;
        }
    }

    private static File missingArchive(File file, Extents extents) {
        String name = file.getName();
        String strSubstring = name.substring(0, name.length() - 8);
        for (Map.Entry<Integer, Long> entry : extents.required.entrySet()) {
            File file2 = entry.getKey().intValue() == 32767 ? file : new File(file.getParentFile(), String.format(Locale.ROOT, "%s_%03d.vpk", strSubstring, entry.getKey()));
            if (!file2.isFile() || file2.length() < entry.getValue().longValue()) {
                return file2;
            }
        }
        return null;
    }

    private static Extents extents(File file) throws Throwable {
        RandomAccessFile randomAccessFile;
        if (!file.getName().endsWith("_dir.vpk")) {
            throw new IOException("Expected a VPK directory file");
        }
        String absolutePath = file.getAbsolutePath();
        long length = file.length();
        long jLastModified = file.lastModified();
        Map<String, Extents> map = CACHE;
        synchronized (map) {
            try {
                Extents extents = map.get(absolutePath);
                if (extents != null && extents.length == length && extents.modified == jLastModified) {
                    return extents;
                }
                RandomAccessFile randomAccessFile2 = new RandomAccessFile(file, "r");
                try {
                    try {
                        if (randomAccessFile2.length() < 12) {
                            throw new IOException("Truncated VPK: " + file.getName());
                        }
                        int iReverseBytes = Integer.reverseBytes(randomAccessFile2.readInt());
                        int iReverseBytes2 = Integer.reverseBytes(randomAccessFile2.readInt());
                        long unsignedLong = Integer.toUnsignedLong(Integer.reverseBytes(randomAccessFile2.readInt()));
                        int i = iReverseBytes2 == 1 ? 12 : 28;
                        if (iReverseBytes == 1437209140 && (iReverseBytes2 == 1 || iReverseBytes2 == 2)) {
                            if (unsignedLong <= 67108864) {
                                long j = i;
                                if (unsignedLong + j <= randomAccessFile2.length()) {
                                    byte[] bArr = new byte[(int) unsignedLong];
                                    randomAccessFile2.seek(j);
                                    randomAccessFile2.readFully(bArr);
                                    ByteBuffer byteBufferOrder = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
                                    HashMap map2 = new HashMap();
                                    while (!string(byteBufferOrder).isEmpty()) {
                                        try {
                                            while (!string(byteBufferOrder).isEmpty()) {
                                                while (!string(byteBufferOrder).isEmpty()) {
                                                    byteBufferOrder.getInt();
                                                    int unsignedInt = Short.toUnsignedInt(byteBufferOrder.getShort());
                                                    int unsignedInt2 = Short.toUnsignedInt(byteBufferOrder.getShort());
                                                    long unsignedLong2 = Integer.toUnsignedLong(byteBufferOrder.getInt());
                                                    long unsignedLong3 = Integer.toUnsignedLong(byteBufferOrder.getInt());
                                                    RandomAccessFile randomAccessFile3 = randomAccessFile2;
                                                    if (Short.toUnsignedInt(byteBufferOrder.getShort()) != 65535) {
                                                        throw new IOException("Invalid VPK record");
                                                    }
                                                    try {
                                                        byteBufferOrder.position(Math.addExact(byteBufferOrder.position(), unsignedInt));
                                                        if (unsignedLong3 > 0) {
                                                            map2.merge(Integer.valueOf(unsignedInt2), Long.valueOf(unsignedLong2 + unsignedLong3), new BiFunction() { // from class: com.gmodvr.flat.VpkValidator$$ExternalSyntheticLambda0
                                                                @Override // java.util.function.BiFunction
                                                                public final Object apply(Object obj, Object obj2) {
                                                                    return Long.valueOf(Math.max(((Long) obj).longValue(), ((Long) obj2).longValue()));
                                                                }
                                                            });
                                                        }
                                                        randomAccessFile2 = randomAccessFile3;
                                                    } catch (ArithmeticException e) {
                                                        e = e;
                                                        throw new IOException("Corrupt VPK tree: " + file.getName(), e);
                                                    } catch (IllegalArgumentException e2) {
                                                        e = e2;
                                                        throw new IOException("Corrupt VPK tree: " + file.getName(), e);
                                                    } catch (BufferUnderflowException e3) {
                                                        e = e3;
                                                        throw new IOException("Corrupt VPK tree: " + file.getName(), e);
                                                    }
                                                }
                                            }
                                        } catch (ArithmeticException e4) {
                                            e = e4;
                                            throw new IOException("Corrupt VPK tree: " + file.getName(), e);
                                        } catch (IllegalArgumentException e5) {
                                            e = e5;
                                            throw new IOException("Corrupt VPK tree: " + file.getName(), e);
                                        } catch (BufferUnderflowException e6) {
                                            e = e6;
                                            throw new IOException("Corrupt VPK tree: " + file.getName(), e);
                                        }
                                    }
                                    randomAccessFile = randomAccessFile2;
                                    if (byteBufferOrder.hasRemaining()) {
                                        throw new IOException("Unexpected VPK directory data");
                                    }
                                    Long l = (Long) map2.get(32767);
                                    if (l != null) {
                                        map2.put(32767, Long.valueOf(l.longValue() + j + unsignedLong));
                                    }
                                    Extents extents2 = new Extents(length, jLastModified, map2);
                                    Map<String, Extents> map3 = CACHE;
                                    synchronized (map3) {
                                        map3.put(absolutePath, extents2);
                                    }
                                    randomAccessFile.close();
                                    return extents2;
                                }
                            }
                        }
                        throw new IOException("Invalid VPK directory: " + file.getName());
                    } catch (Throwable th) {
                        th = th;
                        Throwable th2 = th;
                        try {
                            randomAccessFile.close();
                            throw th2;
                        } catch (Throwable th3) {
                            th2.addSuppressed(th3);
                            throw th2;
                        }
                    }
                } catch (Throwable th4) {
                    th = th4;
                    randomAccessFile = randomAccessFile2;
                }
            } catch (Throwable th5) {
                throw th5;
            }
        }
    }

    private static String string(ByteBuffer byteBuffer) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        while (true) {
            byte b = byteBuffer.get();
            if (b != 0) {
                if (byteArrayOutputStream.size() >= 4096) {
                    throw new IOException("VPK path is too long");
                }
                byteArrayOutputStream.write(b);
            } else {
                return byteArrayOutputStream.toString(StandardCharsets.ISO_8859_1.name());
            }
        }
    }

    public static void validateContent(File file, GameContentProfile gameContentProfile) throws IOException {
        if (gameContentProfile == null || "portal2".equals(gameContentProfile.id)) {
            String[] strArr = {"portal2", ContentComponent.PORTAL2_DLC1_DIR, ContentComponent.PORTAL2_DLC2_DIR, ContentComponent.PORTAL2_UPDATE_DIR, ContentComponent.PORTAL2_PLATFORM_DIR};
            for (int i = 0; i < 5; i++) {
                String str = strArr[i];
                File file2 = new File(file, str);
                if (str.equals(ContentComponent.PORTAL2_PLATFORM_DIR) && !file2.exists()) {
                    file2 = new File(file, ContentComponent.PLATFORM_DIR);
                }
                if (!file2.isDirectory()) {
                    throw new IOException("Missing folder: " + str.replace(ContentComponent.PORTAL2_PLATFORM_DIR, ContentComponent.PLATFORM_DIR));
                }
            }
            String[] strArr2 = {"portal2", ContentComponent.PORTAL2_DLC1_DIR, ContentComponent.PORTAL2_DLC2_DIR};
            for (int i2 = 0; i2 < 3; i2++) {
                File file3 = new File(file, strArr2[i2] + "/pak01_dir.vpk");
                if (file3.isFile()) {
                    validate(file3);
                }
            }
        } else {
            for (ContentComponent contentComponent : gameContentProfile.depots) {
                if (!new File(file, contentComponent.dirName).isDirectory()) {
                    throw new IOException("Missing folder: " + contentComponent.dirName);
                }
                if (contentComponent.coreVpkRelPath != null) {
                    File file4 = new File(file, contentComponent.coreVpkRelPath);
                    if (file4.isFile()) {
                        validate(file4);
                    }
                }
            }
        }
        validateTree(file);
    }

    public static void validateContent(File file) throws IOException {
        validateContent(file, GameContentProfile.DEFAULT);
    }

    public static void validateTree(File file) throws IOException {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return;
        }
        for (File file2 : fileArrListFiles) {
            if (file2.isDirectory()) {
                validateTree(file2);
            } else if (file2.getName().endsWith("_dir.vpk")) {
                try {
                    validate(file2);
                } catch (IOException unused) {
                }
            }
        }
    }
}
