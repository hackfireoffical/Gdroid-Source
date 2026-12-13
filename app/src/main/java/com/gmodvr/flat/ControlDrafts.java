package com.gmodvr.flat;

import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
final class ControlDrafts {
    private ControlDrafts() {
    }

    public static String save(Context context, String str, JSONObject jSONObject) throws IOException {
        if (str == null) {
            str = UUID.randomUUID().toString();
        }
        Storage.atomicText(file(context, str), jSONObject.toString());
        return str;
    }

    public static JSONObject load(Context context, String str) throws IOException {
        try {
            return new JSONObject(new String(Files.readAllBytes(file(context, str).toPath()), StandardCharsets.UTF_8));
        } catch (JSONException e) {
            throw new IOException("The control editor draft is damaged.", e);
        }
    }

    public static void delete(Context context, String str) {
        if (str == null) {
            return;
        }
        try {
            Files.deleteIfExists(file(context, str).toPath());
        } catch (IOException unused) {
        }
    }

    private static File file(Context context, String str) throws IOException {
        if (str == null || !str.matches("[a-f0-9-]{36}")) {
            throw new IOException("Invalid control editor draft.");
        }
        return new File(context.getCacheDir(), "controls-" + str + ".json");
    }
}
