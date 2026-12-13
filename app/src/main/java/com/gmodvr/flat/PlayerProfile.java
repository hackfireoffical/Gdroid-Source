package com.gmodvr.flat;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import in.dragonbra.javasteam.types.SteamID;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
final class PlayerProfile {
    static final String AVATAR_FILE = "gmodvr_avatar.rgba";
    static final String AVATAR_KEY = "avatar_enabled";
    static final int AVATAR_SIZE = 184;
    static final String COUNTRY_KEY = "country";
    static final String DEFAULT_AVATAR_FILE = "gmodvr_avatar_default.rgba";
    static final String LANGUAGE_KEY = "language";
    private static final String LANGUAGE_MARKER = ".gmodvr_language_applied";
    private static final String LANGUAGE_MARKER_SPELLING = "retail-spelling";
    static final String PREFS = "player_profile";
    static final String PROFILE_CONFIG = "gmodvr_profile.txt";
    static final String SOURCE_CUSTOM = "custom";
    static final String SOURCE_DEFAULT = "default";
    static final String SOURCE_DEVICE = "device";
    static final String SOURCE_NONE = "none";
    static final String SOURCE_STEAM = "steam";
    private static final String STEAM_ACCOUNT = "steam_account";
    static final String STEAM_ATTEMPT = "steam_attempt";
    private static final String STEAM_AVATAR_HASH = "steam_avatar_hash";
    static final long STEAM_BASE = 76561197960265728L;
    private static final String STEAM_COUNTRY = "steam_country";
    static final String STEAM_FETCHED = "steam_fetched";
    private static final String STEAM_FOR = "steam_for";
    private static final String STEAM_ID = "steam_id64";
    private static final String STEAM_NAME = "steam_name";
    private static final Pattern SAVED_LANGUAGE = Pattern.compile("(?im)^[ \\t]*gmod_language[ \\t]+\"?([^\"\\r\\n]*)\"?");
    private static final Pattern SUB = Pattern.compile("\"sub\"\\s*:\\s*\"(\\d{1,20})\"");

    public static boolean isIndividualSteamId(long j) {
        return (j >>> 56) == 1 && ((j >>> 52) & 15) == 1 && ((j >>> 32) & SteamID.ACCOUNT_INSTANCE_MASK) == 1 && (j & SteamID.ACCOUNT_ID_MASK) != 0;
    }

    public static boolean isLocalSteamId(long j) {
        long j2 = j - STEAM_BASE;
        return j2 >= 3221225472L && j2 <= SteamID.ACCOUNT_ID_MASK;
    }

    public static long localSteamId(int i) {
        return ((((long) i) & 1073741823) | 3221225472L) + STEAM_BASE;
    }

    private PlayerProfile() {
    }

    public static Long jwtSubject(String str) {
        if (str == null) {
            return null;
        }
        try {
            String[] strArrSplit = str.split("\\.", -1);
            if (strArrSplit.length == 3 && !strArrSplit[1].isEmpty() && strArrSplit[1].length() <= 16384) {
                Matcher matcher = SUB.matcher(new String(Base64.getUrlDecoder().decode(strArrSplit[1]), StandardCharsets.UTF_8));
                if (!matcher.find()) {
                    return null;
                }
                long unsignedLong = Long.parseUnsignedLong(matcher.group(1));
                if (isIndividualSteamId(unsignedLong)) {
                    return Long.valueOf(unsignedLong);
                }
                return null;
            }
            return null;
        } catch (RuntimeException unused) {
            return null;
        }
    }

