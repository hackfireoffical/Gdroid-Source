package com.gmodvr.flat;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;

/* JADX INFO: loaded from: classes.dex */
final class WorkshopInstallSettings {
    private static final String ASK_REQUIRED_FILE = "workshop-ask-required";
    private static final String FILE = "workshop-packed-addons";

    public static boolean packed(File file) {
        try {
            FileInputStream fileInputStream = new FileInputStream(new File(file, FILE));
            try {
                boolean z = fileInputStream.read() != 0;
                fileInputStream.close();
                return z;
            } catch (Throwable th) {
                try {
                    fileInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException unused) {
            return true;
        }
    }

    public static void setPacked(File file, boolean z) throws IOException {
        write(file, FILE, ".workshop-packed-", z);
    }

    public static boolean askRequired(File file) {
        try {
            FileInputStream fileInputStream = new FileInputStream(new File(file, ASK_REQUIRED_FILE));
            try {
                boolean z = fileInputStream.read() == 1;
                fileInputStream.close();
                return z;
            } catch (Throwable th) {
                try {
                    fileInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException unused) {
            return false;
        }
    }

    public static void setAskRequired(File file, boolean z) throws IOException {
        write(file, ASK_REQUIRED_FILE, ".workshop-ask-required-", z);
    }

    private static void write(File file, String str, String str2, boolean z) throws IOException {
        Path pathCreateTempFile = Files.createTempFile(file.toPath(), str2, ".tmp", new FileAttribute[0]);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(pathCreateTempFile.toFile());
            try {
                fileOutputStream.write(z ? 1 : 0);
                fileOutputStream.getFD().sync();
                fileOutputStream.close();
                Files.move(pathCreateTempFile, new File(file, str).toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                Files.deleteIfExists(pathCreateTempFile);
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            Files.deleteIfExists(pathCreateTempFile);
            throw th3;
        }
    }

    private WorkshopInstallSettings() {
    }
}
