package com.sourcevrport.platform;

import in.dragonbra.javasteam.enums.EAuthSessionResponse;
import in.dragonbra.javasteam.steam.handlers.steamauthticket.SteamAuthTicket;
import in.dragonbra.javasteam.steam.handlers.steamauthticket.TicketInfo;
import in.dragonbra.javasteam.steam.handlers.steamauthticket.callback.TicketAuthCompleteCallback;
import in.dragonbra.javasteam.util.compat.Consumer;
import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public final class GModSteamAuth {
    private static Job active;
    private static volatile GModServerDirectory.IdentityProvider identity;

    public static boolean ticketReportMatches(int i, int i2, long j, long j2, long j3) {
        if (i != i2) {
            return false;
        }
        return j2 == 0 || j == j2 || (j3 != 0 && j == j3);
    }

    private GModSteamAuth() {
    }

    public static void initialize(GModServerDirectory.IdentityProvider identityProvider) {
        identity = identityProvider;
    }

    public static synchronized void shutdown() {
        cancel();
        GModSteamSession.shutdown();
        identity = null;
    }

    public static synchronized void cancel() {
        Job job = active;
        active = null;
        if (job != null) {
            job.close();
        }
    }

    public static synchronized void request(String str, int i, long j, boolean z) {
        String str2 = str + ":" + i + ":" + Long.toUnsignedString(j) + ":" + z;
        Job job = active;
        if (job == null || !job.key.equals(str2)) {
            cancel();
            Job job2 = new Job(str2, str, i, j);
            active = job2;
            job2.worker.start();
        }
    }

    public static synchronized int state() {
        Job job;
        job = active;
        return job == null ? 0 : job.state;
    }

    public static synchronized String error() {
        Job job;
        try {
            job = active;
        } catch (Throwable th) {
            throw th;
        }
        return job == null ? "" : job.failure;
    }

    public static synchronized long steamID() {
        Job job;
        job = active;
        return job == null ? 0L : job.userID;
    }

    public static synchronized byte[] ticket() {
        Job job = active;
        if (job != null && job.state >= 2 && active.cookie != null) {
            return (byte[]) active.cookie.clone();
        }
        return null;
    }

    public static byte[] connectionCookie(long j, byte[] bArr) throws IOException {
        if (j == 0 || bArr == null || bArr.length == 0 || bArr.length > 2040) {
            throw new IOException("Steam returned an invalid game session ticket");
        }
        return ByteBuffer.allocate(bArr.length + 8).order(ByteOrder.LITTLE_ENDIAN).putLong(j).put(bArr).array();
    }

    public static String authFailureMessage(EAuthSessionResponse eAuthSessionResponse) {
        if (eAuthSessionResponse == EAuthSessionResponse.VACCheckTimedOut) {
            return "This server is VAC-secured. Valve Anti-Cheat cannot run on this device, so Steam could not complete the VAC check that VAC-secured servers require. Join a server that is not VAC-secured.";
        }
        if (eAuthSessionResponse == EAuthSessionResponse.LoggedInElseWhere) {
            return "Steam reports that this account's game session is in use elsewhere. Close the game on the other device and reconnect.";
        }
        if (eAuthSessionResponse == EAuthSessionResponse.VACBanned) {
            return "Steam reports a VAC ban on this account for Garry's Mod, so VAC-secured servers refuse it.";
        }
        if (eAuthSessionResponse == EAuthSessionResponse.NoLicenseOrExpired) {
            return "Steam reports that this account does not own Garry's Mod.";
        }
        return "Steam game-server authentication failed: " + eAuthSessionResponse;
    }

    public static final class Job implements GModSteamSession.Listener {
        final String address;
        volatile boolean closed;
        volatile byte[] cookie;
        final String key;
        final int port;
        final long serverID;
        volatile GModSteamSession session;
        volatile TicketInfo ticket;
        volatile long userID;
        final Thread worker;
        final ArrayList<Closeable> subscriptions = new ArrayList<>();
        volatile int state = 1;
        volatile String failure = "";

        public Job(String str, String str2, int i, long j) {
            this.key = str;
            this.address = str2;
            this.port = i;
            this.serverID = j;
            Thread thread = new Thread(new Runnable() { // from class: com.sourcevrport.platform.GModSteamAuth$Job$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.prepare();
                }
            }, "GMod Steam authentication");
            this.worker = thread;
            thread.setDaemon(true);
        }

        @Override // com.sourcevrport.platform.GModSteamSession.Listener
        public void lost(String str) {
            if (this.closed) {
                return;
            }
            fail(str);
        }

        public void onTicketAuth(TicketAuthCompleteCallback ticketAuthCompleteCallback) {
            TicketInfo ticketInfo = this.ticket;
            if (this.closed || ticketInfo == null || !GModSteamAuth.ticketReportMatches(ticketAuthCompleteCallback.getTicketCRC(), (int) ticketInfo.getTicketCRC$javasteam(), ticketAuthCompleteCallback.getSteamID().convertToUInt64(), this.serverID, this.userID)) {
                return;
            }
            if (ticketAuthCompleteCallback.getAuthSessionResponse() == EAuthSessionResponse.OK) {
                this.state = 3;
            } else {
                fail(GModSteamAuth.authFailureMessage(ticketAuthCompleteCallback.getAuthSessionResponse()));
            }
        }

        public void prepare() {
            try {
                GModSteamSession gModSteamSessionAcquire = GModSteamSession.acquire(GModSteamAuth.identity);
                synchronized (this) {
                    try {
                        if (this.closed) {
                            gModSteamSessionAcquire.release();
                            return;
                        }
                        this.session = gModSteamSessionAcquire;
                        gModSteamSessionAcquire.addListener(this);
                        this.subscriptions.add(gModSteamSessionAcquire.callbacks.subscribe(TicketAuthCompleteCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModSteamAuth$Job$$ExternalSyntheticLambda1
                            @Override // in.dragonbra.javasteam.util.compat.Consumer
                            public final void accept(Object obj) {
                                this.f$0.onTicketAuth((TicketAuthCompleteCallback) obj);
                            }
                        }));
                        this.userID = gModSteamSessionAcquire.userID();
                        gModSteamSessionAcquire.advertise(this, this.address, this.port, this.serverID);
                        if (this.closed) {
                            return;
                        }
                        if (!gModSteamSessionAcquire.client.isConnected()) {
                            throw new IOException("Steam connection lost. Reconnect to the server.");
                        }
                        TicketInfo ticketInfo = ((SteamAuthTicket) gModSteamSessionAcquire.client.getHandler(SteamAuthTicket.class)).getAuthSessionTicket(4000).get(45L, TimeUnit.SECONDS);
                        synchronized (this) {
                            try {
                                if (this.closed) {
                                    ticketInfo.close();
                                    return;
                                }
                                this.ticket = ticketInfo;
                                this.cookie = GModSteamAuth.connectionCookie(this.userID, ticketInfo.getTicket());
                                this.state = 2;
                            } catch (Throwable th) {
                                throw th;
                            }
                        }
                    } catch (Throwable th2) {
                        throw th2;
                    }
                }
            } catch (Exception e) {
                if (this.closed) {
                    return;
                }
                fail(e instanceof IOException ? e.getMessage() : "Could not obtain a Steam game session ticket. Check that this account owns Garry's Mod and sign in again.");
                close();
            }
        }

        public void fail(String str) {
            this.failure = str;
            this.state = -1;
        }

        public synchronized void close() {
            try {
                if (this.closed) {
                    return;
                }
                this.closed = true;
                if (this.cookie != null) {
                    Arrays.fill(this.cookie, (byte) 0);
                    this.cookie = null;
                }
                if (this.ticket != null) {
                    try {
                        this.ticket.close();
                    } catch (Exception unused) {
                    }
                    this.ticket = null;
                }
                Iterator<Closeable> it = this.subscriptions.iterator();
                while (it.hasNext()) {
                    try {
                        it.next().close();
                    } catch (IOException unused2) {
                    }
                }
                GModSteamSession gModSteamSession = this.session;
                this.session = null;
                if (gModSteamSession != null) {
                    gModSteamSession.removeListener(this);
                    try {
                        gModSteamSession.clearAdvertisement(this);
                    } catch (Exception unused3) {
                    }
                    gModSteamSession.release();
                }
                Thread threadCurrentThread = Thread.currentThread();
                Thread thread = this.worker;
                if (threadCurrentThread != thread) {
                    thread.interrupt();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
