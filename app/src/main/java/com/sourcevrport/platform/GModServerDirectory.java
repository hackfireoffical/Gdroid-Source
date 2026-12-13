package com.sourcevrport.platform;

import com.google.protobuf.ByteString;
import com.google.protobuf.UnknownFieldSet;
import in.dragonbra.javasteam.base.PacketClientMsgProtobuf;
import in.dragonbra.javasteam.enums.EResult;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverGameservers;
import in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.SteamUnifiedMessages;
import in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.UnifiedService;
import in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.callback.ServiceMethodResponse;
import in.dragonbra.javasteam.steam.handlers.steamuser.LogOnDetails;
import in.dragonbra.javasteam.steam.handlers.steamuser.SteamUser;
import in.dragonbra.javasteam.steam.handlers.steamuser.callback.LoggedOnCallback;
import in.dragonbra.javasteam.steam.steamclient.SteamClient;
import in.dragonbra.javasteam.steam.steamclient.callbackmgr.CallbackManager;
import in.dragonbra.javasteam.steam.steamclient.callbacks.ConnectedCallback;
import in.dragonbra.javasteam.steam.steamclient.callbacks.DisconnectedCallback;
import in.dragonbra.javasteam.util.compat.Consumer;
import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
public final class GModServerDirectory {
    private static volatile IdentityProvider identity;
    private static final AtomicInteger NEXT = new AtomicInteger(1);
    private static final ConcurrentHashMap<Integer, Job> JOBS = new ConcurrentHashMap<>();

    public interface IdentityProvider {
        LogOnDetails savedIdentity() throws Exception;
    }

    private GModServerDirectory() {
    }

    public static void initialize(IdentityProvider identityProvider) {
        identity = identityProvider;
    }

    public static void shutdown() {
        identity = null;
        Iterator<Integer> it = JOBS.keySet().iterator();
        while (it.hasNext()) {
            cancel(it.next().intValue());
        }
    }

    public static int start() {
        ConcurrentHashMap<Integer, Job> concurrentHashMap = JOBS;
        if (concurrentHashMap.size() >= 8) {
            return 0;
        }
        int andIncrement = NEXT.getAndIncrement();
        Job job = new Job();
        concurrentHashMap.put(Integer.valueOf(andIncrement), job);
        job.worker.start();
        return andIncrement;
    }

