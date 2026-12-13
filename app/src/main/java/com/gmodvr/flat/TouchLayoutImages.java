package com.gmodvr.flat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
final class TouchLayoutImages {
    static final String PREFIX = "gmodvr_touch_icons/";

    private TouchLayoutImages() {
    }

    public static String name(CustomButtonImage customButtonImage) {
        try {
            byte[] bArrDigest = MessageDigest.getInstance("SHA-256").digest(customButtonImage.rgba());
            StringBuilder sb = new StringBuilder(PREFIX);
            for (byte b : bArrDigest) {
                sb.append(String.format(Locale.ROOT, "%02x", Integer.valueOf(b & 255)));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean managed(String str) {
        return str.startsWith(PREFIX);
    }

    private static Map<String, String> artwork(TouchLayout touchLayout) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (TouchLayout.Button button : touchLayout.buttons) {
            linkedHashMap.put(button.texture, button.label());
        }
        linkedHashMap.put(touchLayout.moreCloseTexture, "⋯ menu X icon");
        linkedHashMap.put(touchLayout.joystickBaseTexture, "joystick ring");
        linkedHashMap.put(touchLayout.joystickKnobTexture, "joystick knob");
        return linkedHashMap;
    }

    public static Map<String, CustomButtonImage> referenced(TouchLayout touchLayout, Map<String, CustomButtonImage> map) throws IOException {
        HashMap map2 = new HashMap();
        for (Map.Entry<String, String> entry : artwork(touchLayout).entrySet()) {
            String key = entry.getKey();
            if (managed(key)) {
                CustomButtonImage customButtonImage = map.get(key);
                if (customButtonImage == null || !key.equals(name(customButtonImage))) {
                    throw new IOException("Missing or damaged artwork for " + entry.getValue() + ".");
                }
                map2.put(key, customButtonImage);
            }
        }
        return map2;
    }

    public static JSONObject json(Map<String, CustomButtonImage> map) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        for (Map.Entry<String, CustomButtonImage> entry : map.entrySet()) {
            jSONObject.put(entry.getKey(), entry.getValue().encoded);
        }
        return jSONObject;
    }

    public static Map<String, CustomButtonImage> read(JSONObject jSONObject) throws IOException {
        HashMap map = new HashMap();
        if (jSONObject == null) {
            return map;
        }
        try {
            Iterator<String> itKeys = jSONObject.keys();
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                CustomButtonImage customButtonImageDecode = CustomButtonImage.decode(jSONObject.getString(next));
                if (!next.equals(name(customButtonImageDecode))) {
                    throw new IOException("Invalid control artwork name.");
                }
                map.put(next, customButtonImageDecode);
            }
            return map;
        } catch (IllegalArgumentException e) {
            e = e;
            throw new IOException("Invalid control artwork.", e);
        } catch (JSONException e2) {
            e = e2;
            throw new IOException("Invalid control artwork.", e);
        }
    }

    public static void load(File file, TouchLayout touchLayout, Map<String, CustomButtonImage> map) throws IOException {
        for (Map.Entry<String, String> entry : artwork(touchLayout).entrySet()) {
            String key = entry.getKey();
            if (managed(key) && !map.containsKey(key)) {
                if (!key.matches("gmodvr_touch_icons/[0-9a-f]{64}")) {
                    throw new IOException("Invalid control artwork name.");
                }
                File fileChild = Storage.child(file, "materials/" + key + ".vtf");
                if (!fileChild.isFile() || fileChild.length() > 262400) {
                    throw new IOException("Missing or damaged artwork for " + entry.getValue() + ".");
                }
                VtfPreview vtfPreviewDecode = VtfPreview.decode(Files.readAllBytes(fileChild.toPath()));
                if (vtfPreviewDecode.width != 256 || vtfPreviewDecode.height != 256) {
                    throw new IOException("Invalid control artwork dimensions.");
                }
                CustomButtonImage customButtonImageFromArgb = CustomButtonImage.fromArgb(vtfPreviewDecode.pixels);
                if (!key.equals(name(customButtonImageFromArgb))) {
                    throw new IOException("Damaged control artwork.");
                }
                map.put(key, customButtonImageFromArgb);
            }
        }
    }

    public static void install(File file, TouchLayout touchLayout, Map<String, CustomButtonImage> map) throws IOException {
        for (Map.Entry<String, CustomButtonImage> entry : referenced(touchLayout, map).entrySet()) {
            String key = entry.getKey();
            File fileChild = Storage.child(file, "materials/" + key + ".vtf");
            Storage.mkdir(fileChild.getParentFile());
            Storage.atomicBytes(fileChild, VtfWriter.rgba8888(256, 256, entry.getValue().rgba()));
            Storage.atomicText(Storage.child(file, "materials/" + key + ".vmt"), VtfWriter.touchVmt(key));
        }
    }
}