    public static String steamName(String str) {
        if (str == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        int iCharCount = 0;
        int iCharCount2 = 0;
        while (iCharCount2 < str.length()) {
            int iCodePointAt = str.codePointAt(iCharCount2);
            iCharCount2 += Character.charCount(iCodePointAt);
            int type = Character.getType(iCodePointAt);
            if (iCodePointAt != 34 && !Character.isISOControl(iCodePointAt) && type != 16 && type != 19) {
                sb.appendCodePoint(iCodePointAt);
            }
        }
        String strTrim = sb.toString().trim();
        StringBuilder sb2 = new StringBuilder();
        int length = 0;
        while (iCharCount < strTrim.length()) {
            int iCodePointAt2 = strTrim.codePointAt(iCharCount);
            length += new String(Character.toChars(iCodePointAt2)).getBytes(StandardCharsets.UTF_8).length;
            if (length > 31) {
                break;
            }
            sb2.appendCodePoint(iCodePointAt2);
            iCharCount += Character.charCount(iCodePointAt2);
        }
        try {
            return PlayerName.validate(sb2.toString());
        } catch (IllegalArgumentException unused) {
            return null;
        }
    }

    public static final class Name {
        final String exec;
        final String source;
        final String value;

        public Name(String str, String str2, String str3) {
            this.value = str;
            this.exec = str2;
            this.source = str3;
        }
    }

    public static Name name(String str, String str2) {
        if (str != null) {
            try {
                String strValidate = PlayerName.validate(str);
                return new Name(strValidate, strValidate, SOURCE_CUSTOM);
            } catch (IllegalArgumentException unused) {
            }
        }
        if (str2 != null) {
            return new Name(str2, str2, SOURCE_STEAM);
        }
        return new Name("unnamed", null, SOURCE_DEFAULT);
    }

    public static String country(String str) {
        String strCountryOrNull = countryOrNull(str);
        if (strCountryOrNull != null) {
            return strCountryOrNull;
        }
        throw new IllegalArgumentException("Enter a two-letter country code, such as US or DE.");
    }

    public static String countryOrNull(String str) {
        if (str == null) {
            return null;
        }
        String upperCase = str.trim().toUpperCase(Locale.ROOT);
        if (upperCase.matches("[A-Z]{2}")) {
            return upperCase;
        }
        return null;
    }

    public static String automaticCountry(String str, String str2) {
        String strCountryOrNull = countryOrNull(str);
        if (strCountryOrNull != null) {
            return strCountryOrNull;
        }
        String strCountryOrNull2 = countryOrNull(str2);
        return strCountryOrNull2 != null ? strCountryOrNull2 : "US";
    }

    public static String quote(String str) {
        return str.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static String keyValues(String str, Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        sb.append('\"');
        sb.append(quote(str));
        sb.append("\"\n{\n");
        for (Map.Entry<String, String> entry : map.entrySet()) {
            sb.append("\t\"");
            sb.append(quote(entry.getKey()));
            sb.append("\"\t\"");
            sb.append(quote(entry.getValue()));
            sb.append("\"\n");
        }
        sb.append("}\n");
        return sb.toString();
    }

    public static String profileText(Snapshot snapshot) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        linkedHashMap.put("version", "1");
        linkedHashMap.put("name", snapshot.name);
        linkedHashMap.put("steamid64", Long.toUnsignedString(snapshot.steamId64));
        linkedHashMap.put("linked", snapshot.linked ? "1" : "0");
        linkedHashMap.put(COUNTRY_KEY, snapshot.country);
        linkedHashMap.put(LANGUAGE_KEY, snapshot.language);
        linkedHashMap.put("avatar", snapshot.avatarEnabled ? "1" : "0");
        return keyValues("GModProfile", linkedHashMap);
    }

    public static byte[] rgbaFile(int i, int i2, int[] iArr) {
        if (i <= 0 || i2 <= 0 || iArr == null || iArr.length != i * i2) {
            throw new IllegalArgumentException("Avatar pixels do not match the size");
        }
        ByteBuffer byteBufferOrder = ByteBuffer.allocate((iArr.length * 4) + 12).order(ByteOrder.LITTLE_ENDIAN);
        byteBufferOrder.put("GMAV".getBytes(StandardCharsets.US_ASCII)).putInt(i).putInt(i2);
        for (int i3 : iArr) {
            byteBufferOrder.put((byte) (i3 >> 16)).put((byte) (i3 >> 8)).put((byte) i3).put((byte) (i3 >>> 24));
        }
        return byteBufferOrder.array();
    }

    public static String avatarHex(byte[] bArr) {
        if (bArr == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        int length = bArr.length;
        boolean z = false;
        for (int i = 0; i < length; i++) {
            byte b = bArr[i];
            z |= b != 0;
            sb.append(String.format(Locale.ROOT, "%02x", Integer.valueOf(b & 255)));
        }
        if (z) {
            return sb.toString();
        }
        return null;
    }

    public static String languageCommand(String str, String str2, String[] strArr) {
        return languageCommand(str, str2, null, strArr);
    }

    public static String languageCommand(String str, String str2, String str3, String[] strArr) {
        String strGmodLanguage;
        if (str == null || str.isEmpty() || (strGmodLanguage = SteamLanguages.gmodLanguage(str, strArr)) == null) {
            return "";
        }
        boolean z = (str3 == null || !str3.equalsIgnoreCase(strGmodLanguage) || str3.equals(strGmodLanguage)) ? false : true;
        if (str.equals(str2) && !z) {
            return "";
        }
        return "gmod_language \"" + strGmodLanguage + "\"\n";
    }

    public static String savedLanguage(String str) {
        Pattern pattern = SAVED_LANGUAGE;
        if (str == null) {
            str = "";
        }
        Matcher matcher = pattern.matcher(str);
        String strTrim = null;
        while (matcher.find()) {
            strTrim = matcher.group(1).trim();
        }
        return strTrim;
    }

    public static final class SteamInfo {
        byte[] avatarHash;
        String country;
        String name;
        final long steamId;

        public SteamInfo(long j) {
            this.steamId = j;
        }
    }

    public static final class Snapshot {
        boolean avatarEnabled;
        String avatarPath;
        String avatarSource;
        String country;
        String countrySource;
        String defaultAvatarPath;
        String execName;
        String language;
        boolean linked;
        String name;
        String nameSource;
        long steamFetched;
        long steamId64;
        String steamName;

        public Bundle toBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("name", this.name);
            bundle.putString("exec_name", this.execName);
            bundle.putString("name_source", this.nameSource);
            bundle.putString(PlayerProfile.COUNTRY_KEY, this.country);
            bundle.putString("country_source", this.countrySource);
            bundle.putString(PlayerProfile.LANGUAGE_KEY, this.language);
            bundle.putBoolean("linked", this.linked);
            bundle.putBoolean(PlayerProfile.AVATAR_KEY, this.avatarEnabled);
            bundle.putLong("steamid64", this.steamId64);
            bundle.putString("avatar_path", this.avatarPath);
            bundle.putString("avatar_source", this.avatarSource);
            bundle.putString("default_avatar_path", this.defaultAvatarPath);
            bundle.putString(PlayerProfile.STEAM_NAME, this.steamName);
            bundle.putLong(PlayerProfile.STEAM_FETCHED, this.steamFetched);
            return bundle;
        }

        public static Snapshot fromBundle(Bundle bundle) {
            Snapshot snapshot = new Snapshot();
            snapshot.name = bundle.getString("name");
            snapshot.execName = bundle.getString("exec_name");
            snapshot.nameSource = bundle.getString("name_source");
            snapshot.country = bundle.getString(PlayerProfile.COUNTRY_KEY);
            snapshot.countrySource = bundle.getString("country_source");
            snapshot.language = bundle.getString(PlayerProfile.LANGUAGE_KEY, "");
            snapshot.linked = bundle.getBoolean("linked");
            snapshot.avatarEnabled = bundle.getBoolean(PlayerProfile.AVATAR_KEY, true);
            snapshot.steamId64 = bundle.getLong("steamid64");
            snapshot.avatarPath = bundle.getString("avatar_path");
            snapshot.avatarSource = bundle.getString("avatar_source");
            snapshot.defaultAvatarPath = bundle.getString("default_avatar_path");
            snapshot.steamName = bundle.getString(PlayerProfile.STEAM_NAME);
            snapshot.steamFetched = bundle.getLong(PlayerProfile.STEAM_FETCHED);
            if (snapshot.name == null || snapshot.country == null || snapshot.steamId64 == 0) {
                throw new IllegalStateException("Incomplete profile");
            }
            return snapshot;
        }
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, 0);
    }

