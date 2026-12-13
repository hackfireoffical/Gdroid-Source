package com.gmodvr.flat;

import android.content.Context;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.util.Log;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
final class GameMedia {
    private GameMedia() {
    }

    public static void scanScreenshot(Context context, String str, final MediaScannerConnection.OnScanCompletedListener onScanCompletedListener) {
        MediaScannerConnection.scanFile(context.getApplicationContext(), new String[]{str}, new String[]{"image/jpeg"}, new MediaScannerConnection.OnScanCompletedListener() { // from class: com.gmodvr.flat.GameMedia$$ExternalSyntheticLambda0
            @Override // android.media.MediaScannerConnection.OnScanCompletedListener
            public final void onScanCompleted(String str2, Uri uri) {
                GameMedia.lambda$scanScreenshot$0(onScanCompletedListener, str2, uri);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$scanScreenshot$0(MediaScannerConnection.OnScanCompletedListener onScanCompletedListener, String str, Uri uri) {
        if (uri == null) {
            Log.w("GDroid", "Could not index screenshot in gallery: " + str);
        } else {
            Log.i("GDroid", "Indexed screenshot in gallery: " + str + " (" + uri + ")");
        }
        if (onScanCompletedListener != null) {
            onScanCompletedListener.onScanCompleted(str, uri);
        }
    }

    public static void hide(File file) throws IOException {
        Storage.mkdir(file);
        File file2 = new File(file, ".nomedia");
        if (file2.isFile() || file2.createNewFile() || file2.isFile()) {
            return;
        }
        throw new IOException("Cannot hide game media in " + file);
    }

    public static File protectExistingContent(File file) {
        if (!file.isDirectory()) {
            return file;
        }
        try {
            if (file.getCanonicalFile().getName().equals("srceng")) {
                hide(file);
                return file;
            }
        } catch (IOException | SecurityException unused) {
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                if (file2.isDirectory() && !Files.isSymbolicLink(file2.toPath())) {
                    String name = file2.getName();
                    if (GameFolder.destination(name) != null || Arrays.asList("cstrike", "hl1", "hl1mp", "hl2mp", "dod").contains(name)) {
                        try {
                            hide(file2);
                        } catch (IOException | SecurityException unused2) {
                        }
                    }
                }
            }
        }
        return file;
    }
}
