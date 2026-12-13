package com.gmodvr.flat;

import android.content.Context;
import android.util.Log;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesPublishedfileSteamclient;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONObject;
import org.libsdl.app.SDLActivity;
import org.tukaani.xz.common.Util;

/* JADX INFO: loaded from: classes.dex */
public final class JoinWorkshop {
    static final String STAGING_DIR = ".steam-downloads-join";
    private static Run current;

    private JoinWorkshop() {
    }

    public static final class Run implements WorkshopJoinSync.Progress {
        long allBytes;
        final Context app;
        final long budget;
        volatile boolean cancelled;
        int count;
        long done;
        int index;
        final List<WorkshopJoinSync.Requirement> requirements;
        volatile SteamSession session;
        final long sharedMillis;
        long total;
        Thread worker;
        final Set<String> ready = new LinkedHashSet();
        final Set<String> reported = new HashSet();
        final List<String> failed = new ArrayList();
        final List<String> changed = new ArrayList();
        final List<String> skipped = new ArrayList();
        volatile boolean running = true;
        String text = "Connecting to Steam…";

        public Run(Context context, List<WorkshopJoinSync.Requirement> list, long j, long j2) {
            this.app = context;
            this.requirements = list;
            this.budget = j;
            this.sharedMillis = j2;
            this.count = list.size();
        }

        public void check() throws InterruptedException {
            if (this.cancelled || Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
        }

        public void cancel() {
            this.cancelled = true;
            Thread thread = this.worker;
            if (thread != null) {
                thread.interrupt();
            }
            SteamSession steamSession = this.session;
            if (steamSession != null) {
                try {
                    steamSession.close();
                } catch (RuntimeException unused) {
                }
            }
        }

        @Override // com.gmodvr.flat.WorkshopJoinSync.Progress
        public synchronized void status(int i, int i2, String str, long j, long j2) {
            this.index = i;
            this.count = i2;
            this.text = str;
            this.done = j;
            this.total = j2;
        }

        @Override // com.gmodvr.flat.WorkshopJoinSync.Progress
        public synchronized void ready(String str) {
            this.ready.add(str);
        }

        @Override // com.gmodvr.flat.WorkshopJoinSync.Progress
        public synchronized void totalBytes(long j) {
            this.allBytes = j;
        }

        @Override // com.gmodvr.flat.WorkshopJoinSync.Progress
        public synchronized void failed(String str, String str2) {
            this.reported.add(str);
            this.failed.add(str + ":" + JoinWorkshop.clean(str2).replace(';', ','));
        }

        @Override // com.gmodvr.flat.WorkshopJoinSync.Progress
        public synchronized void skipped(String str, String str2) {
            this.reported.add(str);
            this.skipped.add(str + ":" + JoinWorkshop.clean(str2).replace(';', ','));
        }

        public synchronized String snapshot() {
            StringBuilder sb;
            try {
                boolean z = this.running;
                sb = new StringBuilder();
                sb.append(!z ? "finished" : "running");
                sb.append('\t');
                sb.append(this.index);
                sb.append('\t');
                sb.append(this.count);
                sb.append('\t');
                sb.append(this.done);
                sb.append('\t');
                sb.append(this.total);
                sb.append('\t');
                sb.append(JoinWorkshop.clean(this.text));
                sb.append('\t');
                sb.append(!z ? String.join(",", this.ready) : "");
                sb.append('\t');
                sb.append(!z ? String.join(";", this.failed) : "");
                sb.append('\t');
                sb.append(!z ? String.join(",", this.changed) : "");
                sb.append('\t');
                sb.append(!z ? String.join(";", this.skipped) : "");
                sb.append('\t');
                sb.append(this.allBytes);
            } catch (Throwable th) {
                throw th;
            }
            return sb.toString();
        }
    }

    public static synchronized boolean start(String str) {
        return start(str, 4294967296L);
    }

    public static synchronized boolean start(String str, long j) {
        return start(str, j, 300000L);
    }

    public static synchronized boolean start(String str, long j, long j2) {
        try {
            List<WorkshopJoinSync.Requirement> list = WorkshopJoinSync.parse(str);
            Context context = SDLActivity.getContext();
            if (!list.isEmpty() && context != null) {
                final Run run = current;
                if (run != null && run.running) {
                    run.cancel();
                }
                final Run run2 = new Run(context.getApplicationContext(), list, Math.max(0L, j), Math.max(0L, j2));
                current = run2;
                Thread thread = new Thread(new Runnable() { // from class: com.gmodvr.flat.JoinWorkshop$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        JoinWorkshop.download(run2, run);
                    }
                }, "JoinWorkshop");
                run2.worker = thread;
                thread.setDaemon(true);
                run2.worker.start();
                return true;
            }
            return false;
        } catch (Throwable th) {
            throw th;
        }
    }