    public static File dir(Context context) {
        return new File(context.getFilesDir(), "profile");
    }

    public static File customAvatar(Context context) {
        return new File(dir(context), "avatar_custom.png");
    }

    public static File steamAvatar(Context context) {
        return new File(dir(context), "avatar_steam.png");
    }

    public static File defaultAvatar(Context context) {
        return new File(dir(context), "avatar_default.png");
    }

    private static File localIdFile(Context context) {
        return new File(dir(context), "local_steamid");
    }

    public static long localSteamId(Context context, boolean z) {
        Long localId;
        synchronized (PlayerProfile.class) {
            try {
                File fileLocalIdFile = localIdFile(context);
                if (!z && (localId = readLocalId(fileLocalIdFile)) != null) {
                    return localId.longValue();
                }
                long jLocalSteamId = localSteamId(new SecureRandom().nextInt());
                try {
                    Storage.mkdir(fileLocalIdFile.getParentFile());
                    File file = new File(fileLocalIdFile.getPath() + ".tmp");
                    Files.write(file.toPath(), (Long.toUnsignedString(jLocalSteamId) + "\n").getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                    if (z) {
                        Files.move(file.toPath(), fileLocalIdFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    } else {
                        try {
                            Files.move(file.toPath(), fileLocalIdFile.toPath(), new CopyOption[0]);
                        } catch (FileAlreadyExistsException unused) {
                            Files.deleteIfExists(file.toPath());
                            Long localId2 = readLocalId(fileLocalIdFile);
                            if (localId2 != null) {
                                return localId2.longValue();
                            }
                            Files.write(fileLocalIdFile.toPath(), (Long.toUnsignedString(jLocalSteamId) + "\n").getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                        }
                    }
                } catch (IOException unused2) {
                    Log.w("GDroid", "Local profile ID not saved");
                }
                return jLocalSteamId;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private static Long readLocalId(File file) {
        try {
            long unsignedLong = Long.parseUnsignedLong(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).trim());
            if (isLocalSteamId(unsignedLong)) {
                return Long.valueOf(unsignedLong);
            }
            return null;
        } catch (IOException | RuntimeException unused) {
            return null;
        }
    }

    public static void rememberSteamId(Context context, String str, long j) {
        if (str == null || str.isEmpty() || !isIndividualSteamId(j)) {
            return;
        }
        prefs(context).edit().putString(STEAM_ACCOUNT, str).putString(STEAM_ID, Long.toUnsignedString(j)).commit();
    }

    public static Long linkedSteamId(Context context) {
        synchronized (SteamCredentialStore.class) {
            try {
                SteamCredentialStore steamCredentialStore = new SteamCredentialStore(context);
                if (!steamCredentialStore.hasSavedSession()) {
                    return null;
                }
                String strUsername = steamCredentialStore.username();
                SharedPreferences sharedPreferencesPrefs = prefs(context);
                if (strUsername.equals(sharedPreferencesPrefs.getString(STEAM_ACCOUNT, ""))) {
                    try {
                        long unsignedLong = Long.parseUnsignedLong(sharedPreferencesPrefs.getString(STEAM_ID, ""));
                        if (isIndividualSteamId(unsignedLong)) {
                            return Long.valueOf(unsignedLong);
                        }
                    } catch (NumberFormatException unused) {
                    }
                }
                try {
                    Long lJwtSubject = jwtSubject(steamCredentialStore.token(strUsername));
                    if (lJwtSubject != null) {
                        rememberSteamId(context, strUsername, lJwtSubject.longValue());
                        return lJwtSubject;
                    }
                } catch (Exception unused2) {
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static boolean steamCacheFor(SharedPreferences sharedPreferences, long j) {
        return Long.toUnsignedString(j).equals(sharedPreferences.getString(STEAM_FOR, ""));
    }

    public static Snapshot compute(Context context) {
        String str;
        boolean z = false;
        SharedPreferences sharedPreferences = context.getSharedPreferences("settings", 0);
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        Snapshot snapshot = new Snapshot();
        Long lLinkedSteamId = linkedSteamId(context);
        boolean z2 = lLinkedSteamId != null;
        snapshot.linked = z2;
        snapshot.steamId64 = z2 ? lLinkedSteamId.longValue() : localSteamId(context, false);
        if (snapshot.linked && steamCacheFor(sharedPreferencesPrefs, lLinkedSteamId.longValue())) {
            z = true;
        }
        snapshot.steamName = z ? steamName(sharedPreferencesPrefs.getString(STEAM_NAME, null)) : null;
        snapshot.steamFetched = z ? sharedPreferencesPrefs.getLong(STEAM_FETCHED, 0L) : 0L;
        Name name = name(sharedPreferences.getString("gmod_player_name", null), snapshot.steamName);
        snapshot.name = name.value;
        snapshot.execName = name.exec;
        snapshot.nameSource = name.source;
        String strCountryOrNull = countryOrNull(sharedPreferencesPrefs.getString(COUNTRY_KEY, null));
        String strCountryOrNull2 = z ? countryOrNull(sharedPreferencesPrefs.getString(STEAM_COUNTRY, null)) : null;
        String strCountryOrNull3 = countryOrNull(Locale.getDefault().getCountry());
        snapshot.country = strCountryOrNull != null ? strCountryOrNull : automaticCountry(strCountryOrNull2, strCountryOrNull3);
        if (strCountryOrNull != null) {
            str = SOURCE_CUSTOM;
        } else if (strCountryOrNull2 != null) {
            str = SOURCE_STEAM;
        } else {
            str = strCountryOrNull3 != null ? SOURCE_DEVICE : SOURCE_DEFAULT;
        }
        snapshot.countrySource = str;
        snapshot.language = SteamLanguages.gmodKey(sharedPreferencesPrefs.getString(LANGUAGE_KEY, ""));
        snapshot.avatarEnabled = sharedPreferencesPrefs.getBoolean(AVATAR_KEY, true);
        File fileCustomAvatar = customAvatar(context);
        File fileSteamAvatar = steamAvatar(context);
        File fileDefaultAvatar = defaultAvatar(context);
        if (fileCustomAvatar.isFile()) {
            snapshot.avatarPath = fileCustomAvatar.getPath();
            snapshot.avatarSource = SOURCE_CUSTOM;
        } else if (z && fileSteamAvatar.isFile()) {
            snapshot.avatarPath = fileSteamAvatar.getPath();
            snapshot.avatarSource = SOURCE_STEAM;
        } else {
            snapshot.avatarSource = SOURCE_NONE;
        }
        snapshot.defaultAvatarPath = fileDefaultAvatar.isFile() ? fileDefaultAvatar.getPath() : null;
        return snapshot;
    }

    public static Snapshot snapshot(Context context) {
        try {
            return Snapshot.fromBundle(SteamIdentityProvider.profile(context));
        } catch (IOException | RuntimeException unused) {
            Log.w("GDroid", "Profile read locally: launcher provider unavailable");
            return compute(context);
        }
    }

    public static void saveSteam(Context context, SteamInfo steamInfo, String str, Bitmap bitmap) throws IOException {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        String unsignedString = Long.toUnsignedString(steamInfo.steamId);
        boolean zEquals = unsignedString.equals(sharedPreferencesPrefs.getString(STEAM_FOR, ""));
        SharedPreferences.Editor editorPutLong = sharedPreferencesPrefs.edit().putString(STEAM_FOR, unsignedString).putLong(STEAM_FETCHED, System.currentTimeMillis());
        String str2 = steamInfo.name;
        if (str2 != null && !str2.isEmpty()) {
            editorPutLong.putString(STEAM_NAME, steamInfo.name);
        } else if (!zEquals) {
            editorPutLong.remove(STEAM_NAME);
        }
        if (countryOrNull(steamInfo.country) != null) {
            editorPutLong.putString(STEAM_COUNTRY, countryOrNull(steamInfo.country));
        } else if (!zEquals) {
            editorPutLong.remove(STEAM_COUNTRY);
        }
        File fileSteamAvatar = steamAvatar(context);
        if (steamInfo.avatarHash != null && str == null) {
            Files.deleteIfExists(fileSteamAvatar.toPath());
            editorPutLong.remove(STEAM_AVATAR_HASH);
        } else if (bitmap != null) {
            savePng(squareAvatar(bitmap), fileSteamAvatar);
            editorPutLong.putString(STEAM_AVATAR_HASH, str);
        } else if (!zEquals) {
            Files.deleteIfExists(fileSteamAvatar.toPath());
            editorPutLong.remove(STEAM_AVATAR_HASH);
        }
        editorPutLong.commit();
    }

    public static boolean hasSteamAvatar(Context context, long j, String str) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        return str != null && steamCacheFor(sharedPreferencesPrefs, j) && str.equals(sharedPreferencesPrefs.getString(STEAM_AVATAR_HASH, "")) && steamAvatar(context).isFile();
    }

    public static Bitmap squareAvatar(Bitmap bitmap) {
        int iMin = Math.min(bitmap.getWidth(), bitmap.getHeight());
        if (iMin != bitmap.getWidth() || iMin != bitmap.getHeight()) {
            bitmap = Bitmap.createBitmap(bitmap, (bitmap.getWidth() - iMin) / 2, (bitmap.getHeight() - iMin) / 2, iMin, iMin);
        }
        if (iMin == AVATAR_SIZE && bitmap.getConfig() == Bitmap.Config.ARGB_8888) {
            return bitmap;
        }
        Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmap, AVATAR_SIZE, AVATAR_SIZE, true);
        Bitmap.Config config = bitmapCreateScaledBitmap.getConfig();
        Bitmap.Config config2 = Bitmap.Config.ARGB_8888;
        return config == config2 ? bitmapCreateScaledBitmap : bitmapCreateScaledBitmap.copy(config2, false);
    }

    public static void savePng(Bitmap bitmap, File file) throws IOException {
        Storage.mkdir(file.getParentFile());
        File file2 = new File(file.getPath() + ".tmp");
        FileOutputStream fileOutputStream = new FileOutputStream(file2);
        try {
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream)) {
                throw new IOException("Could not save the picture");
            }
            fileOutputStream.getFD().sync();
            fileOutputStream.close();
            Files.move(file2.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Throwable th) {
            try {
                fileOutputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static void install(File file, Snapshot snapshot) throws IOException {
        File file2 = new File(file, "cfg");
        Storage.atomicText(new File(file2, PROFILE_CONFIG), profileText(snapshot));
        writeAvatar(new File(file2, AVATAR_FILE), snapshot.avatarEnabled ? snapshot.avatarPath : null);
        writeAvatar(new File(file2, DEFAULT_AVATAR_FILE), snapshot.defaultAvatarPath);
    }

    private static void writeAvatar(File file, String str) throws IOException {
        Bitmap bitmapDecodeFile = str == null ? null : BitmapFactory.decodeFile(str);
        if (bitmapDecodeFile == null) {
            Files.deleteIfExists(file.toPath());
            return;
        }
        Bitmap bitmapSquareAvatar = squareAvatar(bitmapDecodeFile);
        int[] iArr = new int[33856];
        bitmapSquareAvatar.getPixels(iArr, 0, AVATAR_SIZE, 0, 0, AVATAR_SIZE, AVATAR_SIZE);
        Storage.atomicBytes(file, rgbaFile(AVATAR_SIZE, AVATAR_SIZE, iArr));
    }

    public static String languageCommand(File file, File file2, String str) {
        String strTrim;
        String strSavedLanguage = null;
        boolean z = false;
        try {
            String[] strArrSplit = new String(Files.readAllBytes(new File(file, "cfg/.gmodvr_language_applied").toPath()), StandardCharsets.UTF_8).split("\n");
            strTrim = strArrSplit[0].trim();
            try {
                if (strArrSplit.length > 1 && LANGUAGE_MARKER_SPELLING.equals(strArrSplit[1].trim())) {
                    z = true;
                }
            } catch (IOException unused) {
            }
        } catch (IOException unused2) {
            strTrim = null;
        }
        if (!z) {
            try {
                strSavedLanguage = savedLanguage(LaunchSettings.read(new File(file, "cfg/config.cfg")));
            } catch (IOException unused3) {
            }
        }
        return languageCommand(str, strTrim, strSavedLanguage, new File(file2, "garrysmod/resource/localization").list());
    }

    public static void languageApplied(File file, String str) {
        try {
            File file2 = new File(file, "cfg/.gmodvr_language_applied");
            StringBuilder sb = new StringBuilder();
            if (str == null) {
                str = "";
            }
            sb.append(str);
            sb.append("\n");
            sb.append(LANGUAGE_MARKER_SPELLING);
            sb.append("\n");
            Storage.atomicText(file2, sb.toString());
        } catch (IOException e) {
            Log.w("GDroid", "Profile language marker not saved", e);
        }
    }
}
