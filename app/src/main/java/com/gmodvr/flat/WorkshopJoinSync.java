package com.gmodvr.flat;

import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesPublishedfileSteamclient;
import in.dragonbra.javasteam.types.SteamID;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.json.JSONArray;
import org.tukaani.xz.common.Util;

/* JADX INFO: loaded from: classes.dex */
final class WorkshopJoinSync {
    static final long DEFAULT_BUDGET = 4294967296L;
    static final long DEFAULT_SHARED_MILLIS = 300000;

    public static final class Requirement {
        final long crc;
        final long id;
        final boolean shared;
        final long time;

        public Requirement(long j, long j2, long j3) {
            this(j, j2, j3, false);
        }

        public Requirement(long j, long j2, long j3, boolean z) {
            this.id = j;
            this.time = j2;
            this.crc = j3;
            this.shared = z;
        }
    }

    public interface Backend extends WorkshopCollection.Fetch {
        void install(SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails, long j, WorkshopIntegrity.Progress progress) throws Exception;

        default long nanoTime() {
            return System.nanoTime();
        }

        default void install(SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails, long j, long j2, WorkshopIntegrity.Progress progress) throws Exception {
            install(publishedFileDetails, j, progress);
        }
    }

    public interface Progress {
        void failed(String str, String str2);

        void ready(String str);

        void status(int i, int i2, String str, long j, long j2);

        default void totalBytes(long j) {
        }

        default void skipped(String str, String str2) {
            failed(str, str2);
        }
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [java.util.Map] */
    /* JADX WARN: Type inference failed for: r0v4 */
    /* JADX WARN: Type inference failed for: r0v5, types: [java.util.List, java.util.List<com.gmodvr.flat.WorkshopJoinSync$Requirement>] */
    /* JADX WARN: Type inference failed for: r0v6 */
    /* JADX WARN: Type inference failed for: r0v7 */
    /* JADX WARN: Type inference failed for: r0v8 */
    public static List<Requirement> parse(String str) {
        Requirement requirement;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        String[] strArrSplit = (str == null ? "" : str).split(",");
        int length = strArrSplit.length;
        int i = 0;
        int i2 = 0;
        ?? EmptyList = linkedHashMap;
        while (i < length) {
            String[] strArrSplit2 = strArrSplit[i].trim().split(":", -1);
            boolean z = true;
            if (strArrSplit2.length == 1 || strArrSplit2.length == 3 || (strArrSplit2.length == 4 && strArrSplit2[3].matches("[01]"))) {
                try {
                    if (strArrSplit2[0].matches("[0-9]{1,20}")) {
                        long unsignedLong = Long.parseUnsignedLong(strArrSplit2[0]);
                        long j = strArrSplit2.length >= 3 ? Long.parseLong(strArrSplit2[1]) : 0L;
                        long j2 = strArrSplit2.length >= 3 ? Long.parseLong(strArrSplit2[2]) : 0L;
                        if (strArrSplit2.length != 4 || !strArrSplit2[3].equals("1")) {
                            z = false;
                        }
                        if (unsignedLong != 0 && j >= 0 && j <= SteamID.ACCOUNT_ID_MASK && j2 >= 0 && j2 <= SteamID.ACCOUNT_ID_MASK && ((requirement = (Requirement) EmptyList.get(Long.valueOf(unsignedLong))) == null || (!z && requirement.shared))) {
                            if (!z && (i2 = i2 + 1) > 10000) {
                                EmptyList = Collections.emptyList();
                                return EmptyList;
                            }
                            EmptyList.put(Long.valueOf(unsignedLong), new Requirement(unsignedLong, j, j2, z));
                        }
                    }
                } catch (NumberFormatException unused) {
                    continue;
                }
            }
            i++;
            EmptyList = EmptyList;
        }
        ArrayList arrayList = new ArrayList();
        for (Requirement requirement2 : EmptyList.values()) {
            if (!requirement2.shared) {
                arrayList.add(requirement2);
            }
        }
        for (Requirement requirement3 : EmptyList.values()) {
            if (requirement3.shared && arrayList.size() < 10000) {
                arrayList.add(requirement3);
            }
        }
        return arrayList;
    }

    public static void run(File file, List<Requirement> list, Backend backend, Progress progress) throws Exception {
        run(file, list, DEFAULT_BUDGET, backend, progress);
    }

    public static void run(File file, List<Requirement> list, long j, Backend backend, Progress progress) throws Exception {
        run(file, list, j, DEFAULT_SHARED_MILLIS, backend, progress);
    }

