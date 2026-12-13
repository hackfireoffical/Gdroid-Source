package com.sourcevrport.platform;

import in.dragonbra.javasteam.enums.EOSType;
import in.dragonbra.javasteam.enums.EResult;
import in.dragonbra.javasteam.steam.cdn.Client;
import in.dragonbra.javasteam.steam.handlers.steamapps.GamePlayedInfo;
import in.dragonbra.javasteam.steam.handlers.steamapps.SteamApps;
import in.dragonbra.javasteam.steam.handlers.steamauthticket.SteamAuthTicket;
import in.dragonbra.javasteam.steam.handlers.steamuser.LogOnDetails;
import in.dragonbra.javasteam.steam.handlers.steamuser.SteamUser;
import in.dragonbra.javasteam.steam.handlers.steamuser.callback.LoggedOffCallback;
import in.dragonbra.javasteam.steam.handlers.steamuser.callback.LoggedOnCallback;
import in.dragonbra.javasteam.steam.handlers.steamuser.callback.PlayingSessionStateCallback;
import in.dragonbra.javasteam.steam.steamclient.SteamClient;
import in.dragonbra.javasteam.steam.steamclient.callbackmgr.CallbackManager;
import in.dragonbra.javasteam.steam.steamclient.callbacks.ConnectedCallback;
import in.dragonbra.javasteam.steam.steamclient.callbacks.DisconnectedCallback;
import in.dragonbra.javasteam.util.compat.Consumer;
import java.io.Closeable;
import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
final class GModSteamSession {
    static final int APP_ID = 4000;
    static final long IDLE_CLOSE_MS = 600000;
    static final long PLAYING_STATE_WAIT_MS = 1500;
    private static GModSteamSession current;
    private static Thread reaper;
    private Object advertiser;
    final CallbackManager callbacks;
    final SteamClient client;
    private volatile boolean closed;
    private final CompletableFuture<Void> connected;
    private final long createdAt;
    private long idleSince;
    private final CopyOnWriteArrayList<Listener> listeners;
    private final CompletableFuture<EResult> loggedOn;
    private volatile EOSType osType;
    private volatile boolean playingBlocked;
    private volatile boolean playingStateKnown;
    private final Thread pump;
    private final CompletableFuture<Void> ready;
    private final ArrayList<Closeable> subscriptions;
    private volatile long userID;
    private int users;
    private Client workshopCdn;

    public interface Listener {
        void lost(String str);
    }

    public static boolean shouldAdvertise(boolean z, boolean z2) {
        return (z && z2) ? false : true;
    }

    public static boolean shouldCloseIdle(int i, long j, long j2) {
        return i == 0 && j != 0 && j2 - j >= IDLE_CLOSE_MS;
    }

