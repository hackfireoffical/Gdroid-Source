package com.gmodvr.flat;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import java.io.File;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class ImportService extends Service {
    private static final String CHANNEL = "content_import";
    private static final int NOTICE = 620;
    static final String RELOCATE = "relocate_game_files";
    static volatile boolean running;
    private volatile boolean cancelled;
    private int percent;
    private boolean relocating;
    private PowerManager.WakeLock wake;

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        ((NotificationManager) getSystemService(NotificationManager.class)).createNotificationChannel(new NotificationChannel(CHANNEL, "Game import", 2));
    }

    @Override // android.app.Service
    public int onStartCommand(final Intent intent, int i, int i2) {
        if (intent == null) {
            stopSelf();
            return 2;
        }
        if ("cancel".equals(intent.getAction())) {
            this.cancelled = true;
            return 2;
        }
        if (running) {
            return 2;
        }
        running = true;
        this.cancelled = false;
        this.percent = 0;
        this.relocating = RELOCATE.equals(intent.getAction());
        status("Checking core game files…", false);
        startForeground(NOTICE, notification(this.relocating ? "Preparing storage change…" : "Preparing game import…", 0));
        PowerManager.WakeLock wakeLockNewWakeLock = ((PowerManager) getSystemService(PowerManager.class)).newWakeLock(1, "GDroid:Import");
        this.wake = wakeLockNewWakeLock;
        wakeLockNewWakeLock.acquire(21600000L);
        final Uri data = intent.getData();
        final String stringExtra = intent.getStringExtra("profile");
        new Thread(new Runnable() { // from class: com.gmodvr.flat.ImportService$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onStartCommand$0(intent, data, stringExtra);
            }
        }, "GDroid-content-import").start();
        return 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onStartCommand$0(Intent intent, Uri uri, String str) {
        try {
            try {
                Storage.Lease leaseLock = Storage.lock(this);
                try {
                    if (this.relocating) {
                        relocate(intent.getBooleanExtra("private", false), intent.getBooleanExtra("copy", true));
                    } else {
                        if (uri == null) {
                            throw new IOException("No content folder was selected");
                        }
                        importContent(uri, intent.getBooleanExtra("copy", false), str != null ? GameContentProfile.forId(str) : GameContentProfile.DEFAULT);
                        status("Import complete. Game is ready.", false);
                    }
                    if (leaseLock != null) {
                        leaseLock.close();
                    }
                    running = false;
                    PowerManager.WakeLock wakeLock = this.wake;
                    if (wakeLock != null && wakeLock.isHeld()) {
                        this.wake.release();
                    }
                    stopForeground(1);
                    stopSelf();
                } catch (Throwable th) {
                    if (leaseLock != null) {
                        try {
                            leaseLock.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (Exception e) {
                status(e.getMessage() == null ? e.toString() : e.getMessage(), true);
                running = false;
                PowerManager.WakeLock wakeLock2 = this.wake;
                if (wakeLock2 != null && wakeLock2.isHeld()) {
                }
            }
        } catch (Throwable th3) {
            running = false;
            PowerManager.WakeLock wakeLock3 = this.wake;
            if (wakeLock3 != null && wakeLock3.isHeld()) {
                this.wake.release();
            }
            stopForeground(1);
            stopSelf();
            throw th3;
        }
    }

    public void onTimeout(int i, int i2) {
        this.cancelled = true;
        stopSelf();
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.cancelled = true;
        super.onDestroy();
    }

    private void checkCancel() throws IOException {
        if (this.cancelled) {
            throw new IOException(this.relocating ? "Storage change paused. Tap the storage setting to retry." : "Import paused. Select the same parent folder to resume.");
        }
    }

    private Notification notification(String str, int i) {
        return new Notification.Builder(this, CHANNEL).setSmallIcon(R.drawable.ic_stat_gdroid).setColor(getColor(R.color.notification_accent)).setContentTitle(this.relocating ? "Moving game files" : "Importing game files").setContentText(str).setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) LauncherActivity.class), 67108864)).setOngoing(true).setOnlyAlertOnce(true).setProgress(100, Math.max(0, i), i < 0).addAction(new Notification.Action.Builder((Icon) null, "Pause", PendingIntent.getService(this, 1, new Intent(this, (Class<?>) ImportService.class).setAction("cancel"), 67108864)).build()).build();
    }

    private void status(String str, boolean z) {
        getSharedPreferences("import", 0).edit().putString("status", str).putBoolean("error", z).putBoolean("relocating", this.relocating).putInt("progress", this.percent).apply();
    }

    private void progress(String str, int i) {
        this.percent = i;
        status(str, false);
        if (Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0) {
            ((NotificationManager) getSystemService(NotificationManager.class)).notify(NOTICE, notification(str, this.percent));
        }
    }

    private void importContent(Uri uri, boolean z, GameContentProfile gameContentProfile) throws IOException {
        String str;
        boolean zUsesPrivateContent = Storage.usesPrivateContent(this);
        if (!zUsesPrivateContent && !LocalFolder.hasAccess(this)) {
            throw new IOException("Allow file access, then select the game folder again.");
        }
        File fileImportDestination = Storage.importDestination(this, gameContentProfile);
        if (!zUsesPrivateContent) {
            LocalFolder.destination(this);
        }
        Storage.mkdir(fileImportDestination);
        boolean z2 = z | zUsesPrivateContent;
        boolean z3 = true;
        File fileResolve = null;
        if (!z2) {
            try {
                fileResolve = LocalFolder.resolve(this, uri);
            } catch (IOException unused) {
                z2 = true;
            }
        }
        if (CopyImporter.staging(fileImportDestination).exists()) {
            z2 = true;
        }
        if (!z2) {
            try {
                MoveImporter.move(fileResolve, fileImportDestination, gameContentProfile, new MoveImporter.Progress() { // from class: com.gmodvr.flat.ImportService$$ExternalSyntheticLambda0
                    @Override // com.gmodvr.flat.MoveImporter.Progress
                    public final void update(String str2, int i) throws IOException {
                        this.f$0.lambda$importContent$1(str2, i);
                    }
                });
            } catch (MoveImporter.MoveUnavailable unused2) {
            }
        }
        z3 = z2;
        if (z3) {
            new CopyImporter(new DocumentSource(getContentResolver(), uri), new MoveImporter.Progress() { // from class: com.gmodvr.flat.ImportService$$ExternalSyntheticLambda1
                @Override // com.gmodvr.flat.MoveImporter.Progress
                public final void update(String str2, int i) throws IOException {
                    this.f$0.lambda$importContent$2(str2, i);
                }
            }).copy(fileImportDestination);
        }
        if (!zUsesPrivateContent && !selectShared(gameContentProfile)) {
            throw new IOException("Files imported, but Android could not save the new location. Select the same source folder to finish.");
        }
        if (!Storage.ready(this, gameContentProfile)) {
            try {
                GameFolder.check(gameContentProfile, Storage.content(this, gameContentProfile));
                str = "";
            } catch (IOException e) {
                str = e.getMessage() + "\n";
            }
            throw new IOException("Import finished, but the game is still incomplete. " + str + "Select a folder that contains the full game.");
        }
        progress("Finishing · removing the previous app copy…", 95);
        if (!zUsesPrivateContent) {
            File file = new File(Storage.root(this), "content");
            if (new File(file, ".complete").isFile()) {
                Storage.delete(file);
            }
            File file2 = new File(Storage.root(this), "import.pending");
            if (new File(file2, ".origin").isFile()) {
                Storage.delete(file2);
            }
        }
        progress("Import complete. Game files are ready.", 100);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$importContent$1(String str, int i) throws IOException {
        if (i < 100) {
            checkCancel();
        }
        progress(str, (i * 90) / 100);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$importContent$2(String str, int i) throws IOException {
        if (i < 100) {
            checkCancel();
        }
        progress(str, i < 0 ? -1 : (i * 90) / 100);
    }

    private boolean selectShared(GameContentProfile gameContentProfile) {
        return getSharedPreferences("storage", 0).edit().putBoolean("shared_content", true).remove("custom_content").remove("custom_content_" + gameContentProfile.id).commit();
    }

    private static boolean defaultShared(File file) throws IOException {
        return LocalFolder.destination(GameContentProfile.DEFAULT).equals(file) && "srceng".equals(file.getName());
    }

    private static boolean legacyAppCopy(Context context, File file) throws IOException {
        return !Storage.usesSharedContent(context) && file.equals(new File(Storage.root(context), "content").getCanonicalFile());
    }

    public static boolean removesOriginal(Context context, File file) throws IOException {
        return Storage.customContent(context, GameContentProfile.DEFAULT.id) == null && (defaultShared(file) || legacyAppCopy(context, file));
    }

    private boolean selectCustom(GameContentProfile gameContentProfile, File file) {
        return getSharedPreferences("storage", 0).edit().putString("custom_content_" + gameContentProfile.id, file.getAbsolutePath()).commit();
    }

    private static void checkPausedImport(File file) throws IOException {
        if (CopyImporter.staging(file).exists() || new File(file, ".sourceandroid-move").exists()) {
            throw new IOException("Finish or discard the paused game import before changing storage.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void transferProgress(String str, int i) throws IOException {
        checkCancel();
        progress(str, i);
    }

    /* JADX WARN: Code restructure failed: missing block: B:65:0x010a, code lost:
    
        if (selectShared(r1) != false) goto L66;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void relocate(boolean z, boolean z2) throws IOException {
        boolean zDeactivatePrivate;
        File file;
        File file2;
        boolean z3;
        GameStorageTransfer.Origin origin;
        String str;
        synchronized (Storage.CONTENT_EDITS) {
            try {
                if (z == Storage.usesPrivateContent(this)) {
                    status("This game storage location is already selected.", false);
                    return;
                }
                if (SteamDownloadService.contentTransferBlocked(this)) {
                    throw new IOException("Finish or discard the current Steam download before changing storage.");
                }
                GameContentProfile gameContentProfile = GameContentProfile.DEFAULT;
                File filePrivateContent = Storage.privateContent(this);
                String str2 = "";
                boolean z4 = true;
                if (z) {
                    File fileSharedRoot = LocalFolder.hasAccess(this) ? Storage.sharedRoot() : null;
                    if (z2) {
                        File fileDestination = LocalFolder.destination(gameContentProfile);
                        File canonicalFile = Storage.content(this, gameContentProfile).getCanonicalFile();
                        checkPausedImport(canonicalFile);
                        if (!canonicalFile.equals(fileDestination)) {
                            checkPausedImport(fileDestination);
                        }
                        boolean zDefaultShared = defaultShared(canonicalFile);
                        boolean zLegacyAppCopy = legacyAppCopy(this, canonicalFile);
                        boolean z5 = Storage.customContent(this, gameContentProfile.id) != null;
                        if (z5 || (!zDefaultShared && !zLegacyAppCopy)) {
                            z4 = false;
                        }
                        if (z5) {
                            str = "custom";
                        } else if (zDefaultShared) {
                            str = "default";
                        } else {
                            str = zLegacyAppCopy ? "legacy" : "located";
                        }
                        file2 = canonicalFile;
                        origin = new GameStorageTransfer.Origin(canonicalFile, str, gameContentProfile.id);
                        z3 = z4;
                        file = file2;
                    } else {
                        file = null;
                        file2 = fileSharedRoot;
                        z3 = false;
                        origin = null;
                    }
                    GameStorageTransfer.cleanUp(filePrivateContent);
                    zDeactivatePrivate = GameStorageTransfer.activatePrivate(file, filePrivateContent, z3, origin, file2, new MoveImporter.Progress() { // from class: com.gmodvr.flat.ImportService$$ExternalSyntheticLambda3
                        @Override // com.gmodvr.flat.MoveImporter.Progress
                        public final void update(String str3, int i) throws IOException {
                            this.f$0.transferProgress(str3, i);
                        }
                    });
                } else {
                    if (!LocalFolder.hasAccess(this)) {
                        throw new IOException("Allow file access to move the game to shared storage.");
                    }
                    checkPausedImport(filePrivateContent);
                    GameStorageTransfer.Origin origin2 = GameStorageTransfer.origin(filePrivateContent);
                    File fileReturnRoot = GameStorageTransfer.returnRoot(filePrivateContent, null);
                    if (fileReturnRoot == null) {
                        z4 = false;
                    }
                    if (!z4) {
                        fileReturnRoot = LocalFolder.destination(this);
                        if (origin2 != null && origin2.returnsHere()) {
                            str2 = " " + origin2.root() + " was unavailable, so the game is in " + fileReturnRoot + ".";
                        }
                    }
                    if (new File(fileReturnRoot, ".sourceandroid-move").exists()) {
                        throw new IOException("An interrupted import needs its files in " + fileReturnRoot + ". Move that folder elsewhere before retrying.");
                    }
                    GameStorageTransfer.copyToShared(filePrivateContent, fileReturnRoot, new MoveImporter.Progress() { // from class: com.gmodvr.flat.ImportService$$ExternalSyntheticLambda3
                        @Override // com.gmodvr.flat.MoveImporter.Progress
                        public final void update(String str3, int i) throws IOException {
                            this.f$0.transferProgress(str3, i);
                        }
                    });
                    transferProgress("Switching to shared game storage…", 99);
                    if (z4 && origin2.custom()) {
                        if (selectCustom(gameContentProfile, fileReturnRoot)) {
                            zDeactivatePrivate = GameStorageTransfer.deactivatePrivate(filePrivateContent);
                            if (z4) {
                                str2 = " The game is back in " + fileReturnRoot + ".";
                            }
                        }
                        throw new IOException("Could not select shared game storage. Retry the move.");
                    }
                }
                this.percent = 100;
                StringBuilder sb = new StringBuilder();
                sb.append(z ? "Game storage is now private." : "Game storage is now shared.");
                sb.append(str2);
                sb.append(zDeactivatePrivate ? "" : " Some old files could not be removed.");
                status(sb.toString(), false);
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
