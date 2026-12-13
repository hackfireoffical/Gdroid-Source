package com.gmodvr.flat;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: loaded from: classes.dex */
final class SteamProfileSync {
    private static final long RETRY_MS = 3600000;
    static final long STALE_MS = 86400000;
    private static final AtomicBoolean running = new AtomicBoolean();

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$refresh$0(String str) {
    }

    private SteamProfileSync() {
    }

    public static boolean running() {
        return running.get();
    }

    public static boolean dueAutomatically(Context context, PlayerProfile.Snapshot snapshot) {
        if (!snapshot.linked) {
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        return jCurrentTimeMillis - snapshot.steamFetched > STALE_MS && jCurrentTimeMillis - PlayerProfile.prefs(context).getLong("steam_attempt", 0L) > RETRY_MS;
    }

    public static void capture(Context context, SteamSession steamSession, String str) throws Exception {
        Bitmap bitmapDownload;
        PlayerProfile.SteamInfo steamInfoOwnProfile = steamSession.ownProfile(10);
        PlayerProfile.rememberSteamId(context, str, steamInfoOwnProfile.steamId);
        String strAvatarHex = PlayerProfile.avatarHex(steamInfoOwnProfile.avatarHash);
        if (strAvatarHex == null || PlayerProfile.hasSteamAvatar(context, steamInfoOwnProfile.steamId, strAvatarHex)) {
            bitmapDownload = null;
        } else {
            try {
                bitmapDownload = download(steamSession, strAvatarHex);
            } catch (IOException e) {
                Log.w("GDroid", "Steam avatar not downloaded: " + e.getClass().getSimpleName());
                bitmapDownload = null;
            }
        }
        PlayerProfile.saveSteam(context, steamInfoOwnProfile, strAvatarHex, bitmapDownload);
    }

    public static void afterSignIn(Context context, SteamSession steamSession, String str, boolean z) {
        if (!z) {
            try {
                PlayerProfile.Snapshot snapshotCompute = PlayerProfile.compute(context);
                if (snapshotCompute.linked && System.currentTimeMillis() - snapshotCompute.steamFetched < STALE_MS) {
                    return;
                }
            } catch (Exception e) {
                Log.w("GDroid", "Steam profile not read: " + e.getClass().getSimpleName());
                return;
            }
        }
        if (running.compareAndSet(false, true)) {
            try {
                capture(context, steamSession, str);
            } finally {
                running.set(false);
            }
        }
    }

    public static void refresh(Context context) throws Exception {
        AtomicBoolean atomicBoolean = running;
        if (!atomicBoolean.compareAndSet(false, true)) {
            throw new IOException("Already updating from Steam.");
        }
        try {
            PlayerProfile.prefs(context).edit().putLong("steam_attempt", System.currentTimeMillis()).commit();
            if (SteamDownloadService.active()) {
                throw new IOException("Steam is busy with a sign-in or download. Try again when it finishes.");
            }
            SteamRuntime.prepare(context);
            SteamCredentialStore steamCredentialStore = new SteamCredentialStore(context);
            String strUsername = steamCredentialStore.username();
            String str = strUsername.isEmpty() ? null : steamCredentialStore.token(strUsername);
            if (str == null || str.isEmpty()) {
                throw new IOException("No Steam sign-in is saved on this device.");
            }
            SteamSession steamSession = new SteamSession();
            try {
                steamSession.login(strUsername, "", str, true, null, new SteamSession.Status() { // from class: com.gmodvr.flat.SteamProfileSync$$ExternalSyntheticLambda0
                    @Override // com.gmodvr.flat.SteamSession.Status
                    public final void show(String str2) {
                        SteamProfileSync.lambda$refresh$0(str2);
                    }
                });
                capture(context, steamSession, strUsername);
                steamSession.close();
                atomicBoolean.set(false);
            } catch (Throwable th) {
                try {
                    steamSession.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            running.set(false);
            throw th3;
        }
    }

    private static Bitmap download(SteamSession steamSession, String str) throws IOException {
        Response responseExecute = steamSession.http.newCall(new Request.Builder().url("https://avatars.steamstatic.com/" + str + "_full.jpg").build()).execute();
        try {
            ResponseBody responseBodyBody = responseExecute.body();
            if (!responseExecute.isSuccessful() || responseBodyBody == null) {
                throw new IOException("HTTP " + responseExecute.code());
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            InputStream inputStreamByteStream = responseBodyBody.byteStream();
            try {
                Storage.copy(inputStreamByteStream, byteArrayOutputStream, 2097152L);
                if (inputStreamByteStream != null) {
                    inputStreamByteStream.close();
                }
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                Bitmap bitmapDecodeByteArray = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
                if (bitmapDecodeByteArray == null) {
                    throw new IOException("Unreadable avatar");
                }
                responseExecute.close();
                return bitmapDecodeByteArray;
            } catch (Throwable th) {
                if (inputStreamByteStream != null) {
                    try {
                        inputStreamByteStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Throwable th3) {
            if (responseExecute != null) {
                try {
                    responseExecute.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
    }
}
