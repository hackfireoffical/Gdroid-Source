package com.gmodvr.flat;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import com.google.protobuf.DescriptorProtos;
import in.dragonbra.javasteam.steam.authentication.AuthPollResult;
import in.dragonbra.javasteam.steam.authentication.IAuthenticator;
import in.dragonbra.javasteam.steam.handlers.steamuser.LogOnDetails;
import in.dragonbra.javasteam.types.SteamID;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public final class SteamDownloadService extends Service {
    static final int ALREADY = -1;
    private static final String CHANNEL = "steam_downloads";
    private static final int NOTIFICATION = 4202;
    static final String PREFS = "steam_download_v1";
    static final String REVIEW_LATER = "A Workshop download is ready to review. Open the review screen to choose what to download.";
    private static final long REVIEW_WAIT_MINUTES = 15;
    static final String STAGING_DIR = ".steam-downloads";
    static final int STARTED = 0;
    private static volatile String accountMessage = "";
    private static Credentials credentials;
    private static volatile boolean discarding;
    private static volatile SteamDownloadService instance;
    private static volatile boolean starting;
    private boolean accountOnly;
    private volatile long completed;
    private volatile WorkshopQueue.Entry currentItem;
    private volatile CompletableFuture<String> guard;
    private volatile boolean installing;
    private volatile int itemCount;
    private volatile long itemDone;
    private volatile int itemIndex;
    private volatile boolean itemInstalling;
    private volatile long itemTotal;
    private long lastNotification;
    private WorkshopQueue lastRun;
    private volatile WorkshopQueue liveQueue;
    private volatile boolean pauseRequested;
    private volatile boolean reviewingRequired;
    private volatile CompletableFuture<Boolean> selection;
    private volatile SteamSession session;
    private String sessionMode;
    private volatile long total;
    private PowerManager.WakeLock wakeLock;
    private volatile Thread worker;
    private volatile String challenge = "";
    private volatile String message = "Starting Steam download…";

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    public static final class Credentials {
        String password;
        final boolean remember;
        String username;

        public Credentials(String str, String str2, boolean z) {
            this.username = str;
            this.password = str2;
            this.remember = z;
        }

        public boolean anonymous() {
            return this.username.isEmpty() && this.password.isEmpty();
        }
    }

    public static boolean anonymousWorkshop(GameContentProfile gameContentProfile, String str) {
        return gameContentProfile == GameContentProfile.GARRYSMOD && !str.isEmpty();
    }

    public static Credentials savedOrAnonymous(Context context) {
        try {
            LogOnDetails logOnDetailsSavedIdentity = SteamIdentityProvider.savedIdentity(context);
            if (logOnDetailsSavedIdentity != null) {
                logOnDetailsSavedIdentity.setAccessToken(null);
                return new Credentials(logOnDetailsSavedIdentity.getUsername(), "", true);
            }
        } catch (Exception unused) {
        }
        return new Credentials("", "", false);
    }

    public static File queueFile(Context context) {
        return new File(context.getApplicationContext().getFilesDir(), "workshop-queue.json");
    }

    public static WorkshopRequests requests(Context context) {
        return WorkshopRequests.at(new File(context.getApplicationContext().getFilesDir(), "workshop-requests.json"));
    }

    public static boolean unfinished(SharedPreferences sharedPreferences) {
        return (sharedPreferences.getString("token", "").isEmpty() || "complete".equals(sharedPreferences.getString("state", ""))) ? false : true;
    }

    public static boolean isCurrent(Context context, String str, String str2) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        return !sharedPreferencesPrefs.getString("token", "").isEmpty() && str.equals(sharedPreferencesPrefs.getString("profile", "")) && str2.equals(sharedPreferencesPrefs.getString("workshop", ""));
    }

    public static WorkshopQueue liveQueue() {
        SteamDownloadService steamDownloadService = instance;
        if (steamDownloadService == null) {
            return null;
        }
        return steamDownloadService.liveQueue;
    }

    public static WorkshopQueue savedQueue(Context context) {
        String string = prefs(context).getString("token", "");
        if (string.isEmpty() || prefs(context).getString("workshop", "").isEmpty()) {
            return null;
        }
        return WorkshopQueue.load(queueFile(context), string);
    }

    public static boolean hasQueue(Context context) {
        return (liveQueue() == null && (prefs(context).getString("token", "").isEmpty() || prefs(context).getString("workshop", "").isEmpty() || !queueFile(context).isFile())) ? false : true;
    }

    public static boolean awaitingSelection() {
        SteamDownloadService steamDownloadService = instance;
        return (steamDownloadService == null || steamDownloadService.selection == null || steamDownloadService.selection.isDone()) ? false : true;
    }

    public static boolean awaitingRequiredReview() {
        SteamDownloadService steamDownloadService = instance;
        return awaitingSelection() && steamDownloadService != null && steamDownloadService.reviewingRequired;
    }

    public static boolean choose(boolean z) {
        SteamDownloadService steamDownloadService = instance;
        CompletableFuture<Boolean> completableFuture = steamDownloadService == null ? null : steamDownloadService.selection;
        return completableFuture != null && completableFuture.complete(Boolean.valueOf(z));
    }

    public static long[] itemProgress() {
        SteamDownloadService steamDownloadService = instance;
        if (steamDownloadService == null || steamDownloadService.currentItem == null) {
            return null;
        }
        return new long[]{steamDownloadService.itemIndex, steamDownloadService.itemCount, steamDownloadService.itemDone, steamDownloadService.itemTotal};
    }

    public static WorkshopQueue.Entry currentItem() {
        SteamDownloadService steamDownloadService = instance;
        if (steamDownloadService == null) {
            return null;
        }
        return steamDownloadService.currentItem;
    }

    public static boolean packedAddons(Context context) {
        return WorkshopInstallSettings.packed(context.getFilesDir());
    }

    public static boolean setPackedAddons(Context context, boolean z) {
        try {
            WorkshopInstallSettings.setPacked(context.getFilesDir(), z);
            return true;
        } catch (IOException e) {
            Log.w("Workshop", "Could not save addon installation setting", e);
            return false;
        }
    }

    public static boolean askRequired(Context context) {
        return WorkshopInstallSettings.askRequired(context.getFilesDir());
    }

    public static boolean setAskRequired(Context context, boolean z) {
        try {
            WorkshopInstallSettings.setAskRequired(context.getFilesDir(), z);
            return true;
        } catch (IOException e) {
            Log.w("Workshop", "Could not save required items setting", e);
            return false;
        }
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, 0);
    }

    public static File staging(Context context, String str) throws IOException {
        if (!str.matches("[a-f0-9-]{36}")) {
            throw new IOException("Invalid saved download request");
        }
        return SteamFiles.inside(new File(Storage.steamStagingBase(context), STAGING_DIR), str);
    }

    public static boolean active() {
        return starting || instance != null;
    }

    public static boolean discarding() {
        return discarding;
    }

    public static boolean signingIn() {
        return instance != null && instance.accountOnly;
    }

    public static String signInMessage() {
        SteamDownloadService steamDownloadService = instance;
        return (steamDownloadService == null || !steamDownloadService.accountOnly) ? accountMessage : steamDownloadService.message;
    }

    public static void clearSignInMessage() {
        accountMessage = "";
    }

    public static synchronized void signIn(Context context, Credentials credentials2) throws Exception {
        try {
            if (active()) {
                throw new IOException("A Steam request is already running");
            }
            if (discarding()) {
                throw new IOException("The previous download is still being removed");
            }
            if (credentials2.username.isEmpty()) {
                throw new IOException("Enter your Steam account name");
            }
            if (!credentials2.remember) {
                throw new IOException("Enable Remember Steam sign-in on this device to join servers.");
            }
            if (credentials2.password.isEmpty() && new SteamCredentialStore(context).token(credentials2.username) == null) {
                throw new IOException("Enter your Steam password to sign in");
            }
            credentials = credentials2;
            starting = true;
            accountMessage = "Connecting to Steam…";
            try {
                context.startForegroundService(new Intent(context, (Class<?>) SteamDownloadService.class).setAction("sign_in"));
            } catch (RuntimeException e) {
                starting = false;
                credentials = null;
                accountMessage = "";
                throw e;
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    private static void removeAbandonedStaging(Context context, String str) {
        try {
            File[] fileArrListFiles = new File(Storage.steamStagingBase(context), STAGING_DIR).listFiles();
            if (fileArrListFiles == null) {
                return;
            }
            for (File file : fileArrListFiles) {
                if (!file.getName().equals(str)) {
                    try {
                        SteamFiles.deleteTree(file);
                    } catch (IOException unused) {
                    }
                }
            }
        } catch (IOException unused2) {
        }
    }

    public static void discard(Context context, final Consumer<String> consumer) {
        synchronized (SteamDownloadService.class) {
            if (!active() && !discarding) {
                discarding = true;
                final Context applicationContext = context.getApplicationContext();
                final String string = prefs(applicationContext).getString("token", "");
                new Thread(new Runnable() { // from class: com.gmodvr.flat.SteamDownloadService$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        SteamDownloadService.lambda$discard$1(string, applicationContext, consumer);
                    }
                }, "Steam staging cleanup").start();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$discard$1(String str, Context context, final Consumer consumer) {
        final String message;
        try {
            if (!str.isEmpty()) {
                File fileStaging = staging(context, str);
                SteamInstallBridge.abandon(context, SteamFiles.inside(fileStaging, "payload"));
                SteamFiles.deleteTree(fileStaging);
            }
            removeAbandonedStaging(context, "");
            WorkshopQueue.delete(queueFile(context));
            if (!prefs(context).edit().clear().commit()) {
                throw new IOException("Could not clear saved download request");
            }
            discarding = false;
            message = null;
        } catch (Throwable th) {
            try {
                message = th.getMessage() != null ? th.getMessage() : "Could not remove download staging.";
                discarding = false;
            } catch (Throwable th2) {
                discarding = false;
                throw th2;
            }
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.gmodvr.flat.SteamDownloadService$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                consumer.accept(message);
            }
        });
    }

    public static boolean activationPending(Context context) {
        return SteamInstallBridge.pending(context);
    }

    public static boolean contentTransferBlocked(Context context) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        return active() || discarding() || activationPending(context) || !(sharedPreferencesPrefs.getString("token", "").isEmpty() || "complete".equals(sharedPreferencesPrefs.getString("state", "")));
    }

    public static String challenge() {
        return instance == null ? "" : instance.challenge;
    }

    public static boolean canPause() {
        return (!active() || instance == null || instance.installing) ? false : true;
    }

    public static void submitCode(String str) {
        SteamDownloadService steamDownloadService = instance;
        if (steamDownloadService == null || steamDownloadService.guard == null || str.trim().isEmpty()) {
            return;
        }
        steamDownloadService.guard.complete(str.trim().toUpperCase(Locale.ROOT));
        steamDownloadService.challenge = "";
    }

    public static String status(Context context) {
        if (instance != null && active()) {
            return instance.message;
        }
        String string = prefs(context).getString("state", "idle");
        if (string.equals("running") || string.equals("installing")) {
            return "Download interrupted. Resume to continue.";
        }
        if (string.equals("review")) {
            return REVIEW_LATER;
        }
        String string2 = prefs(context).getString("message", "Sign in with the Steam account that owns the game.");
        int size = (string.equals("paused") || string.equals("error")) ? 0 : requests(context).size();
        if (size == 0) {
            return string2;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(string2);
        sb.append("\n");
        sb.append(size);
        sb.append(size == 1 ? " download is" : " downloads are");
        sb.append(" waiting. Select Start next to continue.");
        return sb.toString();
    }

    public static long completed(Context context) {
        return (!active() || instance == null) ? prefs(context).getLong("completed", 0L) : instance.completed;
    }

    public static long total(Context context) {
        return (!active() || instance == null) ? prefs(context).getLong("total", 0L) : instance.total;
    }

    public static synchronized void start(Context context, String str, String str2, String str3, Credentials credentials2, boolean z) throws Exception {
        start(context, str, str2, str3, credentials2, z, "", Collections.emptyList());
    }

    public static int startList(Context context, List<Long> list, String str, Collection<Long> collection, Credentials credentials2) throws Exception {
        return request(context, GameContentProfile.GARRYSMOD.id, SteamFiles.workshopList(list), "english", str, collection, credentials2);
    }

    public static synchronized int request(Context context, String str, String str2, String str3, String str4, Collection<Long> collection, Credentials credentials2) throws Exception {
        try {
            if (discarding) {
                throw new IOException("The previous download is still being removed");
            }
            if (signingIn()) {
                throw new IOException("Wait for the Steam sign-in to finish");
            }
            if (Storage.usesSharedContent(context) && !LocalFolder.hasAccess(context)) {
                throw new IOException("Grant storage access before downloading");
            }
            if (GameContentProfile.forId(str) == null) {
                throw new IOException("Unknown game profile");
            }
            String strWorkshopList = SteamFiles.workshopList(SteamFiles.workshopIds(str2));
            WorkshopRequests.Request request = new WorkshopRequests.Request(str, strWorkshopList, str3, str4, SteamFiles.workshopList(collection));
            SharedPreferences sharedPreferencesPrefs = prefs(context);
            WorkshopRequests workshopRequestsRequests = requests(context);
            int i = AnonymousClass3.$SwitchMap$com$gmodvr$flat$WorkshopRequests$Placement[WorkshopRequests.placement(active(), unfinished(sharedPreferencesPrefs), isCurrent(context, str, strWorkshopList), activationPending(context), workshopRequestsRequests.isEmpty()).ordinal()];
            if (i == 1) {
                return -1;
            }
            if (i == 2) {
                start(context, str, strWorkshopList, sharedPreferencesPrefs.getString("language", request.language), credentials2, true, "", Collections.emptyList(), false);
                return 0;
            }
            if (i == 3) {
                start(context, str, strWorkshopList, request.language, credentials2, false, request.title, collection, false);
                return 0;
            }
            if (i == 4) {
                int iAdd = workshopRequestsRequests.add(request);
                return iAdd != 0 ? iAdd : -1;
            }
            workshopRequestsRequests.add(request);
            startWaiting(context, credentials2);
            int iPosition = workshopRequestsRequests.position(str, strWorkshopList);
            return iPosition != 0 ? iPosition : 0;
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: renamed from: com.gmodvr.flat.SteamDownloadService$3, reason: invalid class name */
    public static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$gmodvr$flat$WorkshopRequests$Placement;

        static {
            int[] iArr = new int[WorkshopRequests.Placement.values().length];
            $SwitchMap$com$gmodvr$flat$WorkshopRequests$Placement = iArr;
            try {
                iArr[WorkshopRequests.Placement.ALREADY.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$gmodvr$flat$WorkshopRequests$Placement[WorkshopRequests.Placement.RESUME.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$gmodvr$flat$WorkshopRequests$Placement[WorkshopRequests.Placement.START.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$gmodvr$flat$WorkshopRequests$Placement[WorkshopRequests.Placement.WAIT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    public static synchronized void resume(Context context, Credentials credentials2) throws Exception {
        try {
            SharedPreferences sharedPreferencesPrefs = prefs(context);
            if (unfinished(sharedPreferencesPrefs) || requests(context).isEmpty()) {
                start(context, sharedPreferencesPrefs.getString("profile", ""), sharedPreferencesPrefs.getString("workshop", ""), sharedPreferencesPrefs.getString("language", "english"), credentials2, true, "", Collections.emptyList(), false);
            } else {
                startWaiting(context, credentials2);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    private static void startWaiting(Context context, Credentials credentials2) throws Exception {
        WorkshopRequests workshopRequestsRequests = requests(context);
        WorkshopRequests.Request requestPeek = workshopRequestsRequests.peek();
        if (requestPeek == null) {
            throw new IOException("There is no download to resume");
        }
        start(context, requestPeek.profile, requestPeek.workshop, requestPeek.language, credentials2, false, requestPeek.title, disabledIds(requestPeek.disabled), true);
        try {
            workshopRequestsRequests.remove(requestPeek.key);
        } catch (IOException e) {
            Log.w("Workshop", "Started request stays listed", e);
        }
    }

    private static List<Long> disabledIds(String str) {
        try {
            return str.isEmpty() ? Collections.emptyList() : SteamFiles.workshopIds(str);
        } catch (IllegalArgumentException unused) {
            return Collections.emptyList();
        }
    }

    private static void newJournal(Context context, String str, String str2, String str3, String str4, String str5, boolean z) throws IOException {
        WorkshopQueue.delete(queueFile(context));
        if (!prefs(context).edit().clear().putString("profile", str).putString("workshop", str2).putString("workshop_title", str4).putString("workshop_disabled", str5).putString("language", str3).putString("token", UUID.randomUUID().toString()).putBoolean("queued", z).putString("state", "paused").commit()) {
            throw new IOException("Could not save Steam download request");
        }
    }

    private static synchronized void start(Context context, String str, String str2, String str3, Credentials credentials2, boolean z, String str4, Collection<Long> collection) throws Exception {
        start(context, str, str2, str3, credentials2, z, str4, collection, false);
    }

    private static synchronized void start(Context context, String str, String str2, String str3, Credentials credentials2, boolean z, String str4, Collection<Long> collection, boolean z2) throws Exception {
        try {
            if (active()) {
                throw new IOException("A Steam download is already running");
            }
            if (discarding) {
                throw new IOException("The previous download is still being removed");
            }
            if (ImportService.running) {
                throw new IOException("Wait for the current game file operation to finish");
            }
            if (Storage.usesSharedContent(context) && !LocalFolder.hasAccess(context)) {
                throw new IOException("Grant storage access before downloading");
            }
            if (GameContentProfile.forId(str) == null) {
                throw new IOException("Unknown game profile");
            }
            if (!z && activationPending(context)) {
                throw new IOException("Resume the previous Steam activation first");
            }
            SharedPreferences sharedPreferencesPrefs = prefs(context);
            if (z && sharedPreferencesPrefs.getString("token", "").isEmpty()) {
                throw new IOException("There is no download to resume");
            }
            if (!z) {
                if (!str2.isEmpty()) {
                    SteamFiles.workshopIds(str2);
                }
                if (!sharedPreferencesPrefs.getString("token", "").isEmpty() && !"complete".equals(sharedPreferencesPrefs.getString("state", ""))) {
                    if (str.equals(sharedPreferencesPrefs.getString("profile", ""))) {
                        if (str2.equals(sharedPreferencesPrefs.getString("workshop", ""))) {
                            if (str3.equals(sharedPreferencesPrefs.getString("language", ""))) {
                            }
                        }
                        newJournal(context, str, str2, str3, str4, SteamFiles.workshopList(collection), z2);
                    }
                    newJournal(context, str, str2, str3, str4, SteamFiles.workshopList(collection), z2);
                }
                newJournal(context, str, str2, str3, str4, SteamFiles.workshopList(collection), z2);
            }
            credentials = credentials2;
            starting = true;
            accountMessage = "";
            try {
                context.startForegroundService(new Intent(context, (Class<?>) SteamDownloadService.class));
            } catch (RuntimeException e) {
                starting = false;
                credentials = null;
                throw e;
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public static void pause() {
        SteamDownloadService steamDownloadService = instance;
        if (steamDownloadService == null) {
            return;
        }
        synchronized (steamDownloadService) {
            try {
                if (steamDownloadService.installing) {
                    return;
                }
                steamDownloadService.pauseRequested = true;
                if (steamDownloadService.itemInstalling) {
                    return;
                }
                Thread thread = steamDownloadService.worker;
                if (thread != null) {
                    thread.interrupt();
                }
                if (steamDownloadService.guard != null) {
                    steamDownloadService.guard.cancel(true);
                }
                if (steamDownloadService.selection != null) {
                    steamDownloadService.selection.cancel(true);
                }
                SteamSession steamSession = steamDownloadService.session;
                if (steamSession != null) {
                    steamSession.http.dispatcher().cancelAll();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        instance = this;
        ((NotificationManager) getSystemService(NotificationManager.class)).createNotificationChannel(new NotificationChannel(CHANNEL, "Steam downloads", 2));
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        final Credentials credentials2;
        if (intent != null && "pause".equals(intent.getAction())) {
            if (this.worker == null) {
                stopSelf();
            } else {
                pause();
            }
            return 2;
        }
        startForeground(NOTIFICATION, notification());
        if (this.worker != null) {
            return 2;
        }
        synchronized (SteamDownloadService.class) {
            credentials2 = credentials;
            credentials = null;
        }
        if (credentials2 == null) {
            starting = false;
            stopForeground(1);
            stopSelf();
            return 2;
        }
        this.pauseRequested = false;
        boolean z = intent != null && "sign_in".equals(intent.getAction());
        this.accountOnly = z;
        if (z) {
            this.message = "Connecting to Steam…";
        }
        this.worker = new Thread(new Runnable() { // from class: com.gmodvr.flat.SteamDownloadService$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onStartCommand$2(credentials2);
            }
        }, this.accountOnly ? "Steam sign-in" : "Steam download");
        starting = false;
        this.worker.start();
        return 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onStartCommand$2(Credentials credentials2) {
        if (this.accountOnly) {
            runSignIn(credentials2);
        } else {
            runDownload(credentials2);
        }
    }

    private void authenticate(SteamSession steamSession, Credentials credentials2) throws Exception {
        SteamCredentialStore steamCredentialStore = new SteamCredentialStore(this);
        String str = credentials2.password.isEmpty() ? steamCredentialStore.token(credentials2.username) : null;
        if ((str == null || str.isEmpty()) && credentials2.password.isEmpty()) {
            throw new IOException("Enter your Steam password to sign in");
        }
        try {
            AuthPollResult authPollResultLogin = steamSession.login(credentials2.username, credentials2.password, str, credentials2.remember, new IAuthenticator() { // from class: com.gmodvr.flat.SteamDownloadService.1
                @Override // in.dragonbra.javasteam.steam.authentication.IAuthenticator
                public CompletableFuture<String> getDeviceCode(boolean z) {
                    return SteamDownloadService.this.code(z ? "Incorrect code. Enter a new Steam Guard code." : "Approve in the Steam mobile app, or enter its Steam Guard code here.");
                }

                @Override // in.dragonbra.javasteam.steam.authentication.IAuthenticator
                public CompletableFuture<String> getEmailCode(String str2, boolean z) {
                    return SteamDownloadService.this.code(z ? "Incorrect code. Enter the latest emailed Steam Guard code." : "Enter the Steam Guard code sent to your email.");
                }

                @Override // in.dragonbra.javasteam.steam.authentication.IAuthenticator
                public CompletableFuture<Boolean> acceptDeviceConfirmation() {
                    return CompletableFuture.completedFuture(Boolean.FALSE);
                }
            }, new SteamSession.Status() { // from class: com.gmodvr.flat.SteamDownloadService$$ExternalSyntheticLambda5
                @Override // com.gmodvr.flat.SteamSession.Status
                public final void show(String str2) {
                    this.f$0.lambda$authenticate$3(str2);
                }
            });
            credentials2.password = "";
            boolean z = credentials2.remember;
            if (z && authPollResultLogin != null) {
                steamCredentialStore.save(authPollResultLogin.getAccountName(), authPollResultLogin.getRefreshToken());
            } else if (!z) {
                steamCredentialStore.clear();
            }
            if (credentials2.remember) {
                String accountName = authPollResultLogin != null ? authPollResultLogin.getAccountName() : credentials2.username;
                SteamID steamID = steamSession.client.getSteamID();
                if (steamID != null) {
                    PlayerProfile.rememberSteamId(this, accountName, steamID.convertToUInt64());
                }
                if (this.accountOnly) {
                    update("Reading your Steam profile…", 0L, 0L);
                }
                SteamProfileSync.afterSignIn(this, steamSession, accountName, this.accountOnly);
            }
        } catch (Throwable th) {
            credentials2.password = "";
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$authenticate$3(String str) {
        update(str, 0L, 0L);
    }

    private void runSignIn(Credentials credentials2) {
        String message;
        try {
            try {
                PowerManager.WakeLock wakeLockNewWakeLock = ((PowerManager) getSystemService(PowerManager.class)).newWakeLock(1, "GDroid:SteamSignIn");
                this.wakeLock = wakeLockNewWakeLock;
                wakeLockNewWakeLock.acquire(300000L);
                SteamRuntime.prepare(this);
                SteamSession steamSession = new SteamSession();
                try {
                    this.session = steamSession;
                    authenticate(steamSession, credentials2);
                    steamSession.close();
                    accountMessage = "Steam sign-in saved. You can now join servers.";
                    credentials2.password = "";
                    this.challenge = "";
                    this.session = null;
                    PowerManager.WakeLock wakeLock = this.wakeLock;
                    if (wakeLock != null && wakeLock.isHeld()) {
                        this.wakeLock.release();
                    }
                } catch (Throwable th) {
                    try {
                        steamSession.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (Exception e) {
                if (this.pauseRequested) {
                    message = "Steam sign-in cancelled.";
                } else {
                    message = e instanceof IOException ? e.getMessage() : "Steam sign-in failed. Check your account and try again.";
                }
                accountMessage = message;
                credentials2.password = "";
                this.challenge = "";
                this.session = null;
                PowerManager.WakeLock wakeLock2 = this.wakeLock;
                if (wakeLock2 != null && wakeLock2.isHeld()) {
                }
            }
            stopForeground(1);
            stopSelf();
            instance = null;
        } catch (Throwable th3) {
            credentials2.password = "";
            this.challenge = "";
            this.session = null;
            PowerManager.WakeLock wakeLock3 = this.wakeLock;
            if (wakeLock3 != null && wakeLock3.isHeld()) {
                this.wakeLock.release();
            }
            stopForeground(1);
            stopSelf();
            instance = null;
            throw th3;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void runDownload(Credentials credentials2) {
        try {
            PowerManager.WakeLock wakeLockNewWakeLock = ((PowerManager) getSystemService(PowerManager.class)).newWakeLock(1, "GDroid:SteamDownload");
            this.wakeLock = wakeLockNewWakeLock;
            wakeLockNewWakeLock.setReferenceCounted(false);
            Storage.Lease leaseLock = Storage.lock(this);
            while (runRequest(credentials2)) {
                try {
                    credentials2.password = "";
                    Credentials next = next();
                    if (next == null) {
                        break;
                    } else {
                        credentials2 = next;
                    }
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
            }
            if (leaseLock != null) {
                leaseLock.close();
            }
            credentials2.password = "";
            closeSession();
            PowerManager.WakeLock wakeLock = this.wakeLock;
            if (wakeLock != null && wakeLock.isHeld()) {
            }
        } catch (Throwable th3) {
            try {
                stopped(th3);
                credentials2.password = "";
                closeSession();
                if (this.wakeLock != null) {
                }
            } finally {
                credentials2.password = "";
                closeSession();
                if (this.wakeLock != null && this.wakeLock.isHeld()) {
                    this.wakeLock.release();
                }
                this.selection = null;
                this.currentItem = null;
                this.liveQueue = null;
                stopForeground(1);
                stopSelf();
                instance = null;
            }
        }
    }

    private Credentials next() {
        WorkshopRequests workshopRequestsRequests;
        WorkshopRequests.Request requestPeek;
        if (this.pauseRequested || (requestPeek = (workshopRequestsRequests = requests(this)).peek()) == null) {
            return null;
        }
        try {
            newJournal(this, requestPeek.profile, requestPeek.workshop, requestPeek.language, requestPeek.title, requestPeek.disabled, true);
            try {
                workshopRequestsRequests.remove(requestPeek.key);
            } catch (IOException e) {
                Log.w("Workshop", "Started request stays listed", e);
            }
            return savedOrAnonymous(this);
        } catch (IOException e2) {
            persist("error", e2.getMessage());
            return null;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private boolean runRequest(Credentials credentials2) {
        String strWorkshop;
        String str;
        SharedPreferences sharedPreferencesPrefs = prefs(this);
        this.installing = false;
        this.itemInstalling = false;
        this.total = 0L;
        this.completed = 0L;
        this.lastRun = null;
        try {
            String string = sharedPreferencesPrefs.getString("profile", "");
            GameContentProfile gameContentProfileRequire = GameContentProfile.require(string);
            String string2 = sharedPreferencesPrefs.getString("token", "");
            if (!string2.matches("[a-f0-9-]{36}")) {
                throw new IOException("Invalid saved download request");
            }
            try {
                requests(this).removeSame(string, sharedPreferencesPrefs.getString("workshop", ""));
            } catch (IOException e) {
                Log.w("Workshop", "Saved request stays listed", e);
            }
            if (Storage.usesSharedContent(this) && !LocalFolder.hasAccess(this)) {
                throw new IOException("Grant storage access before downloading");
            }
            List<String> listEmptyList = Collections.emptyList();
            this.wakeLock.acquire(21600000L);
            File fileStaging = staging(this, string2);
            GameMedia.hide(fileStaging);
            File fileInside = SteamFiles.inside(fileStaging, "payload");
            if (SteamInstallBridge.pending(this)) {
                beginInstall("Recovering Steam installation…");
                SteamInstallBridge.install(this, fileInside, string, string2);
                strWorkshop = null;
            } else {
                removeAbandonedStaging(this, string2);
                persist("running", "Connecting to Steam…");
                SteamRuntime.prepare(this);
                String string3 = sharedPreferencesPrefs.getString("workshop", "");
                boolean z = credentials2.anonymous() && anonymousWorkshop(gameContentProfileRequire, string3);
                SteamSession steamSessionConnect = connect(credentials2, z);
                SteamDownloads steamDownloads = new SteamDownloads(steamSessionConnect, new SteamDownloads.Progress() { // from class: com.gmodvr.flat.SteamDownloadService$$ExternalSyntheticLambda1
                    @Override // com.gmodvr.flat.SteamDownloads.Progress
                    public final void update(String str2, long j, long j2) {
                        this.f$0.update(str2, j, j2);
                    }
                });
                if (string3.isEmpty()) {
                    listEmptyList = steamDownloads.game(gameContentProfileRequire, sharedPreferencesPrefs.getString("language", "english"), fileInside, (gameContentProfileRequire == GameContentProfile.GARRYSMOD || Storage.usesPrivateContent(this)) ? Storage.steamInstallRoot(this, gameContentProfileRequire) : Storage.sharedCommonRoot());
                    beginInstall("Installing verified Steam content…");
                    SteamInstallBridge.install(this, fileInside, string, string2);
                    strWorkshop = null;
                } else {
                    strWorkshop = workshop(steamSessionConnect, gameContentProfileRequire, string2, SteamFiles.workshopIds(string3), fileStaging, z);
                    if (strWorkshop == null) {
                        boolean zIsEmpty = sharedPreferencesPrefs.getString("token", "").isEmpty();
                        credentials2.password = "";
                        this.selection = null;
                        this.currentItem = null;
                        this.liveQueue = null;
                        return zIsEmpty;
                    }
                }
            }
            if (strWorkshop == null) {
                StringBuilder sb = new StringBuilder();
                sb.append("Download installed. Return to the launcher to play, or open Mods to manage Workshop content.");
                if (listEmptyList.isEmpty()) {
                    str = "";
                } else {
                    str = " Kept existing: " + String.join(", ", listEmptyList) + ".";
                }
                sb.append(str);
                strWorkshop = sb.toString();
            }
            persist("complete", strWorkshop);
            if (queueing(sharedPreferencesPrefs)) {
                recordFinished(sharedPreferencesPrefs, gameContentProfileRequire, listEmptyList);
            }
            try {
                SteamFiles.deleteTree(fileStaging);
            } catch (IOException unused) {
            }
            credentials2.password = "";
            this.selection = null;
            this.currentItem = null;
            this.liveQueue = null;
            return true;
        } catch (Throwable th) {
            try {
                if (!this.pauseRequested && (th instanceof WorkshopCollection.Rejected) && queueing(sharedPreferencesPrefs)) {
                    setAside(sharedPreferencesPrefs, th.getMessage());
                    credentials2.password = "";
                    CompletableFuture<Boolean> completableFuture = null;
                    Object[] objArr = 0 == true ? 1 : 0;
                    Object[] objArr2 = 0 == true ? 1 : 0;
                    return true;
                }
                stopped(th);
                credentials2.password = "";
                CompletableFuture<Boolean> completableFuture2 = null;
                Object[] objArr3 = 0 == true ? 1 : 0;
                Object[] objArr4 = 0 == true ? 1 : 0;
                return false;
            } finally {
                CompletableFuture<Boolean> completableFuture3 = null;
                Object[] objArr5 = 0;
                Object[] objArr6 = 0;
                credentials2.password = "";
                this.selection = completableFuture3;
                this.currentItem = objArr6 == true ? 1 : 0;
                this.liveQueue = objArr5 == true ? 1 : 0;
            }
        }
    }

    private void stopped(Throwable th) {
        String message;
        boolean z = this.pauseRequested;
        Thread.interrupted();
        closeSession();
        if (z) {
            message = "Download paused. Select Resume to continue.";
        } else if (th instanceof CancellationException) {
            message = "Steam stopped responding or disconnected. Resume to retry.";
        } else {
            message = th.getMessage() != null ? th.getMessage() : "Download error";
        }
        persist(z ? "paused" : "error", message);
    }

    private boolean queueing(SharedPreferences sharedPreferences) {
        return sharedPreferences.getBoolean("queued", false) || !requests(this).isEmpty();
    }

    private void recordFinished(SharedPreferences sharedPreferences, GameContentProfile gameContentProfile, List<String> list) {
        WorkshopRequests.Finished finished;
        String string;
        String string2 = sharedPreferences.getString("language", "english");
        WorkshopQueue workshopQueue = this.lastRun;
        if (workshopQueue == null) {
            String str = gameContentProfile.displayName;
            StringBuilder sb = new StringBuilder();
            sb.append("Installed");
            sb.append(list.isEmpty() ? "" : "; kept existing " + String.join(", ", list));
            finished = new WorkshopRequests.Finished(str, sb.toString(), true, gameContentProfile.id, "", "", string2);
        } else {
            WorkshopQueue.Summary summary = workshopQueue.summary();
            ArrayList arrayList = new ArrayList();
            String str2 = "";
            for (WorkshopQueue.Entry entry : workshopQueue.failed()) {
                arrayList.add(Long.valueOf(entry.id));
                if (str2.isEmpty()) {
                    str2 = entry.error;
                }
            }
            StringBuilder sb2 = new StringBuilder();
            sb2.append(summary.done);
            sb2.append(" installed");
            sb2.append(summary.skipped > 0 ? ", " + summary.skipped + " already up to date" : "");
            if (summary.failed > 0) {
                StringBuilder sb3 = new StringBuilder();
                sb3.append(", ");
                sb3.append(summary.failed);
                sb3.append(" failed");
                sb3.append(str2.isEmpty() ? "" : ": " + str2);
                string = sb3.toString();
            } else {
                string = "";
            }
            sb2.append(string);
            finished = new WorkshopRequests.Finished(workshopQueue.name(), sb2.toString(), arrayList.isEmpty(), gameContentProfile.id, SteamFiles.workshopList(arrayList), sharedPreferences.getString("workshop_disabled", ""), string2);
        }
        try {
            requests(this).finished(finished);
        } catch (IOException e) {
            Log.w("Workshop", "Could not record a finished request", e);
        }
    }

    private void setAside(SharedPreferences sharedPreferences, String str) {
        String strName = new WorkshopRequests.Request(sharedPreferences.getString("profile", ""), sharedPreferences.getString("workshop", ""), "english", sharedPreferences.getString("workshop_title", ""), "").name();
        try {
            requests(this).finished(new WorkshopRequests.Finished(strName, str, false, sharedPreferences.getString("profile", ""), "", "", sharedPreferences.getString("language", "english")));
        } catch (IOException e) {
            Log.w("Workshop", "Could not record a refused request", e);
        }
        try {
            SteamFiles.deleteTree(staging(this, sharedPreferences.getString("token", "")));
        } catch (IOException unused) {
        }
        WorkshopQueue.delete(queueFile(this));
        this.message = strName + ": " + str;
        sharedPreferences.edit().clear().putString("state", "error").putString("message", this.message).commit();
    }

    private SteamSession connect(Credentials credentials2, boolean z) throws Exception {
        String str = z ? "" : credentials2.username;
        SteamSession steamSession = this.session;
        if (steamSession != null && str.equals(this.sessionMode)) {
            try {
                steamSession.check();
                return steamSession;
            } catch (Exception unused) {
                closeSession();
            }
        } else {
            closeSession();
        }
        SteamSession steamSession2 = new SteamSession();
        this.session = steamSession2;
        this.sessionMode = null;
        if (z) {
            update("Connecting to Steam…", 0L, 0L);
            steamSession2.anonymous();
        } else {
            authenticate(steamSession2, credentials2);
        }
        this.sessionMode = str;
        return steamSession2;
    }

    private void closeSession() {
        SteamSession steamSession = this.session;
        this.session = null;
        this.sessionMode = null;
        if (steamSession != null) {
            try {
                steamSession.close();
            } catch (RuntimeException unused) {
            }
        }
    }

    private String workshop(final SteamSession steamSession, final GameContentProfile gameContentProfile, String str, List<Long> list, final File file, final boolean z) throws Exception {
        File file2;
        boolean z2;
        String str2;
        String str3;
        String strWarning;
        String str4;
        File fileQueueFile = queueFile(this);
        long jLongValue = list.get(0).longValue();
        final HashSet hashSet = new HashSet();
        try {
            hashSet.addAll(SteamFiles.workshopIds(prefs(this).getString("workshop_disabled", "")));
        } catch (IllegalArgumentException unused) {
        }
        File fileContent = Storage.content(this, gameContentProfile);
        final File fileInside = SteamFiles.inside(fileContent, gameContentProfile.gameDir + "/custom");
        boolean z3 = gameContentProfile == GameContentProfile.GARRYSMOD;
        final long[] jArr = new long[2];
        final WorkshopQueue.ItemProgress itemProgress = new WorkshopQueue.ItemProgress();
        final SteamDownloads steamDownloadsKeepPacked = new SteamDownloads(steamSession, new SteamDownloads.Progress() { // from class: com.gmodvr.flat.SteamDownloadService$$ExternalSyntheticLambda2
            @Override // com.gmodvr.flat.SteamDownloads.Progress
            public final void update(String str5, long j, long j2) {
                this.f$0.lambda$workshop$4(itemProgress, jArr, str5, j, j2);
            }
        }).keepPacked(packedAddons(this));
        WorkshopQueue workshopQueueLoad = WorkshopQueue.load(fileQueueFile, str);
        if (workshopQueueLoad == null) {
            file2 = fileContent;
            z2 = true;
            update("Reading Workshop details…", 0L, 0L);
            WorkshopCollection.Progress progress = new WorkshopCollection.Progress() { // from class: com.gmodvr.flat.SteamDownloadService$$ExternalSyntheticLambda3
                @Override // com.gmodvr.flat.WorkshopCollection.Progress
                public final void resolved(int i) {
                    this.f$0.lambda$workshop$5(i);
                }
            };
            if (list.size() == 1) {
                workshopQueueLoad = steamDownloadsKeepPacked.resolve(gameContentProfile, jLongValue, str, progress);
            } else {
                String string = prefs(this).getString("workshop_title", "");
                if (string.trim().isEmpty()) {
                    string = list.size() + " Workshop items";
                }
                workshopQueueLoad = steamDownloadsKeepPacked.resolveList(gameContentProfile, list, str, string, progress);
            }
            workshopQueueLoad.annotate(z3 ? GmodAddons.installed(file2) : SteamWorkshopInstall.installed(fileInside));
            WorkshopQueue.Mode mode = WorkshopQueue.Mode.MISSING;
            workshopQueueLoad.select(mode);
            WorkshopQueue.Summary summary = workshopQueueLoad.summary();
            if (summary.addons == 0 && summary.linkedAddons > 0) {
                workshopQueueLoad.setIncludeLinked(true);
                workshopQueueLoad.select(mode);
            }
            if (!workshopQueueLoad.collection) {
                workshopQueueLoad.prepareSingle(askRequired(this));
            }
            workshopQueueLoad.save(fileQueueFile);
        } else {
            file2 = fileContent;
            z2 = true;
        }
        WorkshopQueue workshopQueueLoad2 = workshopQueueLoad;
        this.liveQueue = workshopQueueLoad2;
        WorkshopQueue.Phase phase = workshopQueueLoad2.phase;
        WorkshopQueue.Phase phase2 = WorkshopQueue.Phase.REVIEW;
        if (phase == phase2) {
            if (workshopQueueLoad2.collection) {
                str4 = "Review " + workshopQueueLoad2.name() + " and choose what to download.";
            } else {
                str4 = "Choose which required items of " + workshopQueueLoad2.name() + " to download.";
            }
            String str5 = str4;
            persist("review", str5);
            update(str5, 0L, 0L);
            this.liveQueue = null;
            CompletableFuture<Boolean> completableFuture = new CompletableFuture<>();
            this.reviewingRequired = workshopQueueLoad2.collection ^ z2;
            this.selection = completableFuture;
            try {
                try {
                    Boolean bool = completableFuture.get(REVIEW_WAIT_MINUTES, TimeUnit.MINUTES);
                    this.selection = null;
                    this.reviewingRequired = false;
                    if (!bool.booleanValue()) {
                        WorkshopQueue.delete(fileQueueFile);
                        try {
                            SteamFiles.deleteTree(file);
                        } catch (IOException unused2) {
                        }
                        prefs(this).edit().clear().commit();
                        this.message = "Workshop download cancelled.";
                        return null;
                    }
                    workshopQueueLoad2 = WorkshopQueue.load(fileQueueFile, str);
                    if (workshopQueueLoad2 == null || workshopQueueLoad2.phase == phase2) {
                        throw new IOException("The Workshop selection was not saved. Open the review screen again.");
                    }
                    this.liveQueue = workshopQueueLoad2;
                } catch (CancellationException unused3) {
                    throw new InterruptedException();
                } catch (TimeoutException unused4) {
                    persist("review", REVIEW_LATER);
                    this.selection = null;
                    this.reviewingRequired = false;
                    return null;
                }
            } catch (Throwable th) {
                this.selection = null;
                this.reviewingRequired = false;
                throw th;
            }
        }
        final WorkshopQueue workshopQueue = workshopQueueLoad2;
        persist("running", "Downloading " + workshopQueue.name() + "…");
        final int iAppId = SteamCatalog.appId(gameContentProfile);
        final boolean z4 = z3;
        final File file3 = file2;
        workshopQueue.run(fileQueueFile, new WorkshopQueue.Steps() { // from class: com.gmodvr.flat.SteamDownloadService.2
            @Override // com.gmodvr.flat.WorkshopQueue.Steps
            public void check() throws Exception {
                if (SteamDownloadService.this.pauseRequested) {
                    throw new InterruptedException();
                }
                steamSession.check();
            }

            @Override // com.gmodvr.flat.WorkshopQueue.Steps
            public Map<Long, long[]> installed() {
                return z4 ? GmodAddons.installed(file3) : SteamWorkshopInstall.installed(fileInside);
            }

            @Override // com.gmodvr.flat.WorkshopQueue.Steps
            public long usableSpace() {
                long usableSpace = file3.getUsableSpace();
                return (file.getParentFile() == null || !file.getParentFile().exists()) ? usableSpace : Math.min(usableSpace, file.getParentFile().getUsableSpace());
            }

            @Override // com.gmodvr.flat.WorkshopQueue.Steps
            public void starting(WorkshopQueue.Entry entry, int i, int i2) {
                long[] jArrProgressBytes = workshopQueue.progressBytes();
                long[] jArr2 = jArr;
                jArr2[0] = jArrProgressBytes[0];
                jArr2[1] = jArrProgressBytes[1];
                itemProgress.start(entry.size);
                SteamDownloadService.this.itemIndex = i;
                SteamDownloadService.this.itemCount = i2;
                SteamDownloadService.this.itemDone = 0L;
                SteamDownloadService.this.itemTotal = entry.size;
                SteamDownloadService.this.currentItem = entry;
                SteamDownloadService steamDownloadService = SteamDownloadService.this;
                String str6 = "Workshop " + i + "/" + i2 + ": " + entry.name();
                long[] jArr3 = jArr;
                steamDownloadService.update(str6, jArr3[0], jArr3[1]);
            }

            @Override // com.gmodvr.flat.WorkshopQueue.Steps
            public void install(WorkshopQueue.Entry entry) throws Exception {
                try {
                    SteamDownloads.WorkshopItem workshopItemItem = steamDownloadsKeepPacked.item(gameContentProfile, steamSession.workshop(iAppId, entry.id), file, workshopQueue.collectionsJson(entry));
                    synchronized (SteamDownloadService.this) {
                        if (SteamDownloadService.this.pauseRequested) {
                            throw new InterruptedException();
                        }
                        SteamDownloadService.this.itemInstalling = true;
                    }
                    try {
                        if (z4) {
                            GmodAddons.install(file3, workshopItemItem, null, hashSet.contains(Long.valueOf(entry.id)));
                        } else {
                            SteamWorkshopInstall.install(fileInside, workshopItemItem);
                        }
                    } finally {
                        SteamDownloadService.this.itemInstalling = false;
                    }
                } catch (IOException e) {
                    if (z && e.getMessage() != null && e.getMessage().contains("denied")) {
                        throw new IOException("Needs a signed-in Steam account: sign in on the Steam screen, then retry failed items");
                    }
                    throw e;
                }
            }

            @Override // com.gmodvr.flat.WorkshopQueue.Steps
            public void keep(WorkshopQueue.Entry entry) throws Exception {
                if (z4) {
                    GmodAddons.addCollections(file3, Long.toUnsignedString(entry.id), workshopQueue.collectionsJson(entry));
                }
            }

            @Override // com.gmodvr.flat.WorkshopQueue.Steps
            public void cleanup(WorkshopQueue.Entry entry) {
                try {
                    SteamFiles.deleteTree(SteamFiles.inside(file, Long.toUnsignedString(entry.id)));
                } catch (IOException unused5) {
                }
            }
        });
        this.currentItem = null;
        this.lastRun = workshopQueue;
        WorkshopQueue.Summary summary2 = workshopQueue.summary();
        String str6 = queueing(prefs(this)) ? "see Finished on the Steam screen to retry" : "open the collection screen to see why and retry";
        StringBuilder sb = new StringBuilder();
        sb.append("Workshop: ");
        sb.append(summary2.done);
        sb.append(" installed");
        if (summary2.skipped > 0) {
            str2 = ", " + summary2.skipped + " already up to date";
        } else {
            str2 = "";
        }
        sb.append(str2);
        if (summary2.failed > 0) {
            str3 = ", " + summary2.failed + " failed (" + str6 + ")";
        } else {
            str3 = "";
        }
        sb.append(str3);
        sb.append(".");
        String string2 = sb.toString();
        if (!z3) {
            strWarning = "";
        } else {
            strWarning = WorkshopDependencies.warning(workshopQueue, file2, Storage.user(this, gameContentProfile));
        }
        if (strWarning.isEmpty()) {
            return string2 + " Return to the launcher to play, or open Mods to manage addons.";
        }
        return string2 + "\n" + strWarning;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$workshop$4(WorkshopQueue.ItemProgress itemProgress, long[] jArr, String str, long j, long j2) {
        WorkshopQueue.Entry entry = this.currentItem;
        long jUpdate = itemProgress.update(j, j2);
        this.itemDone = itemProgress.done;
        this.itemTotal = itemProgress.total;
        if (entry != null) {
            str = "Workshop " + this.itemIndex + "/" + this.itemCount + ": " + str;
        }
        update(str, jArr[0] + jUpdate, jArr[1]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$workshop$5(int i) {
        update("Reading Workshop collection: " + i + " items…", 0L, 0L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public CompletableFuture<String> code(String str) {
        this.challenge = str;
        this.guard = new CompletableFuture<>();
        return this.guard;
    }

    private void beginInstall(String str) {
        this.installing = true;
        update(str, 0L, 0L);
        persist("installing", str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update(String str, long j, long j2) {
        this.message = str;
        this.completed = j;
        this.total = j2;
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (j2 <= 0 || j >= j2 || jElapsedRealtime - this.lastNotification >= 500) {
            this.lastNotification = jElapsedRealtime;
            NotificationManager notificationManager = (NotificationManager) getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.notify(NOTIFICATION, notification());
            }
        }
    }

    private void persist(String str, String str2) {
        prefs(this).edit().putString("state", str).putString("message", str2).putLong("completed", this.completed).putLong("total", this.total).apply();
    }

    private Notification notification() {
        PendingIntent service = PendingIntent.getService(this, 2, new Intent(this, (Class<?>) SteamDownloadService.class).setAction("pause"), 67108864);
        Notification.Builder ongoing = new Notification.Builder(this, CHANNEL).setSmallIcon(R.drawable.ic_stat_gdroid).setColor(getColor(R.color.notification_accent)).setContentTitle(this.accountOnly ? "Steam sign-in" : "Steam Download").setContentText(this.message).setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) (this.liveQueue != null || this.selection != null ? WorkshopQueueActivity.class : SteamDownloadActivity.class)), 201326592)).setOngoing(true);
        int size = this.accountOnly ? 0 : requests(this).size();
        if (size > 0) {
            ongoing.setSubText(size + " more waiting");
        }
        if (this.total > 0) {
            ongoing.setProgress(DescriptorProtos.Edition.EDITION_2023_VALUE, (int) Math.min(1000L, (this.completed * 1000) / this.total), false);
        } else {
            ongoing.setProgress(DescriptorProtos.Edition.EDITION_2023_VALUE, 0, true);
        }
        if (canPause()) {
            ongoing.addAction(new Notification.Action.Builder((Icon) null, this.accountOnly ? "Cancel sign-in" : "Pause", service).build());
        }
        return ongoing.build();
    }
}