    /* JADX WARN: Code duplicated, block: B:184:0x048f  */
    /* JADX WARN: Code duplicated, block: B:186:0x0493  */
    /* JADX WARN: Code duplicated, block: B:220:0x054f  */
    /* JADX WARN: Code duplicated, block: B:272:0x0651  */
    /* JADX WARN: Code duplicated, block: B:318:0x0730  */
    /* JADX WARN: Code duplicated, block: B:319:0x0739  */
    /* JADX WARN: Code duplicated, block: B:321:0x073f  */
    /* JADX WARN: Code duplicated, block: B:322:0x0743  */
    public static void run(File file, List<Requirement> list, long j, long j2, final Backend backend, final Progress progress) throws Exception {
        String str;
        String str2;
        long j3;
        HashSet hashSet;
        String message;
        HashSet hashSet2;
        HashMap map;
        long j4;
        GmodAddons.Addon addonForJoin;
        long j5;
        progress = progress;
        String str3 = "workshop.json";
        String str4 = "required";
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Requirement requirement : list) {
            Requirement requirement2 = (Requirement) linkedHashMap.get(Long.valueOf(requirement.id));
            if (requirement2 == null || (requirement2.shared && !requirement.shared)) {
                linkedHashMap.put(Long.valueOf(requirement.id), requirement);
            }
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (Requirement requirement3 : linkedHashMap.values()) {
            (requirement3.shared ? arrayList2 : arrayList).add(Long.valueOf(requirement3.id));
        }
        HashMap map2 = new HashMap();
        for (GmodAddons.Addon addon : GmodAddons.listForJoin(file)) {
            map2.put(Long.valueOf(Long.parseUnsignedLong(addon.id)), addon);
        }
        long j6 = j <= 0 ? Long.MAX_VALUE : j;
        final WorkshopCollection.Fetch fetchPinnedGraph = pinnedGraph(linkedHashMap, map2, backend);
        final HashMap map3 = new HashMap();
        WorkshopCollection workshopCollection = new WorkshopCollection(GameContentProfile.GARRYSMOD, new WorkshopCollection.Fetch() { // from class: com.gmodvr.flat.WorkshopJoinSync.1
            @Override // com.gmodvr.flat.WorkshopCollection.Fetch
            public void check() throws Exception {
                backend.check();
            }

            @Override // com.gmodvr.flat.WorkshopCollection.Fetch
            public List<SteammessagesPublishedfileSteamclient.PublishedFileDetails> get(List<Long> list2) throws Exception {
                List<SteammessagesPublishedfileSteamclient.PublishedFileDetails> list3 = fetchPinnedGraph.get(list2);
                for (SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails : list3) {
                    map3.put(Long.valueOf(publishedFileDetails.getPublishedfileid()), publishedFileDetails);
                }
                return list3;
            }
        }, new SteamDownloads$$ExternalSyntheticLambda1(), new WorkshopCollection.Progress() { // from class: com.gmodvr.flat.WorkshopJoinSync$$ExternalSyntheticLambda2
            @Override // com.gmodvr.flat.WorkshopCollection.Progress
            public final void resolved(int i) {
                WorkshopJoinSync.lambda$run$0(progress, i);
            }
        });
        WorkshopQueue workshopQueue = arrayList.isEmpty() ? new WorkshopQueue("join", 0L, "Server Workshop content", false) : workshopCollection.resolveRequired(arrayList, "join");
        int size = workshopQueue.entries.size();
        if (arrayList2.isEmpty()) {
            str = "required";
            str2 = "workshop.json";
        } else {
            try {
                Iterator<Long> it = workshopCollection.resolveShared(arrayList2, workshopQueue).iterator();
                while (it.hasNext()) {
                    progress.skipped(Long.toUnsignedString(it.next().longValue()), "More Workshop items than one join handles");
                }
            } catch (InterruptedException e) {
                throw e;
            } catch (Exception e2) {
                backend.check();
                String simpleName = e2.getMessage() == null ? e2.getClass().getSimpleName() : e2.getMessage();
                Iterator it2 = arrayList2.iterator();
                while (it2.hasNext()) {
                    String str5 = str4;
                    String str6 = str3;
                    long jLongValue = ((Long) it2.next()).longValue();
                    if (workshopQueue.get(jLongValue) == null) {
                        progress.skipped(Long.toUnsignedString(jLongValue), simpleName);
                    }
                    str3 = str6;
                    str4 = str5;
                }
            }
            str = str4;
            str2 = str3;
            Iterator it3 = arrayList2.iterator();
            while (it3.hasNext()) {
                long jLongValue2 = ((Long) it3.next()).longValue();
                if (workshopQueue.get(jLongValue2) == null) {
                    progress.skipped(Long.toUnsignedString(jLongValue2), "Not a downloadable Garry's Mod addon");
                }
            }
        }
        ArrayList arrayList3 = new ArrayList(workshopQueue.entries.subList(0, size));
        List<WorkshopQueue.Entry> list2 = workshopQueue.entries;
        ArrayList<WorkshopQueue.Entry> arrayList4 = new ArrayList(list2.subList(size, list2.size()));
        final HashMap map4 = new HashMap();
        for (WorkshopQueue.Entry entry : arrayList4) {
            HashMap map5 = map3;
            GmodAddons.Addon addon2 = (GmodAddons.Addon) map2.get(Long.valueOf(entry.id));
            ArrayList arrayList5 = arrayList3;
            Requirement requirement4 = (Requirement) linkedHashMap.getOrDefault(Long.valueOf(entry.id), new Requirement(entry.id, 0L, 0L, true));
            Long lValueOf = Long.valueOf(entry.id);
            if (addon2 == null || addon2.conflict) {
                j5 = j6;
            } else {
                long j7 = requirement4.time;
                j5 = j6;
                if (j7 == 0) {
                    j7 = entry.time;
                }
                boolean z = matches(addon2, j7, requirement4.crc) || matches(addon2, entry.time, 0L);
                map4.put(lValueOf, Boolean.valueOf(z));
                map3 = map5;
                arrayList3 = arrayList5;
                j6 = j5;
            }
            map4.put(lValueOf, Boolean.valueOf(z));
            map3 = map5;
            arrayList3 = arrayList5;
            j6 = j5;
        }
        ArrayList arrayList6 = arrayList3;
        long j8 = j6;
        HashMap map6 = map3;
        arrayList4.sort(new Comparator() { // from class: com.gmodvr.flat.WorkshopJoinSync$$ExternalSyntheticLambda3
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return WorkshopJoinSync.lambda$run$1(map4, (WorkshopQueue.Entry) obj, (WorkshopQueue.Entry) obj2);
            }
        });
        HashSet hashSet3 = new HashSet();
        Iterator it4 = arrayList6.iterator();
        while (it4.hasNext()) {
            HashMap map7 = map6;
            SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails = (SteammessagesPublishedfileSteamclient.PublishedFileDetails) map7.get(Long.valueOf(((WorkshopQueue.Entry) it4.next()).id));
            if (publishedFileDetails != null && publishedFileDetails.getResult() == 1 && publishedFileDetails.getConsumerAppid() == 4000 && (publishedFileDetails.getFileType() == 0 || publishedFileDetails.getFileType() == 15)) {
                Iterator<SteammessagesPublishedfileSteamclient.PublishedFileDetails.Child> it5 = publishedFileDetails.getChildrenList().iterator();
                while (it5.hasNext()) {
                    hashSet3.add(Long.valueOf(it5.next().getPublishedfileid()));
                }
            }
            map6 = map7;
        }
        HashMap map8 = map6;
        ArrayList<WorkshopQueue.Entry> arrayList7 = arrayList6;
        arrayList7.addAll(arrayList4);
        Iterator it6 = arrayList7.iterator();
        long jMax = 0;
        while (it6.hasNext()) {
            jMax += Math.max(0L, ((WorkshopQueue.Entry) it6.next()).size);
            hashSet3 = hashSet3;
        }
        HashSet hashSet4 = hashSet3;
        progress.totalBytes(jMax);
        long jMin = j8;
        long jNanoTime = -1;
        final int i = 0;
        for (final WorkshopQueue.Entry entry2 : arrayList7) {
            backend.check();
            int i2 = i + 1;
            boolean z2 = i2 > size;
            StringBuilder sb = new StringBuilder();
            sb.append(z2 ? "Shared addon: " : "");
            sb.append(entry2.name());
            final String string = sb.toString();
            String unsignedString = Long.toUnsignedString(entry2.id);
            i = i2;
            jMin = jMin;
            final ArrayList arrayList8 = arrayList7;
            HashMap map9 = map2;
            size = size;
            HashMap map10 = map8;
            progress.status(i2, arrayList7.size(), "Checking " + string, 0L, 0L);
            try {
                try {
                    Requirement requirement5 = (Requirement) linkedHashMap.getOrDefault(Long.valueOf(entry2.id), new Requirement(entry2.id, 0L, 0L, z2));
                    if (!entry2.downloadable() && z2) {
                        progress.skipped(unsignedString, entry2.note);
                        linkedHashMap = linkedHashMap;
                        progress = progress;
                        str2 = str2;
                        str = str;
                        map9 = map9;
                        arrayList8 = arrayList8;
                        map = map10;
                        hashSet = hashSet4;
                        j3 = 0;
                    } else if (!entry2.downloadable()) {
                        try {
                            if (linkedHashMap.containsKey(Long.valueOf(entry2.id)) && requirement5.time == 0 && requirement5.crc == 0) {
                                hashSet2 = hashSet4;
                                try {
                                    if (!hashSet2.contains(Long.valueOf(entry2.id))) {
                                        progress.skipped(unsignedString, entry2.note);
                                        linkedHashMap = linkedHashMap;
                                        progress = progress;
                                        str2 = str2;
                                        arrayList8 = arrayList8;
                                        map = map10;
                                        j3 = 0;
                                        hashSet = hashSet2;
                                        str = str;
                                        map9 = map9;
                                    } else {
                                        throw new IOException(entry2.note);
                                    }
                                } catch (Exception e3) {
                                    e = e3;
                                    j3 = 0;
                                    hashSet = hashSet2;
                                    backend.check();
                                    if (e.getMessage() == null) {
                                        message = e.getClass().getSimpleName();
                                    } else {
                                        message = e.getMessage();
                                    }
                                    if (z2) {
                                        progress.skipped(unsignedString, message);
                                    } else {
                                        progress.failed(unsignedString, message);
                                    }
                                    progress = progress;
                                    arrayList7 = arrayList8;
                                    hashSet4 = hashSet;
                                    str2 = str2;
                                    map8 = map10;
                                    str = str;
                                    map2 = map9;
                                    linkedHashMap = linkedHashMap;
                                }
                            } else {
                                hashSet2 = hashSet4;
                                throw new IOException(entry2.note);
                            }
                        } catch (Exception e4) {
                            e = e4;
                            hashSet2 = hashSet4;
                        }
                        j3 = 0;
                        hashSet = hashSet2;
                        backend.check();
                        if (e.getMessage() == null) {
                            message = e.getClass().getSimpleName();
                        } else {
                            message = e.getMessage();
                        }
                        if (z2) {
                            progress.skipped(unsignedString, message);
                        } else {
                            progress.failed(unsignedString, message);
                        }
                        progress = progress;
                        arrayList7 = arrayList8;
                        hashSet4 = hashSet;
                        str2 = str2;
                        map8 = map10;
                        str = str;
                        map2 = map9;
                        linkedHashMap = linkedHashMap;
                    } else {
                        hashSet2 = hashSet4;
                        long j9 = requirement5.time;
                        boolean z3 = j9 != 0;
                        if (!z3) {
                            j9 = entry2.time;
                        }
                        try {
                            try {
                                GmodAddons.Addon addon3 = (GmodAddons.Addon) map9.get(Long.valueOf(entry2.id));
                                arrayList8 = arrayList8;
                                linkedHashMap = linkedHashMap;
                                str = str;
                                map9 = map9;
                                str2 = str2;
                                hashSet = hashSet2;
                                try {
                                    WorkshopIntegrity.Progress progress2 = new WorkshopIntegrity.Progress() { // from class: com.gmodvr.flat.WorkshopJoinSync$$ExternalSyntheticLambda4
                                        @Override // com.gmodvr.flat.WorkshopIntegrity.Progress
                                        public final void update(String str7, long j10, long j11) throws Exception {
                                            WorkshopJoinSync.lambda$run$2(backend, progress, i, arrayList8, string, str7, j10, j11);
                                        }
                                    };
                                    boolean z4 = (addon3 == null || addon3.conflict || !matches(addon3, j9, requirement5.crc)) ? false : true;
                                    if (z4 || !z3 || addon3 == null) {
                                        j3 = 0;
                                        if (!z4) {
                                            addon3 = null;
                                        }
                                    } else {
                                        try {
                                            if (addon3.conflict) {
                                                j3 = 0;
                                            } else {
                                                j3 = 0;
                                                try {
                                                    if (matches(addon3, entry2.time, 0L)) {
                                                        j9 = entry2.time;
                                                    }
                                                } catch (Exception e5) {
                                                    e = e5;
                                                    j3 = j3;
                                                    map10 = map10;
                                                    unsignedString = unsignedString;
                                                    backend.check();
                                                    if (e.getMessage() == null) {
                                                        message = e.getClass().getSimpleName();
                                                    } else {
                                                        message = e.getMessage();
                                                    }
                                                    if (z2) {
                                                        progress.skipped(unsignedString, message);
                                                    } else {
                                                        progress.failed(unsignedString, message);
                                                    }
                                                    progress = progress;
                                                    arrayList7 = arrayList8;
                                                    hashSet4 = hashSet;
                                                    str2 = str2;
                                                    map8 = map10;
                                                    str = str;
                                                    map2 = map9;
                                                    linkedHashMap = linkedHashMap;
                                                }
                                            }
                                            if (!z4) {
                                                addon3 = null;
                                            }
                                        } catch (Exception e6) {
                                            e = e6;
                                            j3 = 0;
                                        }
                                    }
                                    try {
                                        if (addon3 != null) {
                                            if (z2) {
                                                if (!WorkshopIntegrity.verifyQuick(addon3)) {
                                                }
                                                try {
                                                    map = map10;
                                                    try {
                                                        SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails2 = (SteammessagesPublishedfileSteamclient.PublishedFileDetails) map.get(Long.valueOf(entry2.id));
                                                        if (addon3.meta.optJSONArray(str) != null && publishedFileDetails2 != null) {
                                                            try {
                                                                if (Integer.toUnsignedLong(publishedFileDetails2.getTimeUpdated()) == j9) {
                                                                    JSONArray jSONArray = new JSONArray();
                                                                    Iterator<SteammessagesPublishedfileSteamclient.PublishedFileDetails.Child> it7 = publishedFileDetails2.getChildrenList().iterator();
                                                                    while (it7.hasNext()) {
                                                                        try {
                                                                            jSONArray.put(Long.toUnsignedString(it7.next().getPublishedfileid()));
                                                                        } catch (Exception e7) {
                                                                            e = e7;
                                                                            j3 = j3;
                                                                            map10 = map;
                                                                            unsignedString = unsignedString;
                                                                            backend.check();
                                                                            if (e.getMessage() == null) {
                                                                                message = e.getClass().getSimpleName();
                                                                            } else {
                                                                                message = e.getMessage();
                                                                            }
                                                                            if (z2) {
                                                                                progress.skipped(unsignedString, message);
                                                                            } else {
                                                                                progress.failed(unsignedString, message);
                                                                            }
                                                                            progress = progress;
                                                                            arrayList7 = arrayList8;
                                                                            hashSet4 = hashSet;
                                                                            str2 = str2;
                                                                            map8 = map10;
                                                                            str = str;
                                                                            map2 = map9;
                                                                            linkedHashMap = linkedHashMap;
                                                                        }
                                                                    }
                                                                    addon3.meta.put(str, jSONArray);
                                                                    File file2 = Files.createTempDirectory(addon3.folder.toPath().toAbsolutePath().getParent(), ".gmodvr-meta-", new FileAttribute[0]).toFile();
                                                                    try {
                                                                        GmodAddons.writeMeta(file2, addon3.meta);
                                                                        SteamFiles.move(new File(file2, str2), new File(addon3.folder, str2));
                                                                        SteamFiles.deleteTree(file2);
                                                                    } catch (Throwable th) {
                                                                        SteamFiles.deleteTree(file2);
                                                                        throw th;
                                                                    }
                                                                }
                                                            } catch (Exception e8) {
                                                                e = e8;
                                                            }
                                                        }
                                                        progress = progress;
                                                        j3 = j3;
                                                        unsignedString = unsignedString;
                                                        try {
                                                            progress.ready(unsignedString);
                                                        } catch (Exception e9) {
                                                            e = e9;
                                                            map10 = map;
                                                            str2 = str2;
                                                            str = str;
                                                            progress = progress;
                                                            map9 = map9;
                                                            jMin = jMin;
                                                            backend.check();
                                                            if (e.getMessage() == null) {
                                                                message = e.getClass().getSimpleName();
                                                            } else {
                                                                message = e.getMessage();
                                                            }
                                                            if (z2) {
                                                                progress.skipped(unsignedString, message);
                                                            } else {
                                                                progress.failed(unsignedString, message);
                                                            }
                                                            progress = progress;
                                                            arrayList7 = arrayList8;
                                                            hashSet4 = hashSet;
                                                            str2 = str2;
                                                            map8 = map10;
                                                            str = str;
                                                            map2 = map9;
                                                            linkedHashMap = linkedHashMap;
                                                        }
                                                    } catch (Exception e10) {
                                                        e = e10;
                                                        unsignedString = unsignedString;
                                                        map10 = map;
                                                        str2 = str2;
                                                        str = str;
                                                        progress = progress;
                                                        map9 = map9;
                                                        jMin = jMin;
                                                        backend.check();
                                                        if (e.getMessage() == null) {
                                                            message = e.getClass().getSimpleName();
                                                        } else {
                                                            message = e.getMessage();
                                                        }
                                                        if (z2) {
                                                            progress.skipped(unsignedString, message);
                                                        } else {
                                                            progress.failed(unsignedString, message);
                                                        }
                                                        progress = progress;
                                                        arrayList7 = arrayList8;
                                                        hashSet4 = hashSet;
                                                        str2 = str2;
                                                        map8 = map10;
                                                        str = str;
                                                        map2 = map9;
                                                        linkedHashMap = linkedHashMap;
                                                    }
                                                } catch (Exception e11) {
                                                    e = e11;
                                                    map = map10;
                                                }
                                            } else {
                                                if (!WorkshopIntegrity.verifyInstalled(addon3, progress2)) {
                                                }
                                                map = map10;
                                                SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails3 = (SteammessagesPublishedfileSteamclient.PublishedFileDetails) map.get(Long.valueOf(entry2.id));
                                                if (addon3.meta.optJSONArray(str) != null) {
                                                }
                                                progress = progress;
                                                j3 = j3;
                                                unsignedString = unsignedString;
                                                progress.ready(unsignedString);
                                            }
                                        }
                                        if (z2) {
                                            if (jNanoTime < j3) {
                                                jNanoTime = backend.nanoTime();
                                            }
                                            if (j2 <= j3) {
                                                throw new IOException("Shared addon downloads are off (cl_workshop_join_shared_seconds 0)");
                                            }
                                            try {
                                                if (backend.nanoTime() - jNanoTime > 1000000 * j2) {
                                                    throw new IOException("Not downloaded within this join's time limit for shared addons (cl_workshop_join_shared_seconds)");
                                                }
                                                jMin = jMin;
                                                if (entry2.size > jMin) {
                                                    throw new IOException(SteamDownloads.overBudget(entry2.size));
                                                }
                                            } catch (Exception e12) {
                                                e = e12;
                                                jMin = jMin;
                                            }
                                            str2 = str2;
                                            str = str;
                                            map9 = map9;
                                            backend.check();
                                            if (e.getMessage() == null) {
                                                message = e.getClass().getSimpleName();
                                            } else {
                                                message = e.getMessage();
                                            }
                                            if (z2) {
                                                progress.skipped(unsignedString, message);
                                            } else {
                                                progress.failed(unsignedString, message);
                                            }
                                            progress = progress;
                                            arrayList7 = arrayList8;
                                            hashSet4 = hashSet;
                                            str2 = str2;
                                            map8 = map10;
                                            str = str;
                                            map2 = map9;
                                            linkedHashMap = linkedHashMap;
                                        } else {
                                            jMin = jMin;
                                        }
                                        SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetailsOrElseThrow = backend.get(Collections.singletonList(Long.valueOf(entry2.id))).stream().filter(new Predicate() { // from class: com.gmodvr.flat.WorkshopJoinSync$$ExternalSyntheticLambda5
                                            @Override // java.util.function.Predicate
                                            public final boolean test(Object obj) {
                                                return WorkshopJoinSync.lambda$run$3(entry2, (SteammessagesPublishedfileSteamclient.PublishedFileDetails) obj);
                                            }
                                        }).findFirst().orElseThrow(new Supplier() { // from class: com.gmodvr.flat.WorkshopJoinSync$$ExternalSyntheticLambda6
                                            @Override // java.util.function.Supplier
                                            public final Object get() {
                                                return WorkshopJoinSync.lambda$run$4();
                                            }
                                        });
                                        if (publishedFileDetailsOrElseThrow.getResult() == 1) {
                                            str2 = str2;
                                            if (publishedFileDetailsOrElseThrow.getConsumerAppid() == 4000) {
                                                try {
                                                    long unsignedLong = Integer.toUnsignedLong(publishedFileDetailsOrElseThrow.getTimeUpdated());
                                                    if (publishedFileDetailsOrElseThrow.getFileSize() > jMin) {
                                                        throw new IOException(SteamDownloads.overBudget(publishedFileDetailsOrElseThrow.getFileSize()));
                                                    }
                                                    if (z3) {
                                                        try {
                                                            if (unsignedLong == requirement5.time) {
                                                                j4 = requirement5.crc;
                                                            } else {
                                                                j4 = 0;
                                                            }
                                                            map10 = map10;
                                                            progress = progress;
                                                            str = str;
                                                            try {
                                                                backend.install(publishedFileDetailsOrElseThrow, j4, jMin, progress2);
                                                                try {
                                                                    addonForJoin = GmodAddons.forJoin(file, unsignedString);
                                                                    if (addonForJoin == null && !addonForJoin.conflict) {
                                                                        j3 = 0;
                                                                        try {
                                                                            if (matches(addonForJoin, unsignedLong, 0L) && WorkshopIntegrity.verify(addonForJoin.folder, progress2)) {
                                                                                if (jMin != Util.VLI_MAX) {
                                                                                    jMin -= Math.min(jMin, Math.max(addonForJoin.size, publishedFileDetailsOrElseThrow.getFileSize()));
                                                                                }
                                                                                map9 = map9;
                                                                                try {
                                                                                    map9.put(Long.valueOf(entry2.id), addonForJoin);
                                                                                    progress.ready(unsignedString);
                                                                                } catch (Exception e13) {
                                                                                    e = e13;
                                                                                    backend.check();
                                                                                    if (e.getMessage() == null) {
                                                                                        message = e.getClass().getSimpleName();
                                                                                    } else {
                                                                                        message = e.getMessage();
                                                                                    }
                                                                                    if (z2) {
                                                                                        progress.skipped(unsignedString, message);
                                                                                    } else {
                                                                                        progress.failed(unsignedString, message);
                                                                                    }
                                                                                }
                                                                                progress = progress;
                                                                                arrayList7 = arrayList8;
                                                                                hashSet4 = hashSet;
                                                                                str2 = str2;
                                                                                map8 = map10;
                                                                                str = str;
                                                                                map2 = map9;
                                                                                linkedHashMap = linkedHashMap;
                                                                            }
                                                                        } catch (Exception e14) {
                                                                            e = e14;
                                                                            map9 = map9;
                                                                        }
                                                                    }
                                                                    throw new IOException("Installed addon does not match the downloaded content");
                                                                } catch (Exception e15) {
                                                                    e = e15;
                                                                    j3 = 0;
                                                                }
                                                            } catch (Exception e16) {
                                                                e = e16;
                                                            }
                                                        } catch (Exception e17) {
                                                            e = e17;
                                                            progress = progress;
                                                            map10 = map10;
                                                            str = str;
                                                            j3 = 0;
                                                            backend.check();
                                                            if (e.getMessage() == null) {
                                                                message = e.getClass().getSimpleName();
                                                            } else {
                                                                message = e.getMessage();
                                                            }
                                                            if (z2) {
                                                                progress.skipped(unsignedString, message);
                                                            } else {
                                                                progress.failed(unsignedString, message);
                                                            }
                                                            progress = progress;
                                                            arrayList7 = arrayList8;
                                                            hashSet4 = hashSet;
                                                            str2 = str2;
                                                            map8 = map10;
                                                            str = str;
                                                            map2 = map9;
                                                            linkedHashMap = linkedHashMap;
                                                        }
                                                    } else {
                                                        j4 = 0;
                                                        map10 = map10;
                                                        progress = progress;
                                                        str = str;
                                                        backend.install(publishedFileDetailsOrElseThrow, j4, jMin, progress2);
                                                        addonForJoin = GmodAddons.forJoin(file, unsignedString);
                                                        if (addonForJoin == null) {
                                                        }
                                                        throw new IOException("Installed addon does not match the downloaded content");
                                                    }
                                                } catch (Exception e18) {
                                                    e = e18;
                                                    str = str;
                                                }
                                            }
                                        }
                                        throw new IOException("Workshop item became unavailable; reconnect to retry");
                                    } catch (Exception e19) {
                                        e = e19;
                                        str2 = str2;
                                    }
                                    j3 = j3;
                                    map10 = map10;
                                    unsignedString = unsignedString;
                                } catch (Exception e20) {
                                    e = e20;
                                    progress = progress;
                                    str2 = str2;
                                    str = str;
                                    jMin = jMin;
                                    map10 = map10;
                                    unsignedString = unsignedString;
                                }
                            } catch (Exception e21) {
                                e = e21;
                                map9 = map9;
                                linkedHashMap = linkedHashMap;
                                unsignedString = unsignedString;
                                progress = progress;
                                str = str;
                                arrayList8 = arrayList8;
                                jMin = jMin;
                                map10 = map10;
                                j3 = 0;
                                hashSet = hashSet2;
                            }
                        } catch (Exception e22) {
                            e = e22;
                            j3 = 0;
                        }
                    }
                    map8 = map;
                    progress = progress;
                    arrayList7 = arrayList8;
                    hashSet4 = hashSet;
                    jMin = jMin;
                    str2 = str2;
                    map2 = map9;
                    linkedHashMap = linkedHashMap;
                    str = str;
                } catch (InterruptedException e23) {
                    throw e23;
                }
            } catch (Exception e24) {
                e = e24;
                linkedHashMap = linkedHashMap;
                unsignedString = unsignedString;
                progress = progress;
                str = str;
                map9 = map9;
                arrayList8 = arrayList8;
                jMin = jMin;
                map10 = map10;
                j3 = 0;
                str2 = str2;
                hashSet = hashSet4;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$run$0(Progress progress, int i) {
        progress.status(0, i, "Checking Workshop dependencies (" + i + " items)", 0L, 0L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$run$1(Map map, WorkshopQueue.Entry entry, WorkshopQueue.Entry entry2) {
        int iCompare = Boolean.compare(((Boolean) map.get(Long.valueOf(entry2.id))).booleanValue(), ((Boolean) map.get(Long.valueOf(entry.id))).booleanValue());
        return iCompare != 0 ? iCompare : Long.compare(entry.size, entry2.size);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$run$2(Backend backend, Progress progress, int i, List list, String str, String str2, long j, long j2) throws Exception {
        backend.check();
        progress.status(i, list.size(), "Verifying " + str, j, j2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$run$3(WorkshopQueue.Entry entry, SteammessagesPublishedfileSteamclient.PublishedFileDetails publishedFileDetails) {
        return publishedFileDetails.getPublishedfileid() == entry.id;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ IOException lambda$run$4() {
        return new IOException("Steam returned no details");
    }

    private static WorkshopCollection.Fetch pinnedGraph(final Map<Long, Requirement> map, final Map<Long, GmodAddons.Addon> map2, final Backend backend) {
        final HashSet hashSet = new HashSet();
        return new WorkshopCollection.Fetch() { // from class: com.gmodvr.flat.WorkshopJoinSync.2
            @Override // com.gmodvr.flat.WorkshopCollection.Fetch
            public void check() throws Exception {
                backend.check();
            }

            @Override // com.gmodvr.flat.WorkshopCollection.Fetch
            public List<SteammessagesPublishedfileSteamclient.PublishedFileDetails> get(List<Long> list) throws Exception {
                long jOptLong;
                ArrayList arrayList = new ArrayList();
                ArrayList arrayList2 = new ArrayList();
                for (Long l : list) {
                    long jLongValue = l.longValue();
                    check();
                    Requirement requirement = (Requirement) map.get(l);
                    GmodAddons.Addon addon = (GmodAddons.Addon) map2.get(l);
                    if (requirement != null) {
                        jOptLong = requirement.time;
                    } else {
                        jOptLong = (!hashSet.contains(l) || addon == null) ? 0L : addon.meta.optLong("time", 0L);
                    }
                    JSONArray jSONArrayOptJSONArray = addon == null ? null : addon.meta.optJSONArray("required");
                    if (addon != null && !addon.conflict && jOptLong <= SteamID.ACCOUNT_ID_MASK && jSONArrayOptJSONArray != null) {
                        if (WorkshopJoinSync.matches(addon, jOptLong, requirement == null ? 0L : requirement.crc)) {
                            SteammessagesPublishedfileSteamclient.PublishedFileDetails.Builder title = SteammessagesPublishedfileSteamclient.PublishedFileDetails.newBuilder().setPublishedfileid(jLongValue).setResult(1).setConsumerAppid(4000).setFileType(0).setTimeUpdated((int) jOptLong).setTitle(addon.title());
                            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                                String strOptString = jSONArrayOptJSONArray.optString(i, "");
                                try {
                                    if (!strOptString.matches("[0-9]{1,20}")) {
                                        throw new NumberFormatException();
                                    }
                                    long unsignedLong = Long.parseUnsignedLong(strOptString);
                                    if (unsignedLong == 0) {
                                        throw new NumberFormatException();
                                    }
                                    title.addChildrenBuilder().setPublishedfileid(unsignedLong);
                                    hashSet.add(Long.valueOf(unsignedLong));
                                    if (hashSet.size() > 10000) {
                                        throw new IOException("Server requires too many Workshop dependencies");
                                    }
                                } catch (NumberFormatException unused) {
                                    throw new IOException("Invalid cached Workshop dependencies; reinstall addon " + Long.toUnsignedString(jLongValue));
                                }
                            }
                            arrayList.add(title.build());
                        }
                    }
                    arrayList2.add(l);
                }
                if (!arrayList2.isEmpty()) {
                    arrayList.addAll(backend.get(arrayList2));
                }
                return arrayList;
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean matches(GmodAddons.Addon addon, long j, long j2) {
        return j > 0 && addon.meta.optLong("time", 0L) == j && (j2 == 0 || addon.meta.optLong("gma_crc", 0L) == j2);
    }

    public static List<Requirement> installedRemainder(File file, List<Requirement> list, Progress progress) throws Exception {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Requirement requirement : list) {
            linkedHashMap.merge(Long.valueOf(requirement.id), requirement, new BiFunction() { // from class: com.gmodvr.flat.WorkshopJoinSync$$ExternalSyntheticLambda0
                @Override // java.util.function.BiFunction
                public final Object apply(Object obj, Object obj2) {
                    return WorkshopJoinSync.lambda$installedRemainder$5((WorkshopJoinSync.Requirement) obj, (WorkshopJoinSync.Requirement) obj2);
                }
            });
        }
        ArrayList arrayList = new ArrayList();
        for (Requirement requirement2 : linkedHashMap.values()) {
            if (!requirement2.shared) {
                if (requirement2.time == 0) {
                    return null;
                }
                arrayList.add(Long.valueOf(requirement2.id));
            }
        }
        HashMap map = new HashMap();
        for (GmodAddons.Addon addon : GmodAddons.listForJoin(file)) {
            map.put(Long.valueOf(Long.parseUnsignedLong(addon.id)), addon);
        }
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        if (!verifyClosure(arrayList, linkedHashMap, map, false, linkedHashSet, list.size(), progress)) {
            return null;
        }
        ArrayList arrayList2 = new ArrayList();
        for (Requirement requirement3 : linkedHashMap.values()) {
            if (requirement3.shared && (requirement3.time == 0 || !verifyClosure(Collections.singletonList(Long.valueOf(requirement3.id)), linkedHashMap, map, true, linkedHashSet, list.size(), progress))) {
                arrayList2.add(requirement3);
            }
        }
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException();
        }
        Iterator it = linkedHashSet.iterator();
        while (it.hasNext()) {
            progress.ready(Long.toUnsignedString(((Long) it.next()).longValue()));
        }
        return arrayList2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Requirement lambda$installedRemainder$5(Requirement requirement, Requirement requirement2) {
        return (!requirement.shared || requirement2.shared) ? requirement : requirement2;
    }

    public static boolean useInstalled(File file, List<Requirement> list, Progress progress) throws Exception {
        List<Requirement> listInstalledRemainder = installedRemainder(file, list, progress);
        return listInstalledRemainder != null && listInstalledRemainder.isEmpty();
    }

    /* JADX WARN: Code duplicated, block: B:40:0x00fa  */
    /* JADX WARN: Code duplicated, block: B:46:0x0112 A[Catch: NumberFormatException -> 0x012d, TryCatch #0 {NumberFormatException -> 0x012d, blocks: (B:43:0x0109, B:46:0x0112, B:48:0x011c), top: B:60:0x0109 }] */
    /* JADX WARN: Code duplicated, block: B:48:0x011c A[Catch: NumberFormatException -> 0x012d, TRY_LEAVE, TryCatch #0 {NumberFormatException -> 0x012d, blocks: (B:43:0x0109, B:46:0x0112, B:48:0x011c), top: B:60:0x0109 }] */
    /* JADX WARN: Code duplicated, block: B:52:0x012a A[LOOP:1: B:38:0x00f4->B:52:0x012a, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:60:0x0109 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:73:0x0108 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:74:0x0111 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:75:0x0129 A[SYNTHETIC] */
    private static boolean verifyClosure(List<Long> list, Map<Long, Requirement> map, Map<Long, GmodAddons.Addon> map2, boolean z, Set<Long> set, final int i, final Progress progress) throws Exception {
        final GmodAddons.Addon addon;
        int i2;
        int i3;
        String strOptString;
        long unsignedLong;
        final ArrayDeque arrayDeque = new ArrayDeque(list);
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        HashSet hashSet = new HashSet(list);
        while (!arrayDeque.isEmpty()) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            Long l = (Long) arrayDeque.removeFirst();
            long jLongValue = l.longValue();
            if (!set.contains(l) && !linkedHashSet.contains(l)) {
                if (set.size() + linkedHashSet.size() < 10000 && (addon = map2.get(l)) != null && !addon.conflict) {
                    Requirement requirement = map.get(l);
                    if (requirement == null) {
                        requirement = new Requirement(jLongValue, addon.meta.optLong("time", 0L), 0L);
                    }
                    JSONArray jSONArrayOptJSONArray = addon.meta.optJSONArray("required");
                    if (jSONArrayOptJSONArray != null && matches(addon, requirement.time, requirement.crc)) {
                        final int size = set.size() + linkedHashSet.size() + 1;
                        progress.status(size, Math.max(i, arrayDeque.size() + size), "Verifying " + addon.title(), 0L, 0L);
                        if (z) {
                            if (!WorkshopIntegrity.verifyQuick(addon)) {
                                return false;
                            }
                            i2 = 10000;
                            linkedHashSet.add(l);
                            for (i3 = 0; i3 < jSONArrayOptJSONArray.length(); i3++) {
                                strOptString = jSONArrayOptJSONArray.optString(i3, "");
                                if (!strOptString.matches("[0-9]{1,20}")) {
                                    return false;
                                }
                                try {
                                    unsignedLong = Long.parseUnsignedLong(strOptString);
                                    if (unsignedLong == 0) {
                                        return false;
                                    }
                                    if (hashSet.add(Long.valueOf(unsignedLong))) {
                                        arrayDeque.addLast(Long.valueOf(unsignedLong));
                                    }
                                    if (hashSet.size() > i2) {
                                        return false;
                                    }
                                } catch (NumberFormatException unused) {
                                }
                            }
                        } else {
                            i2 = 10000;
                            if (!WorkshopIntegrity.verifyInstalled(addon, new WorkshopIntegrity.Progress() { // from class: com.gmodvr.flat.WorkshopJoinSync$$ExternalSyntheticLambda1
                                @Override // com.gmodvr.flat.WorkshopIntegrity.Progress
                                public final void update(String str, long j, long j2) throws Exception {
                                    WorkshopJoinSync.lambda$verifyClosure$6(progress, size, i, arrayDeque, addon, str, j, j2);
                                }
                            })) {
                                return false;
                            }
                            linkedHashSet.add(l);
                            while (i3 < jSONArrayOptJSONArray.length()) {
                                strOptString = jSONArrayOptJSONArray.optString(i3, "");
                                if (!strOptString.matches("[0-9]{1,20}")) {
                                    return false;
                                }
                                unsignedLong = Long.parseUnsignedLong(strOptString);
                                if (unsignedLong == 0) {
                                    return false;
                                }
                                if (hashSet.add(Long.valueOf(unsignedLong))) {
                                    arrayDeque.addLast(Long.valueOf(unsignedLong));
                                }
                                if (hashSet.size() > i2) {
                                    return false;
                                }
                            }
                        }
                    }
                }
                return false;
            }
        }
        set.addAll(linkedHashSet);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$verifyClosure$6(Progress progress, int i, int i2, Deque deque, GmodAddons.Addon addon, String str, long j, long j2) throws Exception {
        progress.status(i, Math.max(i2, deque.size() + i), "Verifying " + addon.title(), j, j2);
    }
}