    public static synchronized String poll() {
        Run run;
        try {
            run = current;
        } catch (Throwable th) {
            throw th;
        }
        return run == null ? "finished\t0\t0\t0\t0\t\t\t" : run.snapshot();
    }

    public static synchronized void cancel() {
        Run run = current;
        if (run != null) {
            run.cancel();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:39:0x00b5 A[Catch: all -> 0x00da, TryCatch #4 {all -> 0x00da, blocks: (B:36:0x00a9, B:37:0x00af, B:39:0x00b5, B:41:0x00c9, B:44:0x00d2, B:46:0x00d6, B:49:0x00dc, B:50:0x00e0), top: B:71:0x00a9, outer: #1 }] */
    /* JADX WARN: Code duplicated, block: B:52:0x00e3  */
    /* JADX WARN: Code duplicated, block: B:71:0x00a9 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:82:0x00dc A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:83:0x00d6 A[SYNTHETIC] */
    public static void download(final Run run, Run run2) {
        final File file;
        Throwable th;
        String strReason;
        String unsignedString;
        if (run2 != null) {
            try {
                if (run2.worker != null) {
                    run.status(0, run.requirements.size(), "Finishing the previous Workshop download…", 0L, 0L);
                    while (run2.worker.isAlive()) {
                        run.check();
                        run2.worker.join(100L);
                    }
                }
            } catch (Throwable th2) {
                th = th2;
                file = null;
                try {
                    strReason = reason(th, run.cancelled);
                    Log.w("GDroid", "Join Workshop content unavailable", th);
                    synchronized (run) {
                        try {
                            for (WorkshopJoinSync.Requirement requirement : run.requirements) {
                                unsignedString = Long.toUnsignedString(requirement.id);
                                if (!run.ready.contains(unsignedString) && !run.reported.contains(unsignedString)) {
                                    if (requirement.shared) {
                                        run.skipped(unsignedString, strReason);
                                    } else {
                                        run.failed(unsignedString, strReason);
                                    }
                                }
                            }
                            if (file != null) {
                                SteamFiles.deleteTree(file);
                            }
                            run.session = null;
                            run.running = false;
                        } catch (Throwable th3) {
                            throw th3;
                        }
                    }
                } catch (Throwable th4) {
                    if (file != null) {
                        try {
                            SteamFiles.deleteTree(file);
                        } catch (Exception unused) {
                        }
                    }
                    run.session = null;
                    run.running = false;
                    throw th4;
                }
            }
        }
        run.check();
        final File fileContent = Storage.content(run.app, GameContentProfile.GARRYSMOD);
        file = new File(fileContent, STAGING_DIR);
        try {
            try {
                SteamFiles.deleteTree(file);
                SteamFiles.mkdir(file);
                final List<WorkshopJoinSync.Requirement> listInstalledRemainder = WorkshopJoinSync.installedRemainder(fileContent, run.requirements, run);
                if (listInstalledRemainder == null || !listInstalledRemainder.isEmpty()) {
                    if (listInstalledRemainder == null) {
                        listInstalledRemainder = run.requirements;
                    }
                    synchronized (run) {
                        final ArrayList arrayList = new ArrayList(run.ready);
                        SteamRuntime.prepare(run.app);
                        run.status(0, run.requirements.size(), "Connecting to Steam…", 0L, 0L);
                        SteamConnectionRetry.run(new SteamConnectionRetry.Attempt() { // from class: com.gmodvr.flat.JoinWorkshop$$ExternalSyntheticLambda1
                            @Override // com.gmodvr.flat.SteamConnectionRetry.Attempt
                            public final void run() throws Exception {
                                JoinWorkshop.downloadConnected(run, listInstalledRemainder, fileContent, file);
                            }
                        }, new SteamConnectionRetry.Reconnect() { // from class: com.gmodvr.flat.JoinWorkshop$$ExternalSyntheticLambda2
                            @Override // com.gmodvr.flat.SteamConnectionRetry.Reconnect
                            public final void run(int i) throws Exception {
                                JoinWorkshop.lambda$download$2(run, arrayList, i);
                            }
                        });
                    }
                } else {
                    try {
                        SteamFiles.deleteTree(file);
                    } catch (Exception unused2) {
                    }
                    run.session = null;
                    run.running = false;
                    return;
                }
            } catch (Throwable th5) {
                th = th5;
                strReason = reason(th, run.cancelled);
                Log.w("GDroid", "Join Workshop content unavailable", th);
                synchronized (run) {
                    while (r15.hasNext()) {
                        unsignedString = Long.toUnsignedString(requirement.id);
                        if (!run.ready.contains(unsignedString)) {
                            if (requirement.shared) {
                                run.skipped(unsignedString, strReason);
                            } else {
                                run.failed(unsignedString, strReason);
                            }
                        }
                    }
                    if (file != null) {
                    }
                    run.session = null;
                    run.running = false;
                }
            }
            SteamFiles.deleteTree(file);
        } catch (Exception unused3) {
        }
        run.session = null;
        run.running = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$download$2(Run run, List list, int i) throws Exception {
        run.check();
        synchronized (run) {
            run.ready.clear();
            run.failed.clear();
            run.skipped.clear();
            run.reported.clear();
            run.ready.addAll(list);
        }
        run.status(0, run.requirements.size(), "Steam connection lost. Reconnecting (" + i + "/3)…", 0L, 0L);
        Thread.sleep(((long) (i + (-1))) * 1000);
        run.check();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void downloadConnected(final Run run, List<WorkshopJoinSync.Requirement> list, final File file, final File file2) throws Exception {
        final SteamSession steamSession = new SteamSession();
        try {
            run.session = steamSession;
            run.check();
            steamSession.anonymous();
            final SteamDownloads steamDownloadsKeepPacked = new SteamDownloads(steamSession, new SteamDownloads.Progress() { // from class: com.gmodvr.flat.JoinWorkshop$$ExternalSyntheticLambda0
                @Override // com.gmodvr.flat.SteamDownloads.Progress
                public final void update(String str, long j, long j2) {
                    JoinWorkshop.lambda$downloadConnected$3(run, str, j, j2);
                }
            }).keepPacked(SteamDownloadService.packedAddons(run.app));
            WorkshopJoinSync.run(file, list, run.budget, run.sharedMillis, new WorkshopJoinSync.Backend() { // from class: com.gmodvr.flat.JoinWorkshop.1
                @Override // com.gmodvr.flat.WorkshopCollection.Fetch
                public void check() throws Exception {
                    run.check();
                    steamSession.check();
                }

                @Override // com.gmodvr.flat.WorkshopCollection.Fetch
                public List<SteammessagesPublishedfileSteamclient.PublishedFileDetails> get(List<Long> list2) throws Exception {
                    check();
                    return steamSession.workshopBatch(4000, list2);
                }

                @Override // com.gmodvr.flat.WorkshopJoinSync.Backend
                public void install(SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails, long j, WorkshopIntegrity.Progress progress) throws Exception {
                    install(publishedFileDetails, j, Util.VLI_MAX, progress);
                }

                @Override // com.gmodvr.flat.WorkshopJoinSync.Backend
                public void install(SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails, long j, long j2, WorkshopIntegrity.Progress progress) throws Exception {
                    JSONObject jSONObject;
                    String unsignedString = Long.toUnsignedString(publishedFileDetails.getPublishedfileid());
                    try {
                        check();
                        SteamDownloads.WorkshopItem workshopItemItem = steamDownloadsKeepPacked.item(GameContentProfile.GARRYSMOD, publishedFileDetails, file2, null, j2, true);
                        check();
                        if (j != 0 && ((jSONObject = workshopItemItem.metadata) == null || jSONObject.optLong("gma_crc", 0L) != j)) {
                            Log.i("GDroid", "Workshop " + unsignedString + ": Steam's archive differs from the server's (CRC " + j + "); using Steam's copy");
                        }
                        GmodAddons.installForJoin(file, workshopItemItem, progress);
                        synchronized (run) {
                            run.changed.add(unsignedString);
                        }
                        SteamFiles.deleteTree(SteamFiles.inside(file2, unsignedString));
                    } catch (Throwable th) {
                        SteamFiles.deleteTree(SteamFiles.inside(file2, unsignedString));
                        throw th;
                    }
                }
            }, run);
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
    public static /* synthetic */ void lambda$downloadConnected$3(Run run, String str, long j, long j2) {
        synchronized (run) {
            run.text = str;
            run.done = j;
            run.total = j2;
        }
    }

    public static String reason(Throwable th, boolean z) {
        if (z || (th instanceof InterruptedException)) {
            return "cancelled";
        }
        if (!(th instanceof SteamSession.ConnectionLost) || (th instanceof SteamSession.Unreachable)) {
            return th.getMessage() == null ? th.getClass().getSimpleName() : th.getMessage();
        }
        return "Steam connection lost while downloading";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String clean(String str) {
        if (str == null) {
            return "";
        }
        String strReplace = str.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
        return strReplace.length() > 200 ? strReplace.substring(0, 200) : strReplace;
    }
}