    private GModSteamSession() {
        SteamClient steamClient = new SteamClient();
        this.client = steamClient;
        CallbackManager callbackManager = new CallbackManager(steamClient);
        this.callbacks = callbackManager;
        ArrayList<Closeable> arrayList = new ArrayList<>();
        this.subscriptions = arrayList;
        this.listeners = new CopyOnWriteArrayList<>();
        this.connected = new CompletableFuture<>();
        this.loggedOn = new CompletableFuture<>();
        this.ready = new CompletableFuture<>();
        this.createdAt = System.currentTimeMillis();
        this.osType = EOSType.AndroidUnknown;
        if (steamClient.getHandler(SteamAuthTicket.class) == null) {
            steamClient.addHandler(new SteamAuthTicket());
        }
        arrayList.add(callbackManager.subscribe(ConnectedCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModSteamSession$$ExternalSyntheticLambda0
            @Override // in.dragonbra.javasteam.util.compat.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$0((ConnectedCallback) obj);
            }
        }));
        arrayList.add(callbackManager.subscribe(LoggedOnCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModSteamSession$$ExternalSyntheticLambda1
            @Override // in.dragonbra.javasteam.util.compat.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$1((LoggedOnCallback) obj);
            }
        }));
        arrayList.add(callbackManager.subscribe(PlayingSessionStateCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModSteamSession$$ExternalSyntheticLambda2
            @Override // in.dragonbra.javasteam.util.compat.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$2((PlayingSessionStateCallback) obj);
            }
        }));
        arrayList.add(callbackManager.subscribe(DisconnectedCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModSteamSession$$ExternalSyntheticLambda3
            @Override // in.dragonbra.javasteam.util.compat.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$3((DisconnectedCallback) obj);
            }
        }));
        arrayList.add(callbackManager.subscribe(LoggedOffCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModSteamSession$$ExternalSyntheticLambda4
            @Override // in.dragonbra.javasteam.util.compat.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$4((LoggedOffCallback) obj);
            }
        }));
        Thread thread = new Thread(new Runnable() { // from class: com.sourcevrport.platform.GModSteamSession$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$5();
            }
        }, "GMod Steam session callbacks");
        this.pump = thread;
        thread.setDaemon(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(ConnectedCallback connectedCallback) {
        this.connected.complete(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$1(LoggedOnCallback loggedOnCallback) {
        this.loggedOn.complete(loggedOnCallback.getResult());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$2(PlayingSessionStateCallback playingSessionStateCallback) {
        this.playingBlocked = playingSessionStateCallback.isPlayingBlocked();
        this.playingStateKnown = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$3(DisconnectedCallback disconnectedCallback) {
        lose("Steam connection lost. Reconnect to the server.");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$4(LoggedOffCallback loggedOffCallback) {
        lose(loggedOffMessage(loggedOffCallback.getResult()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$5() {
        while (!this.closed) {
            try {
                this.callbacks.runWaitCallbacks(250L);
            } catch (Exception unused) {
                if (this.closed || Thread.currentThread().isInterrupted()) {
                    return;
                }
                lose("Could not process Steam authentication. Reconnect to the server.");
                return;
            }
        }
    }

    public static GModSteamSession acquire(GModServerDirectory.IdentityProvider identityProvider) throws Exception {
        boolean z;
        GModSteamSession gModSteamSession;
        synchronized (GModSteamSession.class) {
            try {
                GModSteamSession gModSteamSession2 = current;
                z = gModSteamSession2 == null || gModSteamSession2.closed;
                if (z) {
                    current = new GModSteamSession();
                }
                gModSteamSession = current;
                gModSteamSession.users++;
                startReaper();
            } catch (Throwable th) {
                throw th;
            }
        }
        try {
            if (z) {
                gModSteamSession.logOn(identityProvider);
            } else {
                gModSteamSession.ready.get(80L, TimeUnit.SECONDS);
            }
            if (gModSteamSession.closed) {
                throw new IOException("Steam connection lost. Reconnect to the server.");
            }
            return gModSteamSession;
        } catch (ExecutionException e) {
            gModSteamSession.release();
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw ((Exception) cause);
            }
            throw e;
        } catch (Exception e2) {
            gModSteamSession.release();
            throw e2;
        }
    }

    private void logOn(GModServerDirectory.IdentityProvider identityProvider) throws Exception {
        try {
            if (identityProvider == null) {
                throw new IOException("Steam sign-in is unavailable in this game session. Restart the app.");
            }
            LogOnDetails logOnDetailsSavedIdentity = identityProvider.savedIdentity();
            if (logOnDetailsSavedIdentity == null) {
                throw new IOException("Sign in to Steam in the launcher and remember the session to join Steam servers.");
            }
            if (logOnDetailsSavedIdentity.getClientOSType() != null) {
                this.osType = logOnDetailsSavedIdentity.getClientOSType();
            }
            this.pump.start();
            this.client.connect();
            CompletableFuture<Void> completableFuture = this.connected;
            TimeUnit timeUnit = TimeUnit.SECONDS;
            completableFuture.get(30L, timeUnit);
            ((SteamUser) this.client.getHandler(SteamUser.class)).logOn(logOnDetailsSavedIdentity);
            EResult eResult = this.loggedOn.get(45L, timeUnit);
            logOnDetailsSavedIdentity.setAccessToken(null);
            if (eResult != EResult.OK) {
                throw new IOException("Steam sign-in failed: " + eResult + ". Sign in again in the launcher.");
            }
            this.userID = this.client.getSteamID().convertToUInt64();
            this.ready.complete(null);
        } catch (Exception e) {
            e = e;
            if (!(e instanceof IOException)) {
                e = new IOException("Could not sign in to Steam. Check the network and sign in again in the launcher.");
            }
            this.ready.completeExceptionally(e);
            close();
            throw e;
        }
    }

    public static GModSteamSession live() {
        GModSteamSession gModSteamSession;
        synchronized (GModSteamSession.class) {
            gModSteamSession = current;
        }
        GModSteamSession gModSteamSession2 = null;
        if (gModSteamSession == null || gModSteamSession.closed || !gModSteamSession.ready.isDone() || gModSteamSession.ready.isCompletedExceptionally()) {
            return null;
        }
        synchronized (gModSteamSession) {
            try {
                if (gModSteamSession.users > 0 && !gModSteamSession.closed) {
                    gModSteamSession2 = gModSteamSession;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return gModSteamSession2;
    }

    public long userID() {
        return this.userID;
    }

    public synchronized Client workshopCdn() throws IOException {
        try {
            if (this.closed) {
                throw new IOException("Steam connection lost.");
            }
            if (this.workshopCdn == null) {
                this.workshopCdn = new Client(this.client);
            }
        } catch (Throwable th) {
            throw th;
        }
        return this.workshopCdn;
    }

    public void addListener(Listener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(Listener listener) {
        this.listeners.remove(listener);
    }

    public boolean isClosed() {
        return this.closed;
    }

    public synchronized void release() {
        try {
            int i = this.users;
            if (i > 0) {
                this.users = i - 1;
            }
            if (this.users == 0) {
                this.idleSince = System.currentTimeMillis();
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public boolean advertise(Object obj, String str, int i, long j) {
        try {
            return advertise(obj, gamePlayed(str, i, j));
        } catch (IOException unused) {
            return false;
        }
    }

    public boolean advertiseP2P(Object obj) {
        try {
            try {
                try {
                    return advertise(obj, new GamePlayedInfo(0L, 4000L, 0, 0, false, new byte[0], "", null, 0, 0, 0, 0, "", "", 0, 0, "", 0, 0, 0L, 0, 0, InetAddress.getByAddress(new byte[4]), 0, 0, 0, 0, "", 0, "", 0, Collections.emptyList()));
                } catch (IOException unused) {
                    return false;
                }
            } catch (IOException unused2) {
            }
        } catch (IOException unused3) {
            return false;
        }
    }

    private boolean advertise(Object obj, GamePlayedInfo gamePlayedInfo) {
        if (this.closed) {
            return false;
        }
        long j = this.createdAt + PLAYING_STATE_WAIT_MS;
        long jCurrentTimeMillis = System.currentTimeMillis();
        while (true) {
            long j2 = j - jCurrentTimeMillis;
            if (this.playingStateKnown || j2 <= 0 || this.closed) {
                break;
            }
            try {
                Thread.sleep(Math.min(j2, 50L));
                j = this.createdAt + PLAYING_STATE_WAIT_MS;
                jCurrentTimeMillis = System.currentTimeMillis();
            } catch (InterruptedException unused) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        if (!shouldAdvertise(this.playingStateKnown, this.playingBlocked) || this.closed) {
            return false;
        }
        synchronized (this) {
            ((SteamApps) this.client.getHandler(SteamApps.class)).notifyGamesPlayed(Collections.singletonList(gamePlayedInfo), this.osType);
            this.advertiser = obj;
        }
        return true;
    }

    public synchronized void clearAdvertisement(Object obj) {
        Object obj2 = this.advertiser;
        if (obj2 != null && obj2 == obj) {
            this.advertiser = null;
            if (!this.closed) {
                ((SteamApps) this.client.getHandler(SteamApps.class)).notifyGamesPlayed(Collections.emptyList(), this.osType);
            }
        }
    }

    private void lose(String str) {
        if (this.closed) {
            return;
        }
        IOException iOException = new IOException(str);
        this.connected.completeExceptionally(iOException);
        this.loggedOn.completeExceptionally(iOException);
        Iterator<Listener> it = this.listeners.iterator();
        while (it.hasNext()) {
            it.next().lost(str);
        }
        close();
    }

    public void close() {
        synchronized (this) {
            try {
                if (this.closed) {
                    return;
                }
                this.closed = true;
                Client client = this.workshopCdn;
                this.workshopCdn = null;
                if (this.advertiser != null) {
                    this.advertiser = null;
                    try {
                        ((SteamApps) this.client.getHandler(SteamApps.class)).notifyGamesPlayed(Collections.emptyList(), this.osType);
                    } catch (Exception unused) {
                    }
                }
                try {
                    this.client.disconnect();
                } catch (Exception unused2) {
                }
                if (client != null) {
                    client.close();
                }
                this.pump.interrupt();
                Iterator<Closeable> it = this.subscriptions.iterator();
                while (it.hasNext()) {
                    try {
                        it.next().close();
                    } catch (IOException unused3) {
                    }
                }
                synchronized (GModSteamSession.class) {
                    try {
                        if (current == this) {
                            current = null;
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    public static void shutdown() {
        GModSteamSession gModSteamSession;
        synchronized (GModSteamSession.class) {
            gModSteamSession = current;
            current = null;
        }
        if (gModSteamSession != null) {
            gModSteamSession.close();
        }
    }

    private static void startReaper() {
        Thread thread = reaper;
        if (thread == null || !thread.isAlive()) {
            Thread thread2 = new Thread(new Runnable() { // from class: com.sourcevrport.platform.GModSteamSession$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    GModSteamSession.lambda$startReaper$6();
                }
            }, "GMod Steam session idle");
            reaper = thread2;
            thread2.setDaemon(true);
            reaper.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$startReaper$6() {
        GModSteamSession gModSteamSession;
        while (true) {
            try {
                Thread.sleep(30000L);
                synchronized (GModSteamSession.class) {
                    try {
                        GModSteamSession gModSteamSession2 = current;
                        if (gModSteamSession2 == null) {
                            reaper = null;
                            return;
                        }
                        synchronized (gModSteamSession2) {
                            try {
                                GModSteamSession gModSteamSession3 = current;
                                gModSteamSession = shouldCloseIdle(gModSteamSession3.users, gModSteamSession3.idleSince, System.currentTimeMillis()) ? current : null;
                            } catch (Throwable th) {
                                throw th;
                            }
                        }
                    } catch (Throwable th2) {
                        throw th2;
                    }
                }
                if (gModSteamSession != null) {
                    gModSteamSession.close();
                }
            } catch (InterruptedException unused) {
                return;
            }
        }
    }

    public static int ipv4(String str) throws IOException {
        String[] strArrSplit = str == null ? new String[0] : str.split("\\.", -1);
        if (strArrSplit.length != 4) {
            throw new IOException("Not an IPv4 address");
        }
        int i = 0;
        for (String str2 : strArrSplit) {
            try {
                int i2 = Integer.parseInt(str2);
                if (str2.isEmpty() || i2 < 0 || i2 > 255) {
                    throw new IOException("Not an IPv4 address");
                }
                i = (i << 8) | i2;
            } catch (NumberFormatException unused) {
                throw new IOException("Not an IPv4 address");
            }
        }
        return i;
    }

    public static GamePlayedInfo gamePlayed(String str, int i, long j) throws IOException {
        int iIpv4 = ipv4(str);
        if (i <= 0 || i > 65535) {
            throw new IOException("Invalid server port");
        }
        return new GamePlayedInfo(j, 4000L, iIpv4, i, false, new byte[0], "", null, 0, 0, 0, 0, "", "", 0, 0, "", 0, 0, 0L, 0, 0, InetAddress.getByAddress(new byte[]{(byte) (iIpv4 >>> 24), (byte) (iIpv4 >>> 16), (byte) (iIpv4 >>> 8), (byte) iIpv4}), 0, 0, 0, 0, "", 0, "", 0, Collections.emptyList());
    }

    public static String loggedOffMessage(EResult eResult) {
        if (eResult == EResult.LoggedInElsewhere) {
            return "Steam signed this device out because the account signed in elsewhere. Reconnect to the server.";
        }
        return "Steam signed out. Sign in again in the launcher.";
    }
}
