package com.sourcevrport.platform;

import in.dragonbra.javasteam.enums.EResult;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesPublishedfileSteamclient;
import in.dragonbra.javasteam.rpc.service.PublishedFile;
import in.dragonbra.javasteam.steam.cdn.Client;
import in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.SteamUnifiedMessages;
import in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.callback.ServiceMethodResponse;
import in.dragonbra.javasteam.steam.handlers.steamuser.LogOnDetails;
import in.dragonbra.javasteam.steam.steamclient.SteamClient;
import in.dragonbra.javasteam.types.SteamID;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class GModCreationWorkshop {
    private static final long ANONYMOUS_IDLE_MS = 60000;
    private static final int APP = 4000;
    private static final String CACHE = "cache/workshop";
    private static final long INDIVIDUAL_ACCOUNT = 76561197960265728L;
    private static final int ITEMS_READY_TO_USE = 18;
    private static final long MAX_ADDON_BYTES = 805306368;
    private static final long MAX_CREATION_BYTES = 67108864;
    private static final int MAX_JOBS = 8;
    private static final AtomicInteger OPENED;
    private static final ScheduledThreadPoolExecutor REAPER;
    static final int STEAM_PAGE = 50;
    private static volatile Backend backend;
    private static Shared shared;
    private static final AtomicInteger NEXT = new AtomicInteger();
    private static final ConcurrentHashMap<Integer, FutureTask<String>> JOBS = new ConcurrentHashMap<>();
    private static final ThreadPoolExecutor WORKERS = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS, new ArrayBlockingQueue(8), new ThreadFactory() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda2
        @Override // java.util.concurrent.ThreadFactory
        public final Thread newThread(Runnable runnable) {
            return GModCreationWorkshop.lambda$static$0(runnable);
        }
    });
    private static final Object ANONYMOUS = new Object();

    public interface Call<T> {
        T run(Connection connection) throws Exception;
    }

    public interface Connection extends AutoCloseable {
        @Override // java.lang.AutoCloseable
        void close();

        File prepareCreation(SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails, File file, long j) throws Exception;

        SteamClient steamClient();
    }

    @FunctionalInterface
    public interface ConnectionFactory {
        Connection open(SteamClient steamClient, Client client) throws Exception;
    }

    public interface PageSource {
        Page fetch(int i) throws Exception;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$start$1(int i) {
        if (i == Integer.MAX_VALUE) {
            return 1;
        }
        return 1 + i;
    }

    public static final class Backend {
        final ConnectionFactory connect;
        final File game;
        final GModServerDirectory.IdentityProvider identity;

        public Backend(File file, GModServerDirectory.IdentityProvider identityProvider, ConnectionFactory connectionFactory) {
            this.game = file;
            this.identity = identityProvider;
            this.connect = connectionFactory;
        }
    }

    static {
        ScheduledThreadPoolExecutor scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(1, new ThreadFactory() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda3
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                return GModCreationWorkshop.lambda$static$9(runnable);
            }
        });
        REAPER = scheduledThreadPoolExecutor;
        scheduledThreadPoolExecutor.setRemoveOnCancelPolicy(true);
        OPENED = new AtomicInteger();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Thread lambda$static$0(Runnable runnable) {
        Thread thread = new Thread(runnable, "GMod Workshop");
        thread.setDaemon(true);
        return thread;
    }

    private GModCreationWorkshop() {
    }

    public static synchronized void initialize(File file, GModServerDirectory.IdentityProvider identityProvider, ConnectionFactory connectionFactory) {
        backend = new Backend(file, identityProvider, connectionFactory);
    }

    public static synchronized void shutdown() {
        try {
            backend = null;
            Iterator<Integer> it = JOBS.keySet().iterator();
            while (it.hasNext()) {
                cancel(it.next().intValue());
            }
            closeAnonymous();
        } catch (Throwable th) {
            throw th;
        }
    }

    public static synchronized int start(final String str) {
        final Backend backend2 = backend;
        if (backend2 != null && backend2.game != null) {
            ConcurrentHashMap<Integer, FutureTask<String>> concurrentHashMap = JOBS;
            if (concurrentHashMap.size() < 8 && str != null && str.length() <= 16384) {
                int iUpdateAndGet = NEXT.updateAndGet(new IntUnaryOperator() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda6
                    @Override // java.util.function.IntUnaryOperator
                    public final int applyAsInt(int i) {
                        return GModCreationWorkshop.lambda$start$1(i);
                    }
                });
                FutureTask<String> futureTask = new FutureTask<>(new Callable() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda7
                    @Override // java.util.concurrent.Callable
                    public final Object call() {
                        return GModCreationWorkshop.lambda$start$2(backend2, str);
                    }
                });
                concurrentHashMap.put(Integer.valueOf(iUpdateAndGet), futureTask);
                try {
                    WORKERS.execute(futureTask);
                    return iUpdateAndGet;
                } catch (RejectedExecutionException unused) {
                    JOBS.remove(Integer.valueOf(iUpdateAndGet));
                    return 0;
                }
            }
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ String lambda$start$2(Backend backend2, String str) throws Exception {
        try {
            return run(backend2, new JSONObject(str)).toString();
        } catch (Exception e) {
            return failure(e instanceof IOException ? e.getMessage() : "Could not complete the Steam Workshop request.");
        }
    }

    public static String poll(int i) {
        ConcurrentHashMap<Integer, FutureTask<String>> concurrentHashMap = JOBS;
        FutureTask<String> futureTask = concurrentHashMap.get(Integer.valueOf(i));
        if (futureTask == null) {
            return failure("Workshop request expired.");
        }
        if (!futureTask.isDone()) {
            return null;
        }
        concurrentHashMap.remove(Integer.valueOf(i), futureTask);
        try {
            return futureTask.get();
        } catch (Exception unused) {
            return failure("Could not complete the Steam Workshop request.");
        }
    }

    public static void cancel(int i) {
        FutureTask<String> futureTaskRemove = JOBS.remove(Integer.valueOf(i));
        if (futureTaskRemove != null) {
            futureTaskRemove.cancel(true);
            WORKERS.remove(futureTaskRemove);
        }
    }

    private static String failure(String str) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"error\":");
        if (str == null) {
            str = "Steam Workshop request failed.";
        }
        sb.append(JSONObject.quote(str));
        sb.append("}");
        return sb.toString();
    }

    private static JSONObject run(Backend backend2, JSONObject jSONObject) throws Exception {
        String strOptString = jSONObject.optString("op");
        if ("list".equals(strOptString)) {
            return list(backend2, new ListQuery(jSONObject));
        }
        if ("ugc".equals(strOptString)) {
            return downloadUGC(backend2, itemID(jSONObject));
        }
        throw new IOException("Unknown Steam Workshop request.");
    }

    public static final class ListQuery {
        final int count;
        final int days;
        final int offset;
        final int queryType;
        final String search;
        final List<String> tags = new ArrayList();
        final long user;
        final int userList;

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code duplicated, block: B:59:0x0101  */
        public ListQuery(JSONObject jSONObject) {
            long unsignedLong;
            int i = 4;
            int i2 = 5;
            String strOptString = jSONObject.optString("type", "popular");
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("tags");
            if (jSONArrayOptJSONArray != null) {
                for (int i3 = 0; i3 < jSONArrayOptJSONArray.length() && this.tags.size() < 32; i3++) {
                    String strOptString2 = jSONArrayOptJSONArray.optString(i3, "");
                    if (!strOptString2.isEmpty() && strOptString2.length() <= 255) {
                        this.tags.add(strOptString2);
                    }
                }
            }
            this.offset = Math.max(0, jSONObject.optInt("offset", 0));
            this.count = Math.max(0, Math.min(jSONObject.optInt("count", 10), 50));
            int iMax = Math.max(0, Math.min(jSONObject.optInt("days", 0), 365));
            String strOptString3 = jSONObject.optString("user", "0");
            if (strOptString3.matches("[0-9]{1,20}")) {
                try {
                    unsignedLong = Long.parseUnsignedLong(strOptString3);
                } catch (NumberFormatException unused) {
                    unsignedLong = 0;
                }
            } else {
                unsignedLong = 0;
            }
            strOptString.hashCode();
            switch (strOptString) {
                case "latest":
                    i = 1;
                    i2 = 0;
                    break;
                case "friends":
                    i = 5;
                    i2 = 0;
                    break;
                case "popular":
                    if (iMax != 0) {
                        i2 = 0;
                        i = 10;
                        break;
                    } else {
                        i = 0;
                        i2 = 0;
                        break;
                    }
                    break;
                case "followed":
                    i2 = 8;
                    i = 7;
                    break;
                case "favorite":
                    unsignedLong = 1;
                    i = 0;
                    break;
                case "friend_favs":
                    i2 = 0;
                    break;
                case "trending":
                    i = 3;
                    i2 = 0;
                    break;
                default:
                    i = 0;
                    i2 = 0;
                    break;
            }
            this.queryType = i;
            this.userList = i2;
            this.user = unsignedLong;
            this.days = iMax == 0 ? 7 : iMax;
            String strTrim = jSONObject.optString("search", "").trim();
            this.search = strTrim.substring(0, Math.min(strTrim.length(), 256));
        }

        public boolean needsAccount() {
            int i;
            long j = this.user;
            return j == 1 || (j == 0 && ((i = this.queryType) == 4 || i == 5 || i == 7));
        }

        public boolean excludesServerContent() {
            int i = this.queryType;
            return i == 0 || i == 1 || i == 3;
        }

        public SteammessagesPublishedfileSteamclient.CPublishedFile_QueryFiles_Request allRequest(int i) {
            SteammessagesPublishedfileSteamclient.CPublishedFile_QueryFiles_Request.Builder idsOnly = SteammessagesPublishedfileSteamclient.CPublishedFile_QueryFiles_Request.newBuilder().setQueryType(this.queryType).setPage(i).setNumperpage(50).setCreatorAppid(GModCreationWorkshop.APP).setAppid(GModCreationWorkshop.APP).addAllRequiredtags(this.tags).setMatchAllTags(true).setFiletype(18).setDays(this.days).setIdsOnly(true);
            if (excludesServerContent()) {
                idsOnly.addExcludedtags("ServerContent");
            }
            if (!this.search.isEmpty()) {
                idsOnly.setSearchText(this.search);
            }
            return idsOnly.build();
        }

        public SteammessagesPublishedfileSteamclient.CPublishedFile_GetUserFiles_Request userRequest(long j, int i) throws IOException {
            String str;
            int i2 = this.userList;
            if (i2 == 0) {
                str = "myfiles";
            } else if (i2 == 5) {
                str = "myfavorites";
            } else {
                throw new IOException("This Steam Workshop list is unavailable.");
            }
            return SteammessagesPublishedfileSteamclient.CPublishedFile_GetUserFiles_Request.newBuilder().setSteamid(j).setAppid(GModCreationWorkshop.APP).setCreatorAppid(GModCreationWorkshop.APP).setType(str).setPage(i).setNumperpage(50).addAllRequiredtags(this.tags).setFiletype(18).setIdsOnly(true).build();
        }

        public long accountSteamID(long j) throws IOException {
            long j2 = this.user;
            if (j2 != 1) {
                return (SteamID.ACCOUNT_ID_MASK & j2) + GModCreationWorkshop.INDIVIDUAL_ACCOUNT;
            }
            if (j != 0) {
                return j;
            }
            throw new IOException("Sign in to Steam in the launcher to see your Workshop items.");
        }
    }

    public static final class Page {
        final List<String> ids;
        final long total;

        public Page(long j, List<String> list) {
            this.total = j;
            this.ids = list;
        }
    }

    public static JSONObject collect(ListQuery listQuery, PageSource pageSource) throws Exception {
        JSONArray jSONArray = new JSONArray();
        int i = listQuery.offset;
        int i2 = (i / 50) + 1;
        int i3 = i % 50;
        long j = 0;
        int i4 = 0;
        while (i4 < 3) {
            Page pageFetch = pageSource.fetch(i2);
            long j2 = pageFetch.total;
            while (i3 < pageFetch.ids.size() && jSONArray.length() < listQuery.count) {
                jSONArray.put(pageFetch.ids.get(i3));
                i3++;
            }
            if (jSONArray.length() >= listQuery.count || pageFetch.ids.size() < 50 || ((long) i2) * 50 >= j2) {
                j = j2;
                break;
            }
            i4++;
            i2++;
            i3 = 0;
            j = j2;
        }
        return new JSONObject().put("totalresults", j).put("results", jSONArray);
    }

    private static List<String> ids(List<SteammessagesPublishedfileSteamclient.PublishedFileDetails> list) {
        ArrayList arrayList = new ArrayList(list.size());
        for (SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails : list) {
            if (publishedFileDetails.getPublishedfileid() != 0) {
                arrayList.add(Long.toUnsignedString(publishedFileDetails.getPublishedfileid()));
            }
        }
        return arrayList;
    }

    public static JSONObject list(final PublishedFile publishedFile, final ListQuery listQuery, long j) throws Exception {
        if (listQuery.user == 0) {
            return collect(listQuery, new PageSource() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda0
                @Override // com.sourcevrport.platform.GModCreationWorkshop.PageSource
                public final GModCreationWorkshop.Page fetch(int i) {
                    return GModCreationWorkshop.lambda$list$3(publishedFile, listQuery, i);
                }
            });
        }
        final long jAccountSteamID = listQuery.accountSteamID(j);
        return collect(listQuery, new PageSource() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda1
            @Override // com.sourcevrport.platform.GModCreationWorkshop.PageSource
            public final GModCreationWorkshop.Page fetch(int i) {
                return GModCreationWorkshop.lambda$list$4(publishedFile, listQuery, jAccountSteamID, i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Page lambda$list$3(PublishedFile publishedFile, ListQuery listQuery, int i) throws Exception {
        ServiceMethodResponse serviceMethodResponse = (ServiceMethodResponse) await(publishedFile.queryFiles(listQuery.allRequest(i)).toFuture());
        success(serviceMethodResponse.getResult());
        return new Page(Integer.toUnsignedLong(((SteammessagesPublishedfileSteamclient.CPublishedFile_QueryFiles_Response.Builder) serviceMethodResponse.getBody()).getTotal()), ids(((SteammessagesPublishedfileSteamclient.CPublishedFile_QueryFiles_Response.Builder) serviceMethodResponse.getBody()).getPublishedfiledetailsList()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Page lambda$list$4(PublishedFile publishedFile, ListQuery listQuery, long j, int i) throws Exception {
        ServiceMethodResponse serviceMethodResponse = (ServiceMethodResponse) await(publishedFile.getUserFiles(listQuery.userRequest(j, i)).toFuture());
        success(serviceMethodResponse.getResult());
        return new Page(Integer.toUnsignedLong(((SteammessagesPublishedfileSteamclient.CPublishedFile_GetUserFiles_Response.Builder) serviceMethodResponse.getBody()).getTotal()), ids(((SteammessagesPublishedfileSteamclient.CPublishedFile_GetUserFiles_Response.Builder) serviceMethodResponse.getBody()).getPublishedfiledetailsList()));
    }

    private static JSONObject list(Backend backend2, final ListQuery listQuery) throws Exception {
        if (listQuery.needsAccount()) {
            GModSteamSession gModSteamSessionAcquire = acquire(backend2);
            try {
                return list(published(gModSteamSessionAcquire.client), listQuery, gModSteamSessionAcquire.userID());
            } finally {
                gModSteamSessionAcquire.release();
            }
        }
        return (JSONObject) anonymous(backend2, new Call() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda8
            @Override // com.sourcevrport.platform.GModCreationWorkshop.Call
            public final Object run(GModCreationWorkshop.Connection connection) {
                return GModCreationWorkshop.lambda$list$5(listQuery, connection);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ JSONObject lambda$list$5(ListQuery listQuery, Connection connection) throws Exception {
        return list(published(connection.steamClient()), listQuery, 0L);
    }

    public enum Kind {
        DUPE("dupe", "dupes", ".dupe", "DUP3"),
        SAVE("save", "saves", ".gms", "GMS3"),
        DEMO("demo", "demos", ".dem", "HL2DEMO");

        final String extension;
        final String folder;
        final String magic;
        final String tag;

        Kind(String str, String str2, String str3, String str4) {
            this.tag = str;
            this.folder = str2;
            this.extension = str3;
            this.magic = str4;
        }

        public static Kind of(SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails) {
            for (SteammessagesPublishedfileSteamclient.PublishedFileDetails.Tag tag : publishedFileDetails.getTagsList()) {
                for (Kind kind : values()) {
                    if (kind.tag.equalsIgnoreCase(tag.getTag())) {
                        return kind;
                    }
                }
            }
            return null;
        }
    }

    private static JSONObject downloadUGC(final Backend backend2, final long j) throws Exception {
        return (JSONObject) anonymous(backend2, new Call() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda11
            @Override // com.sourcevrport.platform.GModCreationWorkshop.Call
            public final Object run(GModCreationWorkshop.Connection connection) {
                return GModCreationWorkshop.lambda$downloadUGC$6(j, backend2, connection);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ JSONObject lambda$downloadUGC$6(long j, Backend backend2, Connection connection) throws Exception {
        SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetailsDetails = details(published(connection.steamClient()), j);
        Kind kindOf = Kind.of(publishedFileDetailsDetails);
        if (kindOf == null && !publishedFileDetailsDetails.getFileUrl().isEmpty()) {
            return new JSONObject().put("fallback", true);
        }
        if (kindOf == null) {
            return downloadAddon(backend2, connection, publishedFileDetailsDetails, j);
        }
        String str = "cache/workshop/" + Long.toUnsignedString(j) + kindOf.extension;
        Path pathResolve = backend2.game.toPath().resolve(str);
        Files.createDirectories(pathResolve.getParent(), new FileAttribute[0]);
        Path pathCreateTempDirectory = Files.createTempDirectory(pathResolve.getParent(), ".creation-", new FileAttribute[0]);
        try {
            Path pathCreationFile = creationFile(connection.prepareCreation(publishedFileDetailsDetails, pathCreateTempDirectory.toFile(), MAX_CREATION_BYTES), kindOf);
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            Files.move(pathCreationFile, pathResolve, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            JSONObject jSONObjectPut = new JSONObject().put("path", str);
            removeTree(pathCreateTempDirectory.toFile());
            return jSONObjectPut;
        } catch (Throwable th) {
            removeTree(pathCreateTempDirectory.toFile());
            throw th;
        }
    }

    private static JSONObject downloadAddon(Backend backend2, Connection connection, SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails, long j) throws Exception {
        String str = "cache/workshop/" + Long.toUnsignedString(j) + ".gma";
        Path pathResolve = backend2.game.toPath().resolve(str);
        int timeUpdated = publishedFileDetails.getTimeUpdated();
        if (addonStamped(pathResolve, timeUpdated)) {
            return new JSONObject().put("path", str);
        }
        Files.createDirectories(pathResolve.getParent(), new FileAttribute[0]);
        Path pathCreateTempDirectory = Files.createTempDirectory(pathResolve.getParent(), ".addon-", new FileAttribute[0]);
        try {
            Path pathAddonFile = addonFile(connection.prepareCreation(publishedFileDetails, pathCreateTempDirectory.toFile(), MAX_ADDON_BYTES));
            stampAddon(pathAddonFile, timeUpdated);
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            Files.move(pathAddonFile, pathResolve, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            JSONObject jSONObjectPut = new JSONObject().put("path", str);
            removeTree(pathCreateTempDirectory.toFile());
            return jSONObjectPut;
        } catch (Throwable th) {
            removeTree(pathCreateTempDirectory.toFile());
            throw th;
        }
    }

    public static Path addonFile(File file) throws IOException {
        File[] fileArrListFiles = file.listFiles(new FileFilter() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda9
            @Override // java.io.FileFilter
            public final boolean accept(File file2) {
                return GModCreationWorkshop.lambda$addonFile$7(file2);
            }
        });
        if (fileArrListFiles == null || fileArrListFiles.length != 1 || fileArrListFiles[0].length() <= 17 || fileArrListFiles[0].length() > MAX_ADDON_BYTES) {
            throw new IOException("Steam did not return a valid addon file.");
        }
        return fileArrListFiles[0].toPath();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$addonFile$7(File file) {
        return file.isFile() && file.getName().endsWith(".gma");
    }

    public static void stampAddon(Path path, int i) throws IOException {
        RandomAccessFile randomAccessFile = new RandomAccessFile(path.toFile(), "rw");
        try {
            byte[] bArr = new byte[4];
            randomAccessFile.readFully(bArr);
            if (bArr[0] != 71 || bArr[1] != 77 || bArr[2] != 65 || bArr[3] != 68) {
                throw new IOException("Steam did not return a valid addon file.");
            }
            randomAccessFile.seek(13L);
            randomAccessFile.write(new byte[]{(byte) i, (byte) (i >>> 8), (byte) (i >>> 16), (byte) (i >>> 24)});
            randomAccessFile.close();
        } catch (Throwable th) {
            try {
                randomAccessFile.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static boolean addonStamped(Path path, int i) {
        if (i != 0 && Files.isRegularFile(path, new LinkOption[0])) {
            try {
                DataInputStream dataInputStream = new DataInputStream(Files.newInputStream(path, new OpenOption[0]));
                try {
                    byte[] bArr = new byte[17];
                    dataInputStream.readFully(bArr);
                    if (bArr[0] == 71) {
                        if (bArr[1] == 77 && bArr[2] == 65 && bArr[3] == 68) {
                            boolean z = (((bArr[16] & 255) << 24) | (((bArr[13] & 255) | ((bArr[14] & 255) << 8)) | ((bArr[15] & 255) << 16))) == i;
                            dataInputStream.close();
                            return z;
                        }
                    }
                    dataInputStream.close();
                    return false;
                } catch (Throwable th) {
                    try {
                        dataInputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (IOException unused) {
            }
        }
        return false;
    }

    public static Path creationFile(File file, final Kind kind) throws IOException {
        File[] fileArrListFiles = new File(file, kind.folder).listFiles(new FileFilter() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda5
            @Override // java.io.FileFilter
            public final boolean accept(File file2) {
                return GModCreationWorkshop.lambda$creationFile$8(kind, file2);
            }
        });
        if (fileArrListFiles == null || fileArrListFiles.length != 1 || !validCreation(fileArrListFiles[0], kind)) {
            throw new IOException("Steam did not return a valid " + kind.tag + " file.");
        }
        return fileArrListFiles[0].toPath();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$creationFile$8(Kind kind, File file) {
        return file.isFile() && file.getName().endsWith(kind.extension);
    }

    public static boolean validCreation(File file, Kind kind) throws IOException {
        if (file.length() <= 4 || file.length() > MAX_CREATION_BYTES) {
            return false;
        }
        InputStream inputStreamNewInputStream = Files.newInputStream(file.toPath(), new OpenOption[0]);
        for (int i = 0; i < kind.magic.length(); i++) {
            try {
                if (inputStreamNewInputStream.read() != kind.magic.charAt(i)) {
                    inputStreamNewInputStream.close();
                    return false;
                }
            } catch (Throwable th) {
                if (inputStreamNewInputStream != null) {
                    try {
                        inputStreamNewInputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }
        if (inputStreamNewInputStream == null) {
            return true;
        }
        inputStreamNewInputStream.close();
        return true;
    }

    private static void removeTree(File file) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                removeTree(file2);
            }
        }
        file.delete();
    }

    public static SteammessagesPublishedfileSteamclient.PublishedFileDetails details(PublishedFile publishedFile, long j) throws Exception {
        ServiceMethodResponse serviceMethodResponse = (ServiceMethodResponse) await(publishedFile.getDetails(SteammessagesPublishedfileSteamclient.CPublishedFile_GetDetails_Request.newBuilder().setAppid(APP).addPublishedfileids(j).setIncludetags(true).build()).toFuture());
        success(serviceMethodResponse.getResult());
        List<SteammessagesPublishedfileSteamclient.PublishedFileDetails> publishedfiledetailsList = ((SteammessagesPublishedfileSteamclient.CPublishedFile_GetDetails_Response.Builder) serviceMethodResponse.getBody()).getPublishedfiledetailsList();
        if (publishedfiledetailsList.size() != 1 || publishedfiledetailsList.get(0).getPublishedfileid() != j || publishedfiledetailsList.get(0).getConsumerAppid() != APP || publishedfiledetailsList.get(0).getResult() != EResult.OK.code()) {
            throw new IOException("This Steam Workshop item is unavailable.");
        }
        return publishedfiledetailsList.get(0);
    }

    public static final class Shared {
        boolean broken;
        final Connection connection;
        long idleSince;
        final Backend owner;
        boolean used;
        int users;

        public Shared(Backend backend, Connection connection) {
            this.owner = backend;
            this.connection = connection;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Thread lambda$static$9(Runnable runnable) {
        Thread thread = new Thread(runnable, "GMod Workshop idle");
        thread.setDaemon(true);
        return thread;
    }

    public static int anonymousLogons() {
        return OPENED.get();
    }

    private static boolean alive(Connection connection) {
        SteamClient steamClient = connection.steamClient();
        return steamClient != null && steamClient.isConnected();
    }

    private static Shared borrow(Backend backend2) throws Exception {
        Connection connection;
        Connection connection2 = null;
        try {
            synchronized (ANONYMOUS) {
                try {
                    Shared shared2 = shared;
                    if (shared2 == null || (!shared2.broken && shared2.owner == backend2 && alive(shared2.connection))) {
                        connection = null;
                    } else {
                        Shared shared3 = shared;
                        shared3.broken = true;
                        connection = shared3.users == 0 ? shared3.connection : null;
                        try {
                            shared = null;
                        } catch (Throwable th) {
                            th = th;
                            connection2 = connection;
                            throw th;
                        }
                    }
                    if (shared == null) {
                        shared = new Shared(backend2, backend2.connect.open(null, null));
                        OPENED.incrementAndGet();
                    }
                    Shared shared4 = shared;
                    shared4.users++;
                    if (connection != null) {
                        connection.close();
                    }
                    return shared4;
                } catch (Throwable th2) {
                    th = th2;
                }
            }
        } catch (Throwable th3) {
            if (connection2 != null) {
                connection2.close();
            }
            throw th3;
        }
    }

    private static void giveBack(Shared shared2, boolean z) {
        Connection connection;
        synchronized (ANONYMOUS) {
            try {
                int i = shared2.users - 1;
                shared2.users = i;
                if (z) {
                    shared2.broken = true;
                }
                connection = null;
                if (i == 0) {
                    if (shared2.broken || shared != shared2) {
                        Connection connection2 = shared2.connection;
                        if (shared == shared2) {
                            shared = null;
                        }
                        connection = connection2;
                    } else {
                        shared2.idleSince = System.nanoTime();
                        REAPER.schedule(new Runnable() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda4
                            @Override // java.lang.Runnable
                            public final void run() {
                                GModCreationWorkshop.reapIdle();
                            }
                        }, ANONYMOUS_IDLE_MS, TimeUnit.MILLISECONDS);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (connection != null) {
            connection.close();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void reapIdle() {
        Connection connection;
        synchronized (ANONYMOUS) {
            try {
                Shared shared2 = shared;
                connection = null;
                if (shared2 != null && shared2.users == 0 && System.nanoTime() - shared.idleSince >= TimeUnit.MILLISECONDS.toNanos(ANONYMOUS_IDLE_MS)) {
                    Connection connection2 = shared.connection;
                    shared = null;
                    connection = connection2;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (connection != null) {
            connection.close();
        }
    }

    private static void closeAnonymous() {
        Connection connection;
        synchronized (ANONYMOUS) {
            try {
                Shared shared2 = shared;
                connection = null;
                if (shared2 != null) {
                    shared2.broken = true;
                    Connection connection2 = shared2.users == 0 ? shared2.connection : null;
                    shared = null;
                    connection = connection2;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (connection != null) {
            connection.close();
        }
    }

    private static <T> T anonymous(Backend backend2, Call<T> call) throws Exception {
        boolean z;
        boolean z2 = false;
        int i = 0;
        while (true) {
            Shared sharedBorrow = borrow(backend2);
            synchronized (ANONYMOUS) {
                z = sharedBorrow.used;
                sharedBorrow.used = true;
                try {
                } catch (Throwable th) {
                    th = th;
                }
            }
            try {
                T tRun = call.run(sharedBorrow.connection);
                giveBack(sharedBorrow, false);
                return tRun;
            } catch (IOException e) {
                throw e;
            } catch (InterruptedException e2) {
                throw e2;
            } catch (CancellationException e3) {
                throw e3;
            } catch (Exception e4) {
                if (!z || i > 0) {
                    break;
                }
                try {
                    if (Thread.currentThread().isInterrupted()) {
                        break;
                    }
                    giveBack(sharedBorrow, true);
                    i++;
                } catch (Throwable th2) {
                    th = th2;
                    z2 = true;
                    giveBack(sharedBorrow, z2);
                    throw th;
                }
                throw e4;
            }
        }
        throw e4;
    }

    private static GModSteamSession acquire(final Backend backend2) throws Exception {
        return GModSteamSession.acquire(new GModServerDirectory.IdentityProvider() { // from class: com.sourcevrport.platform.GModCreationWorkshop$$ExternalSyntheticLambda10
            @Override // com.sourcevrport.platform.GModServerDirectory.IdentityProvider
            public final LogOnDetails savedIdentity() {
                return GModCreationWorkshop.lambda$acquire$10(backend2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ LogOnDetails lambda$acquire$10(Backend backend2) throws Exception {
        GModServerDirectory.IdentityProvider identityProvider = backend2.identity;
        LogOnDetails logOnDetailsSavedIdentity = identityProvider == null ? null : identityProvider.savedIdentity();
        if (logOnDetailsSavedIdentity != null) {
            return logOnDetailsSavedIdentity;
        }
        throw new IOException("Sign in to Steam in the launcher and remember the session to use your Workshop lists.");
    }

    public static PublishedFile published(SteamClient steamClient) {
        return (PublishedFile) ((SteamUnifiedMessages) steamClient.getHandler(SteamUnifiedMessages.class)).createService(PublishedFile.class);
    }

    public static long itemID(JSONObject jSONObject) throws IOException {
        try {
            String string = jSONObject.getString("id");
            if (string.matches("[0-9]{1,20}")) {
                long unsignedLong = Long.parseUnsignedLong(string);
                if (unsignedLong != 0) {
                    return unsignedLong;
                }
            }
        } catch (IllegalArgumentException | JSONException unused) {
        }
        throw new IOException("Invalid Steam Workshop item ID.");
    }

    public static <T> T await(CompletableFuture<T> completableFuture) throws Exception {
        try {
            return completableFuture.get(45L, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (!(cause instanceof Exception) || (cause instanceof IOException)) {
                throw new TimeoutException("Steam did not answer.");
            }
            throw ((Exception) cause);
        }
    }

    public static void success(EResult eResult) throws IOException {
        if (eResult == EResult.OK) {
            return;
        }
        throw new IOException("Steam Workshop returned " + eResult + ".");
    }
}
