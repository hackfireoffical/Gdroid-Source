package com.sourcevrport.platform;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import in.dragonbra.javasteam.enums.EClientPersonaStateFlag;
import in.dragonbra.javasteam.enums.EFriendRelationship;
import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.steam.handlers.steamfriends.SteamFriends;
import in.dragonbra.javasteam.steam.handlers.steamfriends.callback.FriendsListCallback;
import in.dragonbra.javasteam.steam.handlers.steamfriends.callback.PersonaStateCallback;
import in.dragonbra.javasteam.types.SteamID;
import in.dragonbra.javasteam.util.compat.Consumer;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class GModSteamPersona {
    static final int BATCH = 32;
    static final long BATCH_INTERVAL_MS = 1000;
    static final String DEFAULT_AVATAR_HASH = "fef49e7fa7e1997310d705b2a6158ff8dc1cdfeb";
    static final int FULL = 184;
    static final long IDLE_EXIT_MS = 30000;
    static final int MAX_DECODE_DIM = 1024;
    static final int MAX_DOWNLOAD_BYTES = 262144;
    static final int MAX_ENTRIES = 160;
    static final int MAX_PENDING = 256;
    static final int MEDIUM = 64;
    static final long STEAMID64_BASE = 76561197960265728L;
    static final int TIMEOUT_MS = 8000;
    private static long serial;
    private static GModSteamSession subscribed;
    private static Thread worker;
    private static final Object lock = new Object();
    private static final LinkedHashMap<Long, Entry> entries = new LinkedHashMap<>(16, 0.75f, true);
    private static final ArrayDeque<Long> pending = new ArrayDeque<>();
    private static final LinkedHashSet<Long> changed = new LinkedHashSet<>();
    private static final ArrayList<Closeable> subscriptions = new ArrayList<>();

    public static boolean isRemoteIndividual(long j) {
        long j2 = j - STEAMID64_BASE;
        return j2 > 0 && j2 < 2147483648L;
    }

    public static final class Entry {
        byte[] full;
        boolean fullFailed;
        String hash;
        byte[] medium;
        boolean mediumFailed;
        String name;
        boolean sent;
        boolean wantFull;

        private Entry() {
        }
    }

    private GModSteamPersona() {
    }

    public static boolean available() {
        return GModSteamSession.live() != null;
    }

    public static void request(long j, boolean z) {
        if (isRemoteIndividual(j)) {
            Object obj = lock;
            synchronized (obj) {
                try {
                    LinkedHashMap<Long, Entry> linkedHashMap = entries;
                    Entry entry = linkedHashMap.get(Long.valueOf(j));
                    if (entry == null) {
                        entry = new Entry();
                        linkedHashMap.put(Long.valueOf(j), entry);
                        trim();
                    }
                    entry.wantFull |= z;
                    entry.mediumFailed = false;
                    if (z) {
                        entry.fullFailed = false;
                    }
                    if (entry.name == null || entry.hash == null) {
                        entry.sent = false;
                        ArrayDeque<Long> arrayDeque = pending;
                        if (!arrayDeque.contains(Long.valueOf(j)) && arrayDeque.size() < 256) {
                            arrayDeque.add(Long.valueOf(j));
                        }
                    } else {
                        markChanged(j);
                    }
                    startWorker();
                    obj.notifyAll();
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    public static long serial() {
        long j;
        synchronized (lock) {
            j = serial;
        }
        return j;
    }

    public static long[] changed() {
        long[] jArr;
        synchronized (lock) {
            try {
                LinkedHashSet<Long> linkedHashSet = changed;
                jArr = new long[linkedHashSet.size()];
                Iterator<Long> it = linkedHashSet.iterator();
                int i = 0;
                while (it.hasNext()) {
                    jArr[i] = it.next().longValue();
                    i++;
                }
                changed.clear();
            } catch (Throwable th) {
                throw th;
            }
        }
        return jArr;
    }

    public static String name(long j) {
        String str;
        synchronized (lock) {
            Entry entry = entries.get(Long.valueOf(j));
            str = entry == null ? null : entry.name;
        }
        return str;
    }

    public static int relationship(long j) {
        GModSteamSession gModSteamSessionLive = GModSteamSession.live();
        if (gModSteamSessionLive != null && isRemoteIndividual(j)) {
            try {
                SteamFriends steamFriends = (SteamFriends) gModSteamSessionLive.client.getHandler(SteamFriends.class);
                if (steamFriends == null) {
                    return -1;
                }
                EFriendRelationship friendRelationship = steamFriends.getFriendRelationship(new SteamID(j));
                if (friendRelationship == null) {
                    return 0;
                }
                return friendRelationship.code();
            } catch (Exception unused) {
            }
        }
        return -1;
    }

    public static byte[] avatar(long j, int i) {
        synchronized (lock) {
            try {
                Entry entry = entries.get(Long.valueOf(j));
                byte[] bArr = null;
                if (entry == null) {
                    return null;
                }
                if (i == FULL) {
                    bArr = entry.full;
                } else if (i == 64) {
                    bArr = entry.medium;
                }
                return bArr;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static void reset() {
        synchronized (lock) {
            try {
                entries.clear();
                pending.clear();
                changed.clear();
                serial++;
                unsubscribe();
                Thread thread = worker;
                if (thread != null) {
                    thread.interrupt();
                }
                worker = null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private static void startWorker() {
        Thread thread = worker;
        if (thread == null || !thread.isAlive()) {
            Thread thread2 = new Thread(new Runnable() { // from class: com.sourcevrport.platform.GModSteamPersona$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    GModSteamPersona.run();
                }
            }, "GMod Steam persona");
            worker = thread2;
            thread2.setDaemon(true);
            worker.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:100:0x0180, code lost:
    
        throw r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:101:0x0181, code lost:
    
        if (r15 != null) goto L144;
     */
    /* JADX WARN: Code restructure failed: missing block: B:102:0x0183, code lost:
    
        r0 = fetch(avatarUrl(r15, r2));
     */
    /* JADX WARN: Code restructure failed: missing block: B:103:0x018b, code lost:
    
        if (r2 != false) goto L104;
     */
    /* JADX WARN: Code restructure failed: missing block: B:104:0x018d, code lost:
    
        r1 = com.sourcevrport.platform.GModSteamPersona.FULL;
     */
    /* JADX WARN: Code restructure failed: missing block: B:105:0x0190, code lost:
    
        r1 = 64;
     */
    /* JADX WARN: Code restructure failed: missing block: B:106:0x0192, code lost:
    
        r10 = decode(r0, r1);
     */
    /* JADX WARN: Code restructure failed: missing block: B:108:0x0198, code lost:
    
        monitor-enter(com.sourcevrport.platform.GModSteamPersona.lock);
     */
    /* JADX WARN: Code restructure failed: missing block: B:109:0x0199, code lost:
    
        r0 = com.sourcevrport.platform.GModSteamPersona.entries.get(java.lang.Long.valueOf(r16));
     */
    /* JADX WARN: Code restructure failed: missing block: B:110:0x01a5, code lost:
    
        if (r0 != null) goto L111;
     */
    /* JADX WARN: Code restructure failed: missing block: B:113:0x01af, code lost:
    
        if (r2 != false) goto L114;
     */
    /* JADX WARN: Code restructure failed: missing block: B:114:0x01b1, code lost:
    
        r0.full = r10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:115:0x01b3, code lost:
    
        if (r10 == null) goto L116;
     */
    /* JADX WARN: Code restructure failed: missing block: B:116:0x01b5, code lost:
    
        r11 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:117:0x01b7, code lost:
    
        r11 = r7;
     */
    /* JADX WARN: Code restructure failed: missing block: B:118:0x01b8, code lost:
    
        r0.fullFailed = r11;
     */
    /* JADX WARN: Code restructure failed: missing block: B:119:0x01bb, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:121:0x01bd, code lost:
    
        r0.medium = r10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:122:0x01bf, code lost:
    
        if (r10 == null) goto L123;
     */
    /* JADX WARN: Code restructure failed: missing block: B:123:0x01c1, code lost:
    
        r11 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:124:0x01c3, code lost:
    
        r11 = r7;
     */
    /* JADX WARN: Code restructure failed: missing block: B:125:0x01c4, code lost:
    
        r0.mediumFailed = r11;
     */
    /* JADX WARN: Code restructure failed: missing block: B:126:0x01c6, code lost:
    
        if (r10 != null) goto L127;
     */
    /* JADX WARN: Code restructure failed: missing block: B:127:0x01c8, code lost:
    
        markChanged(r16);
     */
    /* JADX WARN: Code restructure failed: missing block: B:131:0x01ce, code lost:
    
        throw r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:132:0x01cf, code lost:
    
        r0 = r8;
     */
    /* JADX WARN: Code restructure failed: missing block: B:75:0x0113, code lost:
    
        if (r12 == null) goto L82;
     */
    /* JADX WARN: Code restructure failed: missing block: B:77:0x0119, code lost:
    
        if (r12.isEmpty() != false) goto L82;
     */
    /* JADX WARN: Code restructure failed: missing block: B:78:0x011b, code lost:
    
        if (r6 == null) goto L82;
     */
    /* JADX WARN: Code restructure failed: missing block: B:79:0x011d, code lost:
    
        r0 = (in.dragonbra.javasteam.steam.handlers.steamfriends.SteamFriends) r6.client.getHandler(in.dragonbra.javasteam.steam.handlers.steamfriends.SteamFriends.class);
     */
    /* JADX WARN: Code restructure failed: missing block: B:80:0x0127, code lost:
    
        if (r0 == null) goto L82;
     */
    /* JADX WARN: Code restructure failed: missing block: B:81:0x0129, code lost:
    
        r0.requestFriendInfo(r12, in.dragonbra.javasteam.enums.EClientPersonaStateFlag.code(java.util.EnumSet.of(in.dragonbra.javasteam.enums.EClientPersonaStateFlag.PlayerName, in.dragonbra.javasteam.enums.EClientPersonaStateFlag.Presence)));
     */
    /* JADX WARN: Code restructure failed: missing block: B:82:0x0138, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:84:0x013c, code lost:
    
        monitor-enter(com.sourcevrport.platform.GModSteamPersona.lock);
     */
    /* JADX WARN: Code restructure failed: missing block: B:85:0x013d, code lost:
    
        r0 = r12.iterator();
     */
    /* JADX WARN: Code restructure failed: missing block: B:88:0x0147, code lost:
    
        r3 = (in.dragonbra.javasteam.types.SteamID) r0.next();
        r6 = com.sourcevrport.platform.GModSteamPersona.entries.get(java.lang.Long.valueOf(r3.convertToUInt64()));
     */
    /* JADX WARN: Code restructure failed: missing block: B:89:0x015d, code lost:
    
        if (r6 != null) goto L177;
     */
    /* JADX WARN: Code restructure failed: missing block: B:90:0x015f, code lost:
    
        r6.sent = false;
        r6 = com.sourcevrport.platform.GModSteamPersona.pending;
     */
    /* JADX WARN: Code restructure failed: missing block: B:91:0x016a, code lost:
    
        if (r6.size() < 256) goto L176;
     */
    /* JADX WARN: Code restructure failed: missing block: B:92:0x016c, code lost:
    
        r6.add(java.lang.Long.valueOf(r3.convertToUInt64()));
     */
    /* JADX WARN: Code restructure failed: missing block: B:93:0x0178, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:96:0x017c, code lost:
    
        r7 = false;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void run() {
        ArrayList arrayList;
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = 0;
        while (!Thread.currentThread().isInterrupted()) {
            GModSteamSession gModSteamSessionLive = GModSteamSession.live();
            synchronized (lock) {
                try {
                    if (worker != Thread.currentThread()) {
                        return;
                    }
                    if (gModSteamSessionLive != subscribed) {
                        unsubscribe();
                        if (gModSteamSessionLive != null) {
                            subscribe(gModSteamSessionLive);
                        }
                    }
                    long jCurrentTimeMillis2 = System.currentTimeMillis();
                    byte[] bArrDecode = null;
                    if (gModSteamSessionLive == null || pending.isEmpty() || jCurrentTimeMillis2 - j < BATCH_INTERVAL_MS) {
                        arrayList = null;
                    } else {
                        ArrayList arrayList2 = new ArrayList();
                        while (true) {
                            ArrayDeque<Long> arrayDeque = pending;
                            if (arrayDeque.isEmpty() || arrayList2.size() >= 32) {
                                break;
                            }
                            Long lPoll = arrayDeque.poll();
                            long jLongValue = lPoll.longValue();
                            Entry entry = entries.get(lPoll);
                            if (entry != null && !entry.sent) {
                                entry.sent = true;
                                arrayList2.add(new SteamID(jLongValue));
                            }
                        }
                        arrayList = arrayList2;
                        j = jCurrentTimeMillis2;
                    }
                    Iterator<Map.Entry<Long, Entry>> it = entries.entrySet().iterator();
                    String str = null;
                    boolean z = false;
                    long jLongValue2 = 0;
                    while (it.hasNext() && str == null) {
                        Map.Entry<Long, Entry> next = it.next();
                        Entry value = next.getValue();
                        if (value.hash != null) {
                            if (value.medium == null && !value.mediumFailed) {
                                jLongValue2 = next.getKey().longValue();
                                str = value.hash;
                                z = false;
                            } else if (value.wantFull && value.full == null && !value.fullFailed) {
                                jLongValue2 = next.getKey().longValue();
                                str = value.hash;
                                z = true;
                            }
                        }
                    }
                    boolean z2 = (pending.isEmpty() || gModSteamSessionLive == null) ? false : true;
                    if (arrayList == null && str == null) {
                        if (!z2 && jCurrentTimeMillis2 - jCurrentTimeMillis > IDLE_EXIT_MS) {
                            unsubscribe();
                            worker = null;
                            return;
                        } else {
                            try {
                                lock.wait(250L);
                            } catch (InterruptedException unused) {
                                return;
                            }
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    private static void subscribe(GModSteamSession gModSteamSession) {
        subscribed = gModSteamSession;
        ArrayList<Closeable> arrayList = subscriptions;
        arrayList.add(gModSteamSession.callbacks.subscribe(PersonaStateCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModSteamPersona$$ExternalSyntheticLambda0
            @Override // in.dragonbra.javasteam.util.compat.Consumer
            public final void accept(Object obj) {
                GModSteamPersona.onPersona((PersonaStateCallback) obj);
            }
        }));
        arrayList.add(gModSteamSession.callbacks.subscribe(FriendsListCallback.class, new Consumer() { // from class: com.sourcevrport.platform.GModSteamPersona$$ExternalSyntheticLambda1
            @Override // in.dragonbra.javasteam.util.compat.Consumer
            public final void accept(Object obj) {
                GModSteamPersona.lambda$subscribe$0((FriendsListCallback) obj);
            }
        }));
        for (Map.Entry<Long, Entry> entry : entries.entrySet()) {
            Entry value = entry.getValue();
            if (value.name == null || value.hash == null) {
                ArrayDeque<Long> arrayDeque = pending;
                if (!arrayDeque.contains(entry.getKey()) && arrayDeque.size() < 256) {
                    value.sent = false;
                    arrayDeque.add(entry.getKey());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$subscribe$0(FriendsListCallback friendsListCallback) {
        synchronized (lock) {
            try {
                Iterator<Long> it = entries.keySet().iterator();
                while (it.hasNext()) {
                    markChanged(it.next().longValue());
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private static void unsubscribe() {
        Iterator<Closeable> it = subscriptions.iterator();
        while (it.hasNext()) {
            try {
                it.next().close();
            } catch (IOException unused) {
            }
        }
        subscriptions.clear();
        subscribed = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:31:0x0076  */
    public static void onPersona(PersonaStateCallback personaStateCallback) {
        boolean z;
        if (personaStateCallback == null || personaStateCallback.getFriendId() == null) {
            return;
        }
        long jConvertToUInt64 = personaStateCallback.getFriendId().convertToUInt64();
        Object obj = lock;
        synchronized (obj) {
            try {
                Entry entry = entries.get(Long.valueOf(jConvertToUInt64));
                if (entry == null) {
                    return;
                }
                EnumSet<EClientPersonaStateFlag> statusFlags = personaStateCallback.getStatusFlags();
                String name = personaStateCallback.getName();
                boolean z2 = true;
                if (name == null || name.isEmpty() || (!(statusFlags == null || statusFlags.contains(EClientPersonaStateFlag.PlayerName)) || name.equals(entry.name))) {
                    z = false;
                } else {
                    entry.name = name;
                    z = true;
                }
                if (statusFlags == null || statusFlags.contains(EClientPersonaStateFlag.Presence)) {
                    String strAvatarHash = avatarHash(personaStateCallback.getAvatarHash());
                    if (strAvatarHash.equals(entry.hash)) {
                        z2 = z;
                    } else {
                        entry.hash = strAvatarHash;
                        entry.medium = null;
                        entry.full = null;
                        entry.mediumFailed = false;
                        entry.fullFailed = false;
                    }
                } else {
                    z2 = z;
                }
                if (z2) {
                    markChanged(jConvertToUInt64);
                    obj.notifyAll();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private static void markChanged(long j) {
        changed.add(Long.valueOf(j));
        serial++;
    }

    private static void trim() {
        Iterator<Long> it = entries.keySet().iterator();
        while (entries.size() > MAX_ENTRIES && it.hasNext()) {
            Long next = it.next();
            it.remove();
            pending.remove(next);
            changed.remove(next);
        }
    }

    public static byte[] fetch(String str) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        try {
            httpURLConnection.setConnectTimeout(TIMEOUT_MS);
            httpURLConnection.setReadTimeout(TIMEOUT_MS);
            httpURLConnection.setUseCaches(false);
            if (httpURLConnection.getResponseCode() != 200) {
                throw new IOException("avatar unavailable");
            }
            long contentLengthLong = httpURLConnection.getContentLengthLong();
            if (contentLengthLong > 262144) {
                throw new IOException("avatar too large");
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(contentLengthLong > 0 ? (int) contentLengthLong : Enums.EProtoAppType.k_EAppTypeSeries_VALUE);
                byte[] bArr = new byte[Enums.EProtoAppType.k_EAppTypeMusicAlbum_VALUE];
                while (true) {
                    int i = inputStream.read(bArr);
                    if (i != -1) {
                        if (byteArrayOutputStream.size() + i > MAX_DOWNLOAD_BYTES) {
                            throw new IOException("avatar too large");
                        }
                        byteArrayOutputStream.write(bArr, 0, i);
                    } else {
                        byte[] byteArray = byteArrayOutputStream.toByteArray();
                        inputStream.close();
                        httpURLConnection.disconnect();
                        return byteArray;
                    }
                }
            } catch (Throwable th) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Throwable th3) {
            httpURLConnection.disconnect();
            throw th3;
        }
    }

    public static byte[] decode(byte[] bArr, int i) {
        int i2;
        if (bArr != null && bArr.length != 0) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bArr, 0, bArr.length, options);
            int i3 = options.outWidth;
            if (i3 > 0 && (i2 = options.outHeight) > 0 && i3 <= 1024 && i2 <= 1024) {
                BitmapFactory.Options options2 = new BitmapFactory.Options();
                options2.inPreferredConfig = Bitmap.Config.ARGB_8888;
                Bitmap bitmapDecodeByteArray = BitmapFactory.decodeByteArray(bArr, 0, bArr.length, options2);
                if (bitmapDecodeByteArray == null) {
                    return null;
                }
                if (bitmapDecodeByteArray.getWidth() != i || bitmapDecodeByteArray.getHeight() != i) {
                    Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmapDecodeByteArray, i, i, true);
                    if (bitmapCreateScaledBitmap != bitmapDecodeByteArray) {
                        bitmapDecodeByteArray.recycle();
                    }
                    bitmapDecodeByteArray = bitmapCreateScaledBitmap;
                }
                int[] iArr = new int[i * i];
                bitmapDecodeByteArray.getPixels(iArr, 0, i, 0, 0, i, i);
                bitmapDecodeByteArray.recycle();
                return toRGBA(iArr);
            }
        }
        return null;
    }

    public static byte[] toRGBA(int[] iArr) {
        byte[] bArr = new byte[iArr.length * 4];
        for (int i = 0; i < iArr.length; i++) {
            int i2 = iArr[i];
            int i3 = i * 4;
            bArr[i3] = (byte) (i2 >> 16);
            bArr[i3 + 1] = (byte) (i2 >> 8);
            bArr[i3 + 2] = (byte) i2;
            bArr[i3 + 3] = (byte) (i2 >>> 24);
        }
        return bArr;
    }

    public static String avatarHash(byte[] bArr) {
        if (bArr == null || bArr.length != 20) {
            return DEFAULT_AVATAR_HASH;
        }
        StringBuilder sb = new StringBuilder(40);
        int length = bArr.length;
        boolean z = true;
        for (int i = 0; i < length; i++) {
            byte b = bArr[i];
            z &= b == 0;
            sb.append(Character.forDigit((b >> 4) & 15, 16));
            sb.append(Character.forDigit(b & 15, 16));
        }
        if (z) {
            return DEFAULT_AVATAR_HASH;
        }
        return sb.toString();
    }

    public static String avatarUrl(String str, boolean z) {
        if (str == null || !str.matches("[0-9a-f]{40}")) {
            throw new IllegalArgumentException("bad avatar hash");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("https://avatars.steamstatic.com/");
        sb.append(str);
        sb.append(z ? "_full.jpg" : "_medium.jpg");
        return sb.toString();
    }
}
