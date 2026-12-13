package com.gmodvr.flat;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bouncycastle.pqc.jcajce.spec.McElieceCCA2KeyGenParameterSpec;

/* JADX INFO: loaded from: classes.dex */
final class AddonPreviewStore {
    static final long MAX_BYTES = 41943040;
    static final int MAX_FILES = 5000;
    static final String PREVIEWS = "previews.json";
    private static final long TOUCH_MILLIS = 86400000;
    private Map<String, List<File>> byId;
    private long bytes;
    final File dir;
    private int files;
    private final long maxBytes;
    private final int maxFiles;
    private static final Pattern NAME = Pattern.compile("ws-([0-9]{6,20})-[0-9a-f]{16}\\.jpg");
    private static final Pattern UGC = Pattern.compile("/ugc/([0-9]{6,20})/");

    public AddonPreviewStore(File file) {
        this(file, MAX_BYTES, MAX_FILES);
    }

    public AddonPreviewStore(File file, long j, int i) {
        this.dir = file;
        this.maxBytes = j;
        this.maxFiles = i;
    }

    public static String hash(String str) {
        try {
            byte[] bArrDigest = MessageDigest.getInstance(McElieceCCA2KeyGenParameterSpec.SHA1).digest(str.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(String.format(Locale.ROOT, "%02x", Byte.valueOf(bArrDigest[i])));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public File file(String str, String str2) {
        return new File(this.dir, "ws-" + str + "-" + hash(str2) + ".jpg");
    }

    public synchronized File exact(String str, String str2) {
        File file = file(str, str2);
        if (!file.isFile()) {
            return null;
        }
        touch(file);
        return file;
    }

    public synchronized File any(String str) {
        try {
            List<File> list = index().get(str);
            File file = null;
            if (list == null) {
                return null;
            }
            for (File file2 : list) {
                if (file2.isFile() && (file == null || file2.lastModified() > file.lastModified())) {
                    file = file2;
                }
            }
            if (file != null) {
                touch(file);
            }
            return file;
        } catch (Throwable th) {
            throw th;
        }
    }

    public synchronized void stored(String str, File file) {
        try {
            Map<String, List<File>> mapIndex = index();
            List<File> arrayList = mapIndex.get(str);
            if (arrayList == null) {
                arrayList = new ArrayList<>();
                mapIndex.put(str, arrayList);
            }
            for (File file2 : new ArrayList(arrayList)) {
                if (!file2.equals(file)) {
                    long length = file2.length();
                    if (file2.delete() || !file2.exists()) {
                        arrayList.remove(file2);
                        this.bytes -= length;
                        this.files--;
                    }
                }
            }
            if (!arrayList.contains(file)) {
                arrayList.add(file);
                this.files++;
                this.bytes += file.length();
            }
            if (this.files > this.maxFiles || this.bytes > this.maxBytes) {
                trim();
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$trim$0(File file, String str) {
        return NAME.matcher(str).matches();
    }

    public synchronized int trim() {
        try {
            final File[] fileArrListFiles = this.dir.listFiles(new FilenameFilter() { // from class: com.gmodvr.flat.AddonPreviewStore$$ExternalSyntheticLambda0
                @Override // java.io.FilenameFilter
                public final boolean accept(File file, String str) {
                    return AddonPreviewStore.lambda$trim$0(file, str);
                }
            });
            if (fileArrListFiles == null) {
                return 0;
            }
            final long[] jArr = new long[fileArrListFiles.length];
            long[] jArr2 = new long[fileArrListFiles.length];
            long j = 0;
            for (int i = 0; i < fileArrListFiles.length; i++) {
                jArr[i] = fileArrListFiles[i].lastModified();
                long length = fileArrListFiles[i].length();
                jArr2[i] = length;
                j += length;
            }
            int length2 = fileArrListFiles.length;
            Integer[] numArr = new Integer[length2];
            for (int i2 = 0; i2 < length2; i2++) {
                numArr[i2] = Integer.valueOf(i2);
            }
            Arrays.sort(numArr, new Comparator() { // from class: com.gmodvr.flat.AddonPreviewStore$$ExternalSyntheticLambda1
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return AddonPreviewStore.lambda$trim$1(jArr, fileArrListFiles, (Integer) obj, (Integer) obj2);
                }
            });
            long j2 = this.maxBytes;
            long j3 = j2 - (j2 / 10);
            int i3 = this.maxFiles;
            int i4 = i3 - (i3 / 10);
            long j4 = j;
            int i5 = 0;
            int length3 = fileArrListFiles.length;
            long j5 = j4;
            for (int i6 = 0; i6 < length2; i6++) {
                Integer num = numArr[i6];
                if (length3 <= i4 && j5 <= j3) {
                    break;
                }
                if (fileArrListFiles[num.intValue()].delete()) {
                    length3--;
                    j5 -= jArr2[num.intValue()];
                    i5++;
                }
            }
            this.byId = null;
            return i5;
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$trim$1(long[] jArr, File[] fileArr, Integer num, Integer num2) {
        return jArr[num.intValue()] != jArr[num2.intValue()] ? Long.compare(jArr[num.intValue()], jArr[num2.intValue()]) : fileArr[num.intValue()].getName().compareTo(fileArr[num2.intValue()].getName());
    }

    private void touch(File file) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - file.lastModified() > TOUCH_MILLIS) {
            file.setLastModified(jCurrentTimeMillis);
        }
    }

    private Map<String, List<File>> index() {
        Map<String, List<File>> map = this.byId;
        if (map != null) {
            return map;
        }
        this.byId = new HashMap();
        this.bytes = 0L;
        this.files = 0;
        File[] fileArrListFiles = this.dir.listFiles();
        if (fileArrListFiles != null) {
            for (File file : fileArrListFiles) {
                Matcher matcher = NAME.matcher(file.getName());
                if (matcher.matches() && file.isFile()) {
                    this.byId.computeIfAbsent(matcher.group(1), new Function() { // from class: com.gmodvr.flat.AddonPreviewStore$$ExternalSyntheticLambda3
                        @Override // java.util.function.Function
                        public final Object apply(Object obj) {
                            return AddonPreviewStore.lambda$index$2((String) obj);
                        }
                    }).add(file);
                    this.bytes += file.length();
                    this.files++;
                }
            }
        }
        return this.byId;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ List lambda$index$2(String str) {
        return new ArrayList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$adopt$3(File file, String str) {
        return NAME.matcher(str).matches() || str.equals(PREVIEWS);
    }

    public synchronized int adopt(File file) {
        File[] fileArrListFiles = file == null ? null : file.listFiles(new FilenameFilter() { // from class: com.gmodvr.flat.AddonPreviewStore$$ExternalSyntheticLambda2
            @Override // java.io.FilenameFilter
            public final boolean accept(File file2, String str) {
                return AddonPreviewStore.lambda$adopt$3(file2, str);
            }
        });
        if (fileArrListFiles != null && fileArrListFiles.length != 0) {
            if (!this.dir.isDirectory() && !this.dir.mkdirs()) {
                return 0;
            }
            int i = 0;
            for (File file2 : fileArrListFiles) {
                File file3 = new File(this.dir, file2.getName());
                try {
                    if (file3.exists()) {
                        Files.delete(file2.toPath());
                    } else {
                        Files.move(file2.toPath(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        i++;
                    }
                } catch (IOException | RuntimeException unused) {
                }
            }
            this.byId = null;
            return i;
        }
        return 0;
    }

    public static String ugcHandle(String str) {
        if (str == null) {
            return "";
        }
        Matcher matcher = UGC.matcher(str);
        return matcher.find() ? matcher.group(1) : "";
    }

    public static File engineCopy(File file, String str) {
        String strUgcHandle = ugcHandle(str);
        if (file != null && !strUgcHandle.isEmpty()) {
            File file2 = new File(file, "cache/workshop/" + strUgcHandle + ".cache");
            if (file2.isFile() && !Files.isSymbolicLink(file2.toPath()) && file2.length() > 0 && file2.length() <= 4194304) {
                return file2;
            }
        }
        return null;
    }
}