    public static String[] poll(int i) {
        String strPoll;
        Job job = JOBS.get(Integer.valueOf(i));
        if (job == null) {
            return new String[]{"done"};
        }
        ArrayList arrayList = new ArrayList();
        while (arrayList.size() < 256 && (strPoll = job.events.poll()) != null) {
            arrayList.add(strPoll);
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static void cancel(int i) {
        Job jobRemove = JOBS.remove(Integer.valueOf(i));
        if (jobRemove != null) {
            jobRemove.close();
        }
    }

    public static SteammessagesClientserverGameservers.CMsgGMSClientServerQueryResponse response(SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.Builder builder) throws IOException {
        List<ByteString> lengthDelimitedList = builder.getUnknownFields().getField(1).getLengthDelimitedList();
        if (lengthDelimitedList.size() != 1) {
            throw new IOException("Steam returned an invalid directory reply");
        }
        return SteammessagesClientserverGameservers.CMsgGMSClientServerQueryResponse.parseFrom(lengthDelimitedList.get(0));
    }

    public static String address(SteammessagesClientserverGameservers.CMsgGMSClientServerQueryResponse.Server server, SteammessagesClientserverGameservers.CMsgGMSClientServerQueryResponse.Server server2) {
        SteammessagesClientserverGameservers.CMsgGMSClientServerQueryResponse.Server serverBuild = server2.toBuilder().mergeFrom(server).build();
        int v4 = serverBuild.hasServerIp() ? serverBuild.getServerIp().getV4() : serverBuild.getDeprecatedServerIp();
        int queryPort = serverBuild.getQueryPort();
        if (v4 == 0 || queryPort <= 0 || queryPort > 65535) {
            return null;
        }
        return ((v4 >>> 24) & 255) + "." + ((v4 >>> 16) & 255) + "." + ((v4 >>> 8) & 255) + "." + (v4 & 255) + ":" + queryPort;
    }

    public static final class DirectoryService extends UnifiedService {
        @Override // in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.UnifiedService
        public void handleNotificationMsg(String str, PacketClientMsgProtobuf packetClientMsgProtobuf) {
        }

        public DirectoryService(SteamUnifiedMessages steamUnifiedMessages) {
            super(steamUnifiedMessages);
        }

        @Override // in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.UnifiedService
        public String getServiceName() {
            return "GameServers";
        }

        @Override // in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.UnifiedService
        public void handleResponseMsg(String str, PacketClientMsgProtobuf packetClientMsgProtobuf) {
            if ("MasterServerQuery".equals(str)) {
                postResponseMsg(SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.class, packetClientMsgProtobuf);
            }
        }
    }

    public static final class Job {
        final SteamClient anonymousClient;
        final CallbackManager callbacks;
        volatile boolean closed;
        final CompletableFuture<Void> connected;
        final ConcurrentLinkedQueue<String> events;
        final CompletableFuture<EResult> loggedOn;
        final Thread pump;
        volatile GModSteamSession session;
        final ArrayList<Closeable> subscriptions;
        final Thread worker;

        /* JADX INFO: Access modifiers changed from: private */
        public static /* synthetic */ LogOnDetails lambda$query$4(LogOnDetails logOnDetails) throws Exception {
            return logOnDetails;
        }

        public Job() {
            SteamClient steamClient = new SteamClient();
            this.anonymousClient = steamClient;
            CallbackManager callbackManager = new CallbackManager(steamClient);
            this.callbacks = callbackManager;
            this.events = new ConcurrentLinkedQueue<>();
            ArrayList<Closeable> arrayList = new ArrayList<>();
            this.subscriptions = arrayList;
            this.connected = new CompletableFuture<>();
            this.loggedOn = new CompletableFuture<>();
            arrayList.add(callbackManager.subscribe(ConnectedCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModServerDirectory$Job$$ExternalSyntheticLambda1
                @Override // in.dragonbra.javasteam.util.compat.Consumer
                public final void accept(Object obj) {
                    this.f$0.lambda$new$0((ConnectedCallback) obj);
                }
            }));
            arrayList.add(callbackManager.subscribe(LoggedOnCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModServerDirectory$Job$$ExternalSyntheticLambda2
                @Override // in.dragonbra.javasteam.util.compat.Consumer
                public final void accept(Object obj) {
                    this.f$0.lambda$new$1((LoggedOnCallback) obj);
                }
            }));
            arrayList.add(callbackManager.subscribe(DisconnectedCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModServerDirectory$Job$$ExternalSyntheticLambda3
                @Override // in.dragonbra.javasteam.util.compat.Consumer
                public final void accept(Object obj) {
                    this.f$0.lambda$new$2((DisconnectedCallback) obj);
                }
            }));
            Thread thread = new Thread(new Runnable() { // from class: com.sourcevrport.platform.GModServerDirectory$Job$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$new$3();
                }
            }, "GMod server directory callbacks");
            this.pump = thread;
            Thread thread2 = new Thread(new Runnable() { // from class: com.sourcevrport.platform.GModServerDirectory$Job$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.query();
                }
            }, "GMod server directory");
            this.worker = thread2;
            thread.setDaemon(true);
            thread2.setDaemon(true);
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
        public /* synthetic */ void lambda$new$2(DisconnectedCallback disconnectedCallback) {
            IOException iOException = new IOException("Steam server directory disconnected");
            this.connected.completeExceptionally(iOException);
            this.loggedOn.completeExceptionally(iOException);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$new$3() {
            while (!this.closed) {
                try {
                    this.callbacks.runWaitCallbacks(250L);
                } catch (Exception unused) {
                    if (this.closed || Thread.currentThread().isInterrupted()) {
                        return;
                    }
                }
            }
        }

        /* JADX WARN: Code duplicated, block: B:40:0x00fa A[Catch: all -> 0x0055, Exception -> 0x015d, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:42:0x0102 A[Catch: all -> 0x0055, Exception -> 0x015d, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:44:0x0116 A[Catch: all -> 0x0055, Exception -> 0x015d, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:47:0x0129 A[Catch: all -> 0x0055, Exception -> 0x015d, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:50:0x0135 A[Catch: all -> 0x0055, Exception -> 0x015d, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:60:0x0168 A[Catch: all -> 0x0055, Exception -> 0x015d, TRY_LEAVE, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:62:0x017b A[Catch: all -> 0x0055, Exception -> 0x015d, TRY_ENTER, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:64:0x0183 A[Catch: all -> 0x0055, Exception -> 0x015d, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:66:0x019e A[Catch: all -> 0x0055, Exception -> 0x015d, TryCatch #1 {Exception -> 0x015d, blocks: (B:38:0x0080, B:40:0x00fa, B:42:0x0102, B:44:0x0116, B:45:0x0123, B:47:0x0129, B:50:0x0135, B:53:0x0140, B:55:0x0146, B:58:0x0162, B:60:0x0168, B:62:0x017b, B:63:0x0182, B:64:0x0183, B:65:0x019d, B:66:0x019e, B:67:0x01a5), top: B:85:0x0080 }] */
        /* JADX WARN: Code duplicated, block: B:88:0x0133 A[SYNTHETIC] */
        /* JADX WARN: Instruction removed from duplicated block: B:64:0x0183, please report this as an issue */
        public void query() {
            SteamClient steamClient;
            ServiceMethodResponse serviceMethodResponse;
            SteammessagesClientserverGameservers.CMsgGMSClientServerQueryResponse cMsgGMSClientServerQueryResponseResponse;
            HashSet hashSet;
            String strAddress;
            String str = "connecting";
            try {
                try {
                    if (!this.closed) {
                        IdentityProvider identityProvider = GModServerDirectory.identity;
                        final LogOnDetails logOnDetailsSavedIdentity = identityProvider == null ? null : identityProvider.savedIdentity();
                        if (logOnDetailsSavedIdentity == null) {
                            this.pump.start();
                            this.anonymousClient.connect();
                            CompletableFuture<Void> completableFuture = this.connected;
                            TimeUnit timeUnit = TimeUnit.SECONDS;
                            completableFuture.get(25L, timeUnit);
                            if (!this.closed) {
                                ((SteamUser) this.anonymousClient.getHandler(SteamUser.class)).logOnAnonymous();
                                if (this.loggedOn.get(25L, timeUnit) != EResult.OK) {
                                    throw new IOException("Sign in to Steam again in the launcher to browse Internet servers.");
                                }
                                steamClient = this.anonymousClient;
                                try {
                                    SteamUnifiedMessages steamUnifiedMessages = (SteamUnifiedMessages) steamClient.getHandler(SteamUnifiedMessages.class);
                                    steamUnifiedMessages.createService(DirectoryService.class);
                                    serviceMethodResponse = (ServiceMethodResponse) steamUnifiedMessages.sendMessage(SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.Builder.class, "GameServers.MasterServerQuery#1", SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.newBuilder().setAppId(4000).setUnknownFields(UnknownFieldSet.newBuilder().addField(2, UnknownFieldSet.Field.newBuilder().addLengthDelimited(SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.newBuilder().setAppId(4000).setFilterText("\\appid\\4000").setRegionCode(255).setMaxServers(20000).build().toByteString()).build()).build()).build()).toFuture().get(25L, TimeUnit.SECONDS);
                                    if (serviceMethodResponse.getResult() != EResult.AccessDenied) {
                                        throw new IOException("Sign in to Steam in the launcher and remember the session to browse Internet servers.");
                                    }
                                    if (serviceMethodResponse.getResult() == EResult.OK) {
                                        throw new IOException("Steam directory query failed: " + serviceMethodResponse.getResult());
                                    }
                                    cMsgGMSClientServerQueryResponseResponse = GModServerDirectory.response((SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.Builder) serviceMethodResponse.getBody());
                                    if (cMsgGMSClientServerQueryResponseResponse.getError().isEmpty()) {
                                        throw new IOException("Steam refused the directory query");
                                    }
                                    hashSet = new HashSet();
                                    for (SteammessagesClientserverGameservers.CMsgGMSClientServerQueryResponse.Server server : cMsgGMSClientServerQueryResponseResponse.getServersList()) {
                                        if (this.closed) {
                                            strAddress = GModServerDirectory.address(server, cMsgGMSClientServerQueryResponseResponse.getDefaultServerData());
                                            if (strAddress != null && hashSet.add(strAddress)) {
                                                this.events.add("address=" + strAddress);
                                            }
                                        }
                                    }
                                    if (hashSet.isEmpty()) {
                                        this.events.add("error=Steam returned no Garry's Mod servers");
                                    }
                                    this.events.add("done");
                                    close();
                                    return;
                                } catch (Exception e) {
                                    str = "sign-in";
                                    e = e;
                                    if (!this.closed) {
                                        System.err.println("GMod server directory failed while " + str + ": " + e);
                                        ConcurrentLinkedQueue<String> concurrentLinkedQueue = this.events;
                                        StringBuilder sb = new StringBuilder();
                                        sb.append("error=");
                                        sb.append(e instanceof IOException ? e.getMessage() : "Could not query the Steam server directory. Check the network and refresh.");
                                        concurrentLinkedQueue.add(sb.toString());
                                    }
                                }
                            }
                        } else {
                            try {
                                GModSteamSession gModSteamSessionAcquire = GModSteamSession.acquire(new IdentityProvider() { // from class: com.sourcevrport.platform.GModServerDirectory$Job$$ExternalSyntheticLambda0
                                    @Override // com.sourcevrport.platform.GModServerDirectory.IdentityProvider
                                    public final LogOnDetails savedIdentity() {
                                        return GModServerDirectory.Job.lambda$query$4(logOnDetailsSavedIdentity);
                                    }
                                });
                                synchronized (this) {
                                    try {
                                        if (!this.closed) {
                                            this.session = gModSteamSessionAcquire;
                                            steamClient = gModSteamSessionAcquire.client;
                                            SteamUnifiedMessages steamUnifiedMessages2 = (SteamUnifiedMessages) steamClient.getHandler(SteamUnifiedMessages.class);
                                            steamUnifiedMessages2.createService(DirectoryService.class);
                                            serviceMethodResponse = (ServiceMethodResponse) steamUnifiedMessages2.sendMessage(SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.Builder.class, "GameServers.MasterServerQuery#1", SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.newBuilder().setAppId(4000).setUnknownFields(UnknownFieldSet.newBuilder().addField(2, UnknownFieldSet.Field.newBuilder().addLengthDelimited(SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.newBuilder().setAppId(4000).setFilterText("\\appid\\4000").setRegionCode(255).setMaxServers(20000).build().toByteString()).build()).build()).build()).toFuture().get(25L, TimeUnit.SECONDS);
                                            if (serviceMethodResponse.getResult() != EResult.AccessDenied) {
                                                throw new IOException("Sign in to Steam in the launcher and remember the session to browse Internet servers.");
                                            }
                                            if (serviceMethodResponse.getResult() == EResult.OK) {
                                                throw new IOException("Steam directory query failed: " + serviceMethodResponse.getResult());
                                            }
                                            cMsgGMSClientServerQueryResponseResponse = GModServerDirectory.response((SteammessagesClientserverGameservers.CMsgClientGMSServerQuery.Builder) serviceMethodResponse.getBody());
                                            if (cMsgGMSClientServerQueryResponseResponse.getError().isEmpty()) {
                                                throw new IOException("Steam refused the directory query");
                                            }
                                            hashSet = new HashSet();
                                            while (r3.hasNext()) {
                                                if (this.closed) {
                                                    strAddress = GModServerDirectory.address(server, cMsgGMSClientServerQueryResponseResponse.getDefaultServerData());
                                                    if (strAddress != null) {
                                                        this.events.add("address=" + strAddress);
                                                    }
                                                }
                                            }
                                            if (hashSet.isEmpty()) {
                                                this.events.add("error=Steam returned no Garry's Mod servers");
                                            }
                                            this.events.add("done");
                                            close();
                                            return;
                                        }
                                        gModSteamSessionAcquire.release();
                                    } catch (Throwable th) {
                                        throw th;
                                    }
                                }
                            } catch (IOException unused) {
                                throw new IOException("Sign in to Steam again in the launcher to browse Internet servers.");
                            }
                        }
                    }
                    this.events.add("done");
                    close();
                } catch (Throwable th2) {
                    this.events.add("done");
                    close();
                    throw th2;
                }
            } catch (Exception e2) {
                e = e2;
            }
        }

        public synchronized void close() {
            try {
                if (this.closed) {
                    return;
                }
                this.closed = true;
                GModSteamSession gModSteamSession = this.session;
                this.session = null;
                if (gModSteamSession != null) {
                    gModSteamSession.release();
                }
                this.anonymousClient.disconnect();
                this.pump.interrupt();
                Thread threadCurrentThread = Thread.currentThread();
                Thread thread = this.worker;
                if (threadCurrentThread != thread) {
                    thread.interrupt();
                }
                Iterator<Closeable> it = this.subscriptions.iterator();
                while (it.hasNext()) {
                    try {
                        it.next().close();
                    } catch (IOException unused) {
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
