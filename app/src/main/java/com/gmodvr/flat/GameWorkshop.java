package com.gmodvr.flat;

import android.content.Context;
import android.util.Log;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesPublishedfileSteamclient;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.libsdl.app.SDLActivity;

/* JADX INFO: loaded from: classes.dex */
public final class GameWorkshop {
    static final String STAGING_DIR = ".steam-downloads-game";
    private static volatile boolean cancelled;
    private static boolean changed;
    private static int count;
    private static long done;
    private static int index;
    private static boolean running;
    private static volatile SteamSession session;
    private static long size;
    private static long total;
    private static Thread worker;
    private static final List<Long> pending = new ArrayList();
    private static final Set<Long> pendingDisabled = new HashSet();
    private static String id = "";
    private static String title = "";
    private static String preview = "";
    private static String previewUrl = "";
    private static final List<String> finished = new ArrayList();
    private static final List<String> failures = new ArrayList();

    private GameWorkshop() {
    }

    public static synchronized boolean start(String str, String str2) {
        try {
            Context context = SDLActivity.getContext();
            List<Long> list = parse(str);
            if (!list.isEmpty() && context != null) {
                for (Long l : list) {
                    l.longValue();
                    List<Long> list2 = pending;
                    if (!list2.contains(l)) {
                        list2.add(l);
                    }
                }
                pendingDisabled.addAll(parse(str2));
                Thread thread = worker;
                if (thread == null || !thread.isAlive()) {
                    cancelled = false;
                    running = true;
                    final Context applicationContext = context.getApplicationContext();
                    Thread thread2 = new Thread(new Runnable() { // from class: com.gmodvr.flat.GameWorkshop$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            GameWorkshop.drain(applicationContext);
                        }
                    }, "GameWorkshop");
                    worker = thread2;
                    thread2.setDaemon(true);
                    worker.start();
                }
                return true;
            }
            return false;
        } catch (Throwable th) {
            throw th;
        }
    }

    public static synchronized String poll() {
        String string;
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(running ? "running" : "idle");
            sb.append('\t');
            sb.append(index);
            sb.append('\t');
            sb.append(count);
            sb.append('\t');
            sb.append(id);
            sb.append('\t');
            sb.append(clean(title));
            sb.append('\t');
            sb.append(size);
            sb.append('\t');
            sb.append(done);
            sb.append('\t');
            sb.append(total);
            sb.append('\t');
            List<String> list = finished;
            sb.append(String.join(",", list));
            sb.append('\t');
            sb.append(changed ? 1 : 0);
            sb.append('\t');
            List<String> list2 = failures;
            sb.append(clean(String.join("; ", list2)));
            sb.append('\t');
            sb.append(preview);
            sb.append('\t');
            sb.append(clean(previewUrl));
            string = sb.toString();
            list.clear();
            list2.clear();
            changed = false;
        } catch (Throwable th) {
            throw th;
        }
        return string;
    }

    public static void cancel() {
        Thread thread;
        cancelled = true;
        synchronized (GameWorkshop.class) {
            pending.clear();
            thread = worker;
        }
        if (thread != null) {
            thread.interrupt();
        }
        SteamSession steamSession = session;
        if (steamSession != null) {
            try {
                steamSession.close();
            } catch (RuntimeException unused) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void drain(Context context) {
        HashSet hashSet;
        while (true) {
            try {
                ArrayList arrayList = new ArrayList();
                synchronized (GameWorkshop.class) {
                    try {
                        List<Long> list = pending;
                        if (list.isEmpty() || cancelled) {
                            break;
                            break;
                        }
                        Iterator<Long> it = list.iterator();
                        while (it.hasNext()) {
                            arrayList.add(new WorkshopJoinSync.Requirement(it.next().longValue(), 0L, 0L));
                        }
                        Set<Long> set = pendingDisabled;
                        hashSet = new HashSet(set);
                        pending.clear();
                        set.clear();
                    } catch (Throwable th) {
                        throw th;
                    }
                }
                download(context, arrayList, hashSet);
            } catch (Throwable th2) {
                synchronized (GameWorkshop.class) {
                    running = false;
                    id = "";
                    title = "";
                    preview = "";
                    previewUrl = "";
                    worker = null;
                    throw th2;
                }
            }
        }
        synchronized (GameWorkshop.class) {
            running = false;
            id = "";
            title = "";
            preview = "";
            previewUrl = "";
            worker = null;
        }
    }

    private static void download(final Context context, final List<WorkshopJoinSync.Requirement> list, final Set<Long> set) {
        final File file;
        final HashSet hashSet = new HashSet();
        try {
            final File fileContent = Storage.content(context, GameContentProfile.GARRYSMOD);
            file = new File(fileContent, STAGING_DIR);
            try {
                SteamFiles.deleteTree(file);
                SteamFiles.mkdir(file);
                SteamRuntime.prepare(context);
                SteamConnectionRetry.run(new SteamConnectionRetry.Attempt() { // from class: com.gmodvr.flat.GameWorkshop$$ExternalSyntheticLambda0
                    @Override // com.gmodvr.flat.SteamConnectionRetry.Attempt
                    public final void run() throws Exception {
                        GameWorkshop.downloadConnected(context, list, set, fileContent, file, hashSet);
                    }
                }, new SteamConnectionRetry.Reconnect() { // from class: com.gmodvr.flat.GameWorkshop$$ExternalSyntheticLambda1
                    @Override // com.gmodvr.flat.SteamConnectionRetry.Reconnect
                    public final void run(int i) throws Exception {
                        GameWorkshop.lambda$download$2(i);
                    }
                });
            } catch (Throwable th) {
                th = th;
                try {
                    String strReason = JoinWorkshop.reason(th, cancelled);
                    Log.w("GDroid", "In-game Workshop download stopped", th);
                    synchronized (GameWorkshop.class) {
                        try {
                            Iterator<WorkshopJoinSync.Requirement> it = list.iterator();
                            while (it.hasNext()) {
                                String unsignedString = Long.toUnsignedString(it.next().id);
                                if (!hashSet.contains(unsignedString)) {
                                    failures.add(unsignedString + ": " + strReason);
                                }
                            }
                        } catch (Throwable th2) {
                            throw th2;
                        }
                    }
                    if (file != null) {
                    }
                    session = null;
                } catch (Throwable th3) {
                    if (file != null) {
                        try {
                            SteamFiles.deleteTree(file);
                        } catch (Exception unused) {
                        }
                    }
                    session = null;
                    throw th3;
                }
            }
        } catch (Throwable th4) {
            th = th4;
            file = null;
        }
        try {
            SteamFiles.deleteTree(file);
        } catch (Exception unused2) {
        }
        session = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$download$2(int i) throws Exception {
        check();
        Thread.sleep(((long) (i - 1)) * 1000);
        check();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void downloadConnected(Context context, List<WorkshopJoinSync.Requirement> list, final Set<Long> set, final File file, final File file2, final Set<String> set2) throws Exception {
        final SteamSession steamSession = new SteamSession();
        try {
            session = steamSession;
            check();
            steamSession.anonymous();
            final SteamDownloads steamDownloadsKeepPacked = new SteamDownloads(steamSession, new SteamDownloads.Progress() { // from class: com.gmodvr.flat.GameWorkshop$$ExternalSyntheticLambda3
                @Override // com.gmodvr.flat.SteamDownloads.Progress
                public final void update(String str, long j, long j2) {
                    GameWorkshop.lambda$downloadConnected$3(str, j, j2);
                }
            }).keepPacked(SteamDownloadService.packedAddons(context));
            WorkshopJoinSync.run(file, expandCollections(steamSession, list, set2), 0L, 0L, new WorkshopJoinSync.Backend() { // from class: com.gmodvr.flat.GameWorkshop.1
                @Override // com.gmodvr.flat.WorkshopCollection.Fetch
                public void check() throws Exception {
                    GameWorkshop.check();
                    steamSession.check();
                }

                @Override // com.gmodvr.flat.WorkshopCollection.Fetch
                public List<SteammessagesPublishedfileSteamclient.PublishedFileDetails> get(List<Long> list2) throws Exception {
                    check();
                    return steamSession.workshopBatch(4000, list2);
                }

                @Override // com.gmodvr.flat.WorkshopJoinSync.Backend
                public void install(SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails, long j, WorkshopIntegrity.Progress progress) throws Exception {
                    long publishedfileid = publishedFileDetails.getPublishedfileid();
                    String unsignedString = Long.toUnsignedString(publishedfileid);
                    synchronized (GameWorkshop.class) {
                        try {
                            GameWorkshop.id = unsignedString;
                            GameWorkshop.title = publishedFileDetails.getTitle();
                            GameWorkshop.size = publishedFileDetails.getFileSize();
                            GameWorkshop.done = 0L;
                            GameWorkshop.total = GameWorkshop.size;
                            String previewUrl2 = publishedFileDetails.getPreviewUrl();
                            boolean z = publishedFileDetails.getHcontentPreview() != 0 && AddonIconSource.allowedImage(previewUrl2);
                            GameWorkshop.preview = z ? Long.toUnsignedString(publishedFileDetails.getHcontentPreview()) : "";
                            if (!z) {
                                previewUrl2 = "";
                            }
                            GameWorkshop.previewUrl = previewUrl2;
                        } catch (Throwable th) {
                            throw th;
                        }
                    }
                    try {
                        check();
                        SteamDownloads.WorkshopItem workshopItemItem = steamDownloadsKeepPacked.item(GameContentProfile.GARRYSMOD, publishedFileDetails, file2, null);
                        check();
                        GmodAddons.install(file, workshopItemItem, progress, set.contains(Long.valueOf(publishedfileid)));
                        synchronized (GameWorkshop.class) {
                            GameWorkshop.finished.add(unsignedString);
                            GameWorkshop.changed = true;
                        }
                        SteamFiles.deleteTree(SteamFiles.inside(file2, unsignedString));
                    } catch (Throwable th2) {
                        SteamFiles.deleteTree(SteamFiles.inside(file2, unsignedString));
                        throw th2;
                    }
                }
            }, new WorkshopJoinSync.Progress() { // from class: com.gmodvr.flat.GameWorkshop.2
                @Override // com.gmodvr.flat.WorkshopJoinSync.Progress
                public void status(int i, int i2, String str, long j, long j2) {
                    synchronized (GameWorkshop.class) {
                        GameWorkshop.index = i;
                        GameWorkshop.count = i2;
                    }
                }

                @Override // com.gmodvr.flat.WorkshopJoinSync.Progress
                public void ready(String str) {
                    set2.add(str);
                }

                @Override // com.gmodvr.flat.WorkshopJoinSync.Progress
                public void failed(String str, String str2) {
                    set2.add(str);
                    synchronized (GameWorkshop.class) {
                        GameWorkshop.failures.add(str + ": " + str2);
                    }
                }
            });
            steamSession.close();
        } catch (Throwable th) {
            try {
                steamSession.close();
                throw th;
            } catch (Throwable th2) {
                th.addSuppressed(th2);
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$downloadConnected$3(String str, long j, long j2) {
        synchronized (GameWorkshop.class) {
            done = j;
            total = j2;
        }
    }

    private static List<WorkshopJoinSync.Requirement> expandCollections(SteamSession steamSession, List<WorkshopJoinSync.Requirement> list, Set<String> set) throws Exception {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        HashSet hashSet = new HashSet();
        for (WorkshopJoinSync.Requirement requirement : list) {
            if (hashSet.add(Long.valueOf(requirement.id))) {
                arrayList.add(Long.valueOf(requirement.id));
            }
        }
        while (!arrayList.isEmpty()) {
            check();
            ArrayList arrayList3 = new ArrayList(arrayList.subList(0, Math.min(50, arrayList.size())));
            arrayList.subList(0, arrayList3.size()).clear();
            HashMap map = new HashMap();
            for (SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails : steamSession.workshopBatch(4000, arrayList3)) {
                map.put(Long.valueOf(publishedFileDetails.getPublishedfileid()), publishedFileDetails);
            }
            for (Long l : arrayList3) {
                long jLongValue = l.longValue();
                SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails2 = (SteammessagesPublishedfileSteamclient.PublishedFileDetails) map.get(l);
                if (publishedFileDetails2 == null || publishedFileDetails2.getResult() != 1 || publishedFileDetails2.getFileType() != 2) {
                    arrayList2.add(l);
                } else {
                    set.add(Long.toUnsignedString(jLongValue));
                    Iterator<SteammessagesPublishedfileSteamclient.PublishedFileDetails.Child> it = publishedFileDetails2.getChildrenList().iterator();
                    while (it.hasNext()) {
                        long publishedfileid = it.next().getPublishedfileid();
                        if (hashSet.size() < 10000 && hashSet.add(Long.valueOf(publishedfileid))) {
                            arrayList.add(Long.valueOf(publishedfileid));
                        }
                    }
                }
            }
        }
        ArrayList arrayList4 = new ArrayList();
        Iterator it2 = arrayList2.iterator();
        while (it2.hasNext()) {
            arrayList4.add(new WorkshopJoinSync.Requirement(((Long) it2.next()).longValue(), 0L, 0L));
        }
        return arrayList4;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void check() throws InterruptedException {
        if (cancelled || Thread.currentThread().isInterrupted()) {
            throw new InterruptedException();
        }
    }

    private static List<Long> parse(String str) {
        ArrayList arrayList = new ArrayList();
        if (str == null) {
            return arrayList;
        }
        for (String str2 : str.split(",")) {
            String strTrim = str2.trim();
            if (!strTrim.isEmpty() && strTrim.matches("[0-9]{1,20}")) {
                try {
                    long unsignedLong = Long.parseUnsignedLong(strTrim);
                    if (unsignedLong != 0 && !arrayList.contains(Long.valueOf(unsignedLong))) {
                        arrayList.add(Long.valueOf(unsignedLong));
                    }
                } catch (NumberFormatException unused) {
                }
            }
        }
        return arrayList;
    }

    private static String clean(String str) {
        return str == null ? "" : str.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}
