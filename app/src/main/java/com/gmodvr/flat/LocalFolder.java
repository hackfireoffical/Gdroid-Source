package com.gmodvr.flat;

import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.DocumentsContract;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class LocalFolder {
    public static boolean hasAccess(Context context) {
        if (Build.VERSION.SDK_INT >= 30) {
            return Environment.isExternalStorageManager();
        }
        return context.checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    public static File destination(GameContentProfile gameContentProfile) throws IOException {
        File file = new File(Environment.getExternalStorageDirectory(), "srceng");
        String strInstallFolder = GameFolder.installFolder(gameContentProfile);
        if (strInstallFolder != null) {
            file = new File(file, strInstallFolder);
        }
        return file.getCanonicalFile();
    }

    public static File destination(Context context) throws IOException {
        File canonicalFile = new File(Environment.getExternalStorageDirectory(), "srceng").getCanonicalFile();
        Storage.mkdir(canonicalFile);
        if (canonicalFile.getName().equals("srceng")) {
            GameMedia.hide(canonicalFile);
        }
        return canonicalFile;
    }

    public static File resolve(Context context, Uri uri) throws IOException {
        if (!"content".equals(uri.getScheme()) || !"com.android.externalstorage.documents".equals(uri.getAuthority()) || !DocumentsContract.isTreeUri(uri)) {
            throw new IOException("Choose the folder under Internal storage. Cloud and other file providers cannot do a direct move.");
        }
        String treeDocumentId = DocumentsContract.getTreeDocumentId(uri);
        if (!treeDocumentId.startsWith("primary:")) {
            throw new IOException("Fast move requires internal shared storage. USB and SD-card transfers require copying first.");
        }
        File canonicalFile = Environment.getExternalStorageDirectory().getCanonicalFile();
        File fileChild = Storage.child(canonicalFile, treeDocumentId.substring(8));
        File canonicalFile2 = new File(canonicalFile, "Android").getCanonicalFile();
        if (fileChild.equals(canonicalFile2) || fileChild.toPath().startsWith(canonicalFile2.toPath())) {
            throw new IOException("Select your game folder outside Android/data.");
        }
        return fileChild;
    }

    public static File path(Context context, Uri uri) throws IOException {
        String lastPathSegment;
        String strSubstring;
        if (uri == null) {
            throw new IOException("No folder was selected.");
        }
        if ("file".equals(uri.getScheme())) {
            File file = new File(uri.getPath());
            if (file.isDirectory()) {
                return file.getCanonicalFile();
            }
            throw new IOException("Folder does not exist: " + uri.getPath());
        }
        if (!"content".equals(uri.getScheme())) {
            throw new IOException("Unsupported URI scheme: " + uri.getScheme());
        }
        try {
            if (DocumentsContract.isTreeUri(uri)) {
                lastPathSegment = DocumentsContract.getTreeDocumentId(uri);
            } else if (DocumentsContract.isDocumentUri(context, uri)) {
                lastPathSegment = DocumentsContract.getDocumentId(uri);
            } else {
                lastPathSegment = uri.getLastPathSegment();
            }
        } catch (Throwable unused) {
            lastPathSegment = uri.getLastPathSegment();
        }
        if (lastPathSegment == null || lastPathSegment.isEmpty()) {
            throw new IOException("Cannot determine selected folder from " + uri);
        }
        String strDecode = Uri.decode(lastPathSegment);
        if (strDecode.startsWith("raw:")) {
            strDecode = strDecode.substring(4);
        }
        File file2 = new File(strDecode);
        if (file2.isDirectory()) {
            return file2.getCanonicalFile();
        }
        int iIndexOf = strDecode.indexOf(58);
        if (iIndexOf >= 0) {
            String strSubstring2 = strDecode.substring(0, iIndexOf);
            strSubstring = strDecode.substring(iIndexOf + 1);
            strDecode = strSubstring2;
        } else {
            strSubstring = "";
        }
        if (strDecode.isEmpty() && !strSubstring.isEmpty()) {
            strDecode = "primary";
        }
        File fileVolume = volume(context, strDecode, strSubstring);
        if (strSubstring == null || strSubstring.isEmpty()) {
            return fileVolume;
        }
        File file3 = new File(fileVolume, strSubstring);
        if (file3.exists()) {
            return file3.getCanonicalFile();
        }
        try {
            return Storage.child(fileVolume, strSubstring);
        } catch (IOException unused2) {
            return fileVolume;
        }
    }

    private static File volume(Context context, String str) throws IOException {
        return volume(context, str, "");
    }

    private static File getVolumeDirectory(StorageVolume storageVolume) {
        if (storageVolume == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                File directory = storageVolume.getDirectory();
                if (directory != null && directory.isDirectory()) {
                    return directory;
                }
            } catch (Throwable unused) {
            }
        }
        try {
            File file = (File) storageVolume.getClass().getMethod("getPathFile", new Class[0]).invoke(storageVolume, new Object[0]);
            if (file != null && file.isDirectory()) {
                return file;
            }
        } catch (Throwable unused2) {
        }
        try {
            String str = (String) storageVolume.getClass().getMethod("getPath", new Class[0]).invoke(storageVolume, new Object[0]);
            if (str != null) {
                File file2 = new File(str);
                if (file2.isDirectory()) {
                    return file2;
                }
            }
        } catch (Throwable unused3) {
        }
        try {
            Field declaredField = StorageVolume.class.getDeclaredField("mPath");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(storageVolume);
            if ((obj instanceof File) && ((File) obj).isDirectory()) {
                return (File) obj;
            }
            if ((obj instanceof String) && new File((String) obj).isDirectory()) {
                return new File((String) obj);
            }
            try {
                Field declaredField2 = StorageVolume.class.getDeclaredField("mInternalPath");
                declaredField2.setAccessible(true);
                Object obj2 = declaredField2.get(storageVolume);
                if ((obj2 instanceof File) && ((File) obj2).isDirectory()) {
                    return (File) obj2;
                }
                if ((obj2 instanceof String) && new File((String) obj2).isDirectory()) {
                    return new File((String) obj2);
                }
                if (storageVolume.isPrimary()) {
                    return Environment.getExternalStorageDirectory();
                }
                if (storageVolume.getUuid() != null) {
                    File file3 = new File("/storage", storageVolume.getUuid());
                    if (file3.isDirectory()) {
                        return file3;
                    }
                }
                return null;
            } catch (Throwable unused4) {
            }
        } catch (Throwable unused5) {
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:30:0x007d, code lost:
    
        if (r5.toLowerCase(r3).contains("mumu") != false) goto L31;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x00b1, code lost:
    
        if (r10.toLowerCase(r0).contains(r5.toLowerCase(r0)) != false) goto L41;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private static boolean matchesVolume(StorageVolume storageVolume, String str, Context context) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        String strTrim = str.replace("$", "").trim();
        if (str.equalsIgnoreCase(storageVolume.getUuid()) || strTrim.equalsIgnoreCase(storageVolume.getUuid())) {
            return true;
        }
        try {
            String description = storageVolume.getDescription(context);
            if (description != null) {
                if (!str.equalsIgnoreCase(description) && !strTrim.equalsIgnoreCase(description)) {
                    String strTrim2 = description.replace("$", "").trim();
                    if (strTrim.equalsIgnoreCase(strTrim2)) {
                        return true;
                    }
                    Locale locale = Locale.ROOT;
                    if (strTrim2.toLowerCase(locale).contains("shared") && strTrim.toLowerCase(locale).contains("shared")) {
                        return true;
                    }
                    if (strTrim2.toLowerCase(locale).contains("mumu")) {
                    }
                }
                return true;
            }
        } catch (Throwable unused) {
        }
        try {
            String str2 = (String) storageVolume.getClass().getMethod("getId", new Class[0]).invoke(storageVolume, new Object[0]);
            if (str2 != null) {
                if (!str.equalsIgnoreCase(str2) && !strTrim.equalsIgnoreCase(str2)) {
                    Locale locale2 = Locale.ROOT;
                }
                return true;
            }
        } catch (Throwable unused2) {
        }
        File volumeDirectory = getVolumeDirectory(storageVolume);
        return volumeDirectory != null && (str.equalsIgnoreCase(volumeDirectory.getName()) || strTrim.equalsIgnoreCase(volumeDirectory.getName()) || str.equalsIgnoreCase(volumeDirectory.getPath()));
    }

    /* JADX WARN: Code duplicated, block: B:163:0x01fa A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:73:0x01ef A[Catch: all -> 0x01eb, TryCatch #2 {all -> 0x01eb, blocks: (B:60:0x01a1, B:62:0x01a7, B:64:0x01b1, B:66:0x01cf, B:68:0x01e4, B:78:0x0202, B:80:0x020a, B:82:0x0212, B:84:0x021a, B:86:0x0226, B:88:0x0230, B:90:0x023a, B:92:0x0244, B:95:0x0251, B:97:0x0257, B:99:0x0262, B:73:0x01ef, B:75:0x01fa, B:106:0x0276), top: B:146:0x01a1, outer: #3 }] */
    private static File volume(Context context, String str, String str2) throws IOException {
        List<StorageVolume> storageVolumes;
        File file;
        File[] fileArrListFiles;
        File volumeDirectory;
        File volumeDirectory2;
        if (str == null || str.isEmpty() || "primary".equalsIgnoreCase(str)) {
            return Environment.getExternalStorageDirectory().getCanonicalFile();
        }
        if ("home".equalsIgnoreCase(str)) {
            return new File(Environment.getExternalStorageDirectory(), Environment.DIRECTORY_DOCUMENTS).getCanonicalFile();
        }
        String strTrim = str.replace("$", "").trim();
        try {
            StorageManager storageManager = (StorageManager) context.getSystemService(StorageManager.class);
            storageVolumes = storageManager != null ? storageManager.getStorageVolumes() : null;
        } catch (Throwable unused) {
        }
        if (storageVolumes != null) {
            for (StorageVolume storageVolume : storageVolumes) {
                if (matchesVolume(storageVolume, str, context) && (volumeDirectory2 = getVolumeDirectory(storageVolume)) != null && volumeDirectory2.isDirectory()) {
                    return volumeDirectory2.getCanonicalFile();
                }
            }
            ArrayList arrayList = new ArrayList();
            for (StorageVolume storageVolume2 : storageVolumes) {
                if (!storageVolume2.isPrimary()) {
                    arrayList.add(storageVolume2);
                }
            }
            if (arrayList.size() == 1 && (volumeDirectory = getVolumeDirectory((StorageVolume) arrayList.get(0))) != null && volumeDirectory.isDirectory()) {
                return volumeDirectory.getCanonicalFile();
            }
        }
        ArrayList<File> arrayList2 = new ArrayList(Arrays.asList(new File(str), new File("/storage", str), new File("/storage", strTrim), new File("/mnt/shared", str), new File("/mnt/shared", strTrim), new File("/mnt/shared"), new File("/mnt/shared/MuMuShared"), new File("/mnt/shared_folder"), new File("/mnt/windows"), new File("/mnt/media_rw", str), new File("/mnt/media_rw", strTrim), new File("/mnt", str), new File("/mnt", strTrim), new File(Environment.getExternalStorageDirectory(), str), new File(Environment.getExternalStorageDirectory(), strTrim), new File("/sdcard", str), new File("/sdcard", strTrim), new File("/storage/emulated/0", str), new File("/storage/emulated/0", strTrim)));
        File file2 = new File("/mnt/media_rw");
        if (file2.isDirectory() && (fileArrListFiles = file2.listFiles()) != null) {
            Collections.addAll(arrayList2, fileArrListFiles);
        }
        for (File file3 : arrayList2) {
            if (file3.isDirectory()) {
                return file3.getCanonicalFile();
            }
        }
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader("/proc/mounts"));
            File file4 = null;
            while (true) {
                try {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        if (file4 == null) {
                            bufferedReader.close();
                            break;
                        }
                        File canonicalFile = file4.getCanonicalFile();
                        bufferedReader.close();
                        return canonicalFile;
                    }
                    String[] strArrSplit = line.split("\\s+");
                    if (strArrSplit.length >= 3) {
                        String str3 = strArrSplit[0];
                        String str4 = strArrSplit[1];
                        String str5 = strArrSplit[2];
                        if (str4.endsWith("/" + str)) {
                            file = new File(str4);
                            if (file.isDirectory()) {
                                File canonicalFile2 = file.getCanonicalFile();
                                bufferedReader.close();
                                return canonicalFile2;
                            }
                        } else {
                            if (str4.endsWith("/" + strTrim) || str4.equalsIgnoreCase(str)) {
                                file = new File(str4);
                                if (file.isDirectory()) {
                                    File canonicalFile3 = file.getCanonicalFile();
                                    bufferedReader.close();
                                    return canonicalFile3;
                                }
                            }
                        }
                        if (!str5.equals("9p") && !str5.equals("vboxsf") && !str5.equals("virtiofs")) {
                            Locale locale = Locale.ROOT;
                            if (str3.toLowerCase(locale).contains("shared") || str3.toLowerCase(locale).contains("mumu") || str4.toLowerCase(locale).contains("shared") || str4.toLowerCase(locale).contains("mumu")) {
                            }
                        }
                        File file5 = new File(str4);
                        if (!file5.isDirectory()) {
                            continue;
                        } else {
                            if (str2 != null && !str2.isEmpty() && new File(file5, str2).exists()) {
                                File canonicalFile4 = file5.getCanonicalFile();
                                bufferedReader.close();
                                return canonicalFile4;
                            }
                            if (file4 == null) {
                                file4 = file5;
                            }
                        }
                    }
                } catch (Throwable th) {
                    try {
                        bufferedReader.close();
                        throw th;
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                        throw th;
                    }
                }
            }
        } catch (Throwable unused2) {
        }
        if (str2 != null && !str2.isEmpty()) {
            for (String str6 : volumes(context)) {
                if (new File(str6, str2).exists()) {
                    return new File(str6).getCanonicalFile();
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Storage volume '");
        sb.append(str);
        sb.append("' is not accessible as a local directory.\n\n");
        sb.append("Detected storage on this device:\n");
        if (storageVolumes != null && !storageVolumes.isEmpty()) {
            for (StorageVolume storageVolume3 : storageVolumes) {
                sb.append("• ");
                sb.append(storageVolume3.getDescription(context));
                sb.append(" [UUID: ");
                sb.append(storageVolume3.getUuid());
                sb.append(", primary: ");
                sb.append(storageVolume3.isPrimary());
                sb.append(", path: ");
                sb.append(getVolumeDirectory(storageVolume3));
                sb.append("]\n");
            }
        } else {
            sb.append("• None reported by StorageManager\n");
        }
        sb.append("\nTip: Use 'Play from Folder' and select one of the detected folders or type the path directly.");
        throw new IOException(sb.toString());
    }

    public static List<String> volumes(Context context) {
        ArrayList arrayList = new ArrayList();
        try {
            StorageManager storageManager = (StorageManager) context.getSystemService(StorageManager.class);
            if (storageManager != null) {
                Iterator<StorageVolume> it = storageManager.getStorageVolumes().iterator();
                while (it.hasNext()) {
                    File volumeDirectory = getVolumeDirectory(it.next());
                    if (volumeDirectory != null && volumeDirectory.isDirectory() && !arrayList.contains(volumeDirectory.getPath())) {
                        arrayList.add(volumeDirectory.getPath());
                    }
                }
            }
        } catch (Throwable unused) {
        }
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader("/proc/mounts"));
            while (true) {
                try {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    String[] strArrSplit = line.split("\\s+");
                    if (strArrSplit.length >= 3) {
                        String str = strArrSplit[0];
                        String str2 = strArrSplit[1];
                        String str3 = strArrSplit[2];
                        if (!str3.equals("9p") && !str3.equals("vboxsf") && !str3.equals("virtiofs")) {
                            Locale locale = Locale.ROOT;
                            if (str.toLowerCase(locale).contains("shared") || str.toLowerCase(locale).contains("mumu") || str2.toLowerCase(locale).contains("mumu") || str2.toLowerCase(locale).contains("shared")) {
                            }
                        }
                        File file = new File(str2);
                        if (file.isDirectory() && !arrayList.contains(file.getPath())) {
                            arrayList.add(file.getPath());
                        }
                    }
                } catch (Throwable th) {
                    try {
                        bufferedReader.close();
                        throw th;
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                        throw th;
                    }
                }
            }
            bufferedReader.close();
        } catch (Throwable unused2) {
        }
        String[] strArr = {new File(Environment.getExternalStorageDirectory(), "$MuMu12Shared").getPath(), new File(Environment.getExternalStorageDirectory(), "MuMu12Shared").getPath(), new File(Environment.getExternalStorageDirectory(), "$MuMuShared").getPath(), new File(Environment.getExternalStorageDirectory(), "srceng").getPath(), new File(Environment.getExternalStorageDirectory(), "Download/srceng").getPath(), "/sdcard/$MuMu12Shared", "/sdcard/MuMu12Shared", "/sdcard/$MuMuShared", "/storage/$MuMu12Shared", "/storage/MuMu12Shared", "/mnt/shared", "/mnt/shared/MuMuShared", "/mnt/shared_folder", "/mnt/windows"};
        for (int i = 0; i < 14; i++) {
            File file2 = new File(strArr[i]);
            if (file2.isDirectory() && !arrayList.contains(file2.getPath())) {
                arrayList.add(file2.getPath());
            }
        }
        return arrayList;
    }
}
