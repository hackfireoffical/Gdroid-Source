package com.gmodvr.flat;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.LruCache;
import android.widget.ImageView;
import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
final class AddonIcons {
    private static final int DISK_FILES_LIMIT = 4000;
    private static final long NONE_RETRY_SECONDS = 604800;
    private static final long OFFLINE_MILLIS = 300000;
    private static OkHttpClient http;
    private static LruCache<String, Bitmap> memory;
    private static volatile long offlineUntil;
    private static Map<String, Object[]> previews;
    private static AddonPreviewStore store;
    private final Map<String, List<ImageView>> bound;
    private volatile boolean closed;
    private final Context context;
    private final File dir;
    private final ExecutorService disk;
    private final Map<String, List<String>> downloads;
    private boolean lookupRunning;
    private final Map<String, List<String>> lookups;
    private final ExecutorService net;
    private final int size;
    private final Skin skin;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private volatile File userGame;
    private volatile boolean userGameKnown;
    private static final Set<String> settled = ConcurrentHashMap.newKeySet();
    private static final Set<String> noOwnIcon = ConcurrentHashMap.newKeySet();
    private static final Set<String> badPreview = ConcurrentHashMap.newKeySet();
    private static final Object previewsLock = new Object();

    public AddonIcons(Context context, Skin skin) {
        ExecutorService executorServiceNewFixedThreadPool = Executors.newFixedThreadPool(2, threads("addon-icons"));
        this.disk = executorServiceNewFixedThreadPool;
        this.net = Executors.newFixedThreadPool(3, threads("addon-previews"));
        this.bound = new HashMap();
        this.lookups = new HashMap();
        this.downloads = new HashMap();
        this.context = context.getApplicationContext();
        this.skin = skin;
        this.size = skin.dp(40.0f);
        this.dir = new File(context.getCacheDir(), "addon_icons");
        synchronized (AddonIcons.class) {
            try {
                if (memory == null) {
                    memory = new LruCache<String, Bitmap>((int) Math.min(Runtime.getRuntime().maxMemory() / 10, 50331648L)) { // from class: com.gmodvr.flat.AddonIcons.1
                        @Override // android.util.LruCache
                        public int sizeOf(String str, Bitmap bitmap) {
                            return bitmap.getByteCount();
                        }
                    };
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        executorServiceNewFixedThreadPool.execute(new Runnable() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.prune();
            }
        });
    }

    private AddonPreviewStore store() {
        AddonPreviewStore addonPreviewStore;
        synchronized (AddonIcons.class) {
            try {
                if (store == null) {
                    AddonPreviewStore addonPreviewStore2 = new AddonPreviewStore(new File(this.context.getNoBackupFilesDir(), "addon_previews"));
                    store = addonPreviewStore2;
                    addonPreviewStore2.adopt(this.dir);
                }
                addonPreviewStore = store;
            } catch (Throwable th) {
                throw th;
            }
        }
        return addonPreviewStore;
    }

    private File userGame() {
        if (!this.userGameKnown) {
            try {
                this.userGame = new File(Storage.root(this.context), "user/" + GameContentProfile.GARRYSMOD.gameDir);
            } catch (IOException | RuntimeException unused) {
                this.userGame = null;
            }
            this.userGameKnown = true;
        }
        return this.userGame;
    }

    public void close() {
        this.closed = true;
        this.disk.shutdownNow();
        this.net.shutdownNow();
        this.bound.clear();
    }

    public void forget() {
        this.bound.clear();
    }

    public ImageView addon(GmodAddons.Addon addon) {
        if (addon.builtin) {
            return view(this.context.getDrawable(R.drawable.ic_launcher), false);
        }
        String strTitle = addon.title();
        String strTileLabel = AddonIconSource.tileLabel(addon.meta, strTitle);
        ImageView imageViewView = view(tile(strTileLabel, AddonIconSource.hue(strTileLabel, strTitle), false), !addon.enabled || addon.conflict);
        String strOptString = addon.meta.optString("preview", "");
        bind(imageViewView, "addon:" + addon.kind + ":" + addon.id, AddonIconSource.workshopId(addon), AddonIconSource.allowedImage(strOptString) ? strOptString : "", addon.meta.optLong("time", 0L), addon);
        return imageViewView;
    }

    public ImageView collection(GmodAddons.Group group) {
        int size = group.addons.size();
        ImageView imageViewView = view(tile(size > 99 ? "99+" : String.valueOf(size), -1, true), group.enabled() == 0);
        bind(imageViewView, "collection:" + group.id, AddonIconSource.plausibleId(group.id) ? group.id : "", "", 0L, null);
        return imageViewView;
    }

    public ImageView tile(String str, boolean z) {
        return view(tile(str, AddonIconSource.hue(str, str), false), z);
    }

    private ImageView view(Drawable drawable, boolean z) {
        ImageView imageView = new ImageView(this.context);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setBackgroundColor(this.skin.RAISED);
        imageView.setImageDrawable(drawable);
        imageView.setImportantForAccessibility(2);
        if (z) {
            ColorMatrix colorMatrix = new ColorMatrix();
            colorMatrix.setSaturation(0.0f);
            imageView.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
            imageView.setImageAlpha(115);
        }
        return imageView;
    }

    private Drawable tile(String str, int i, boolean z) {
        return new Tile(str, i < 0 ? this.skin.RAISED : Color.HSVToColor(new float[]{i, 0.45f, 0.32f}), i < 0 ? -7497309 : Color.HSVToColor(new float[]{i, 0.3f, 0.96f}), z ? this.skin.EDGE : 0);
    }

    private void bind(ImageView imageView, final String str, final String str2, final String str3, final long j, final GmodAddons.Addon addon) {
        Bitmap bitmap = memory.get(str);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        }
        List<ImageView> list = this.bound.get(str);
        if (list == null) {
            Map<String, List<ImageView>> map = this.bound;
            ArrayList arrayList = new ArrayList();
            map.put(str, arrayList);
            list = arrayList;
        }
        list.add(imageView);
        if ((!settled.contains(str) || bitmap == null) && !this.closed) {
            if (!(str2.isEmpty() && addon == null) && list.size() <= 1) {
                try {
                    this.disk.execute(new Runnable() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda3
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$bind$1(str, str2, str3, j, addon);
                        }
                    });
                } catch (RejectedExecutionException unused) {
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$bind$1(final String str, final String str2, final String str3, final long j, final GmodAddons.Addon addon) {
        quietly(new Runnable() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$bind$0(str, str2, str3, j, addon);
            }
        });
    }

    private static void quietly(Runnable runnable) {
        try {
            runnable.run();
        } catch (OutOfMemoryError | RuntimeException unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: resolve, reason: merged with bridge method [inline-methods] */
    public void lambda$bind$0(String str, String str2, String str3, long j, GmodAddons.Addon addon) {
        if (str2.isEmpty()) {
            str3 = "";
        } else if (str3.isEmpty()) {
            str3 = knownPreview(str2, j);
        }
        if (str3 != null && !str3.isEmpty()) {
            Bitmap disk = readDisk(store().exact(str2, str3));
            if (disk == null) {
                disk = engineCopy(str2, str3);
            }
            if (disk != null) {
                deliver(str, disk, true);
                return;
            }
        }
        Bitmap disk2 = (str2.isEmpty() || (str3 != null && str3.isEmpty())) ? null : readDisk(store().any(str2));
        if (disk2 == null && addon != null && !addon.serverCache) {
            disk2 = ownIcon(addon);
        }
        if (disk2 != null) {
            deliver(str, disk2, false);
        }
        if (str3 == null) {
            lookup(str2, str);
        } else if (str3.isEmpty() || badPreview.contains(str2)) {
            settled.add(str);
        } else {
            download(str2, str3, str);
        }
    }

    private Bitmap engineCopy(String str, String str2) {
        File fileEngineCopy = AddonPreviewStore.engineCopy(userGame(), str2);
        if (fileEngineCopy == null) {
            return null;
        }
        try {
            Bitmap bitmapDecode = decode(Files.readAllBytes(fileEngineCopy.toPath()), true);
            if (bitmapDecode != null) {
                File file = store().file(str, str2);
                if (writeDisk(file, bitmapDecode, Bitmap.CompressFormat.JPEG)) {
                    store().stored(str, file);
                }
            }
            return bitmapDecode;
        } catch (IOException unused) {
            return null;
        }
    }

    private Bitmap ownIcon(GmodAddons.Addon addon) {
        String str = "own:" + addon.kind + ":" + addon.id + ":" + addon.folder.lastModified() + ":" + addon.size;
        Bitmap bitmap = memory.get(str);
        if (bitmap == null) {
            Set<String> set = noOwnIcon;
            if (!set.contains(str)) {
                File file = new File(this.dir, "own-" + hash(str) + ".png");
                File file2 = new File(this.dir, "own-" + hash(str) + ".none");
                if (file2.exists()) {
                    set.add(str);
                    return null;
                }
                Bitmap disk = readDisk(file);
                if (disk == null) {
                    disk = (Bitmap) AddonIconSource.find(addon.folder, new AddonIconSource.Decoder() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda4
                        @Override // com.gmodvr.flat.AddonIconSource.Decoder
                        public final Object decode(String str2, byte[] bArr) {
                            return this.f$0.lambda$ownIcon$2(str2, bArr);
                        }
                    });
                    if (disk != null) {
                        writeDisk(file, disk, Bitmap.CompressFormat.PNG);
                    } else {
                        set.add(str);
                        try {
                            this.dir.mkdirs();
                            file2.createNewFile();
                        } catch (IOException unused) {
                        }
                    }
                }
                if (disk != null) {
                    memory.put(str, disk);
                }
                return disk;
            }
        }
        return bitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ Bitmap lambda$ownIcon$2(String str, byte[] bArr) {
        return decode(bArr, false);
    }

    private String knownPreview(String str, long j) {
        synchronized (previewsLock) {
            try {
                Object[] objArr = previews().get(str);
                String str2 = null;
                if (objArr == null) {
                    return null;
                }
                String str3 = (String) objArr[0];
                long jLongValue = ((Long) objArr[1]).longValue();
                long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
                if (str3.isEmpty()) {
                    if (jCurrentTimeMillis - jLongValue <= NONE_RETRY_SECONDS) {
                        str2 = "";
                    }
                    return str2;
                }
                if (j <= jLongValue) {
                    str2 = str3;
                }
                return str2;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void lookup(String str, String str2) {
        if (offline()) {
            return;
        }
        synchronized (this.lookups) {
            try {
                List<String> list = this.lookups.get(str);
                if (list == null) {
                    Map<String, List<String>> map = this.lookups;
                    ArrayList arrayList = new ArrayList();
                    map.put(str, arrayList);
                    list = arrayList;
                }
                list.add(str2);
                if (this.lookupRunning) {
                    return;
                }
                this.lookupRunning = true;
                try {
                    this.net.execute(new Runnable() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$lookup$3();
                        }
                    });
                } catch (RejectedExecutionException unused) {
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$lookup$3() {
        quietly(new Runnable() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.runLookups();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runLookups() {
        try {
            Thread.sleep(150L);
            if (lookupBatches()) {
                return;
            }
            synchronized (this.lookups) {
                this.lookupRunning = false;
            }
        } catch (InterruptedException unused) {
            synchronized (this.lookups) {
                this.lookupRunning = false;
            }
        } catch (Throwable th) {
            synchronized (this.lookups) {
                this.lookupRunning = false;
                throw th;
            }
        }
    }

    private boolean lookupBatches() {
        while (!this.closed) {
            HashMap map = new HashMap();
            synchronized (this.lookups) {
                try {
                    Iterator<Map.Entry<String, List<String>>> it = this.lookups.entrySet().iterator();
                    while (it.hasNext() && map.size() < 100) {
                        Map.Entry<String, List<String>> next = it.next();
                        map.put(next.getKey(), next.getValue());
                        it.remove();
                    }
                    if (map.isEmpty()) {
                        this.lookupRunning = false;
                        return true;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            if (!offline()) {
                try {
                    Map<String, String> mapFetchDetails = fetchDetails(new ArrayList(map.keySet()));
                    long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
                    synchronized (previewsLock) {
                        try {
                            for (String str : map.keySet()) {
                                previews().put(str, new Object[]{mapFetchDetails.getOrDefault(str, ""), Long.valueOf(jCurrentTimeMillis)});
                            }
                            savePreviews();
                        } catch (Throwable th2) {
                            throw th2;
                        }
                    }
                    for (Map.Entry entry : map.entrySet()) {
                        String orDefault = mapFetchDetails.getOrDefault(entry.getKey(), "");
                        Bitmap disk = orDefault.isEmpty() ? null : readDisk(store().exact((String) entry.getKey(), orDefault));
                        for (String str2 : (List) entry.getValue()) {
                            if (orDefault.isEmpty()) {
                                settled.add(str2);
                            } else if (disk != null) {
                                deliver(str2, disk, true);
                            } else {
                                download((String) entry.getKey(), orDefault, str2);
                            }
                        }
                    }
                } catch (IOException unused) {
                    if (!this.closed && !Thread.currentThread().isInterrupted()) {
                        offlineUntil = SystemClock.elapsedRealtime() + OFFLINE_MILLIS;
                    }
                }
            }
        }
        return false;
    }

    private void download(final String str, final String str2, String str3) {
        if (offline()) {
            return;
        }
        synchronized (this.downloads) {
            try {
                List<String> list = this.downloads.get(str);
                if (list != null) {
                    list.add(str3);
                    return;
                }
                Map<String, List<String>> map = this.downloads;
                ArrayList arrayList = new ArrayList();
                map.put(str, arrayList);
                arrayList.add(str3);
                try {
                    this.net.execute(new Runnable() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$download$4(str2, str);
                        }
                    });
                } catch (RejectedExecutionException unused) {
                    synchronized (this.downloads) {
                        this.downloads.remove(str);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$download$4(String str, String str2) {
        List<String> listRemove;
        Bitmap bitmapDecode = null;
        try {
            bitmapDecode = decode(fetch(new Request.Builder().url(AddonIconSource.thumbnail(str, Math.max(128, this.size))).build()), true);
            if (bitmapDecode != null) {
                File file = store().file(str2, str);
                if (writeDisk(file, bitmapDecode, Bitmap.CompressFormat.JPEG)) {
                    store().stored(str2, file);
                }
            } else {
                badPreview.add(str2);
            }
        } catch (HttpStatus unused) {
            badPreview.add(str2);
        } catch (IOException unused2) {
            if (!this.closed && !Thread.currentThread().isInterrupted()) {
                offlineUntil = SystemClock.elapsedRealtime() + OFFLINE_MILLIS;
            }
        } catch (OutOfMemoryError | RuntimeException unused3) {
            badPreview.add(str2);
        }
        synchronized (this.downloads) {
            listRemove = this.downloads.remove(str2);
        }
        if (listRemove == null) {
            return;
        }
        for (String str3 : listRemove) {
            if (bitmapDecode != null) {
                deliver(str3, bitmapDecode, true);
            } else if (badPreview.contains(str2)) {
                settled.add(str3);
            }
        }
    }

    private void deliver(final String str, final Bitmap bitmap, boolean z) {
        memory.put(str, bitmap);
        if (z) {
            settled.add(str);
        }
        this.ui.post(new Runnable() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$deliver$5(str, bitmap);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$deliver$5(String str, Bitmap bitmap) {
        List<ImageView> list;
        if (this.closed || (list = this.bound.get(str)) == null) {
            return;
        }
        Iterator<ImageView> it = list.iterator();
        while (it.hasNext()) {
            it.next().setImageBitmap(bitmap);
        }
    }

    private static boolean offline() {
        return SystemClock.elapsedRealtime() < offlineUntil;
    }

    private Bitmap decode(byte[] bArr, boolean z) {
        int i;
        Bitmap bitmapDecodeByteArray;
        if (bArr.length >= 4 && bArr[0] == 86 && bArr[1] == 84 && bArr[2] == 70 && bArr[3] == 0) {
            try {
                VtfPreview vtfPreviewDecode = VtfPreview.decode(bArr);
                bitmapDecodeByteArray = Bitmap.createBitmap(vtfPreviewDecode.pixels, vtfPreviewDecode.width, vtfPreviewDecode.height, Bitmap.Config.ARGB_8888);
            } catch (IOException unused) {
                return null;
            }
        } else {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bArr, 0, bArr.length, options);
            int i2 = options.outWidth;
            if (i2 <= 0 || (i = options.outHeight) <= 0 || ((long) i2) * ((long) i) > 67108864) {
                return null;
            }
            int i3 = 1;
            while (true) {
                int i4 = i3 * 2;
                if (Math.min(options.outWidth, options.outHeight) / i4 < this.size) {
                    break;
                }
                i3 = i4;
            }
            options.inJustDecodeBounds = false;
            options.inSampleSize = i3;
            if (z) {
                options.inPreferredConfig = Bitmap.Config.RGB_565;
            }
            bitmapDecodeByteArray = BitmapFactory.decodeByteArray(bArr, 0, bArr.length, options);
            if (bitmapDecodeByteArray == null) {
                return null;
            }
        }
        int iMin = Math.min(bitmapDecodeByteArray.getWidth(), bitmapDecodeByteArray.getHeight());
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmapDecodeByteArray, (bitmapDecodeByteArray.getWidth() - iMin) / 2, (bitmapDecodeByteArray.getHeight() - iMin) / 2, iMin, iMin);
        int i5 = this.size;
        return iMin == i5 ? bitmapCreateBitmap : Bitmap.createScaledBitmap(bitmapCreateBitmap, i5, i5, true);
    }

    private Bitmap readDisk(File file) {
        if (file == null || !file.isFile()) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        if (file.getName().endsWith(".jpg")) {
            options.inPreferredConfig = Bitmap.Config.RGB_565;
        }
        Bitmap bitmapDecodeFile = BitmapFactory.decodeFile(file.getPath(), options);
        if (bitmapDecodeFile == null) {
            return bitmapDecodeFile;
        }
        if (bitmapDecodeFile.getWidth() == this.size && bitmapDecodeFile.getHeight() == this.size) {
            return bitmapDecodeFile;
        }
        int i = this.size;
        return Bitmap.createScaledBitmap(bitmapDecodeFile, i, i, true);
    }

    private boolean writeDisk(File file, Bitmap bitmap, Bitmap.CompressFormat compressFormat) {
        File parentFile = file.getParentFile();
        File file2 = null;
        try {
            if (!parentFile.isDirectory() && !parentFile.mkdirs()) {
                return false;
            }
            File fileCreateTempFile = File.createTempFile(file.getName(), ".part", parentFile);
            FileOutputStream fileOutputStream = new FileOutputStream(fileCreateTempFile);
            try {
                if (!bitmap.compress(compressFormat, 90, fileOutputStream)) {
                    throw new IOException("not encoded");
                }
                fileOutputStream.close();
                Files.move(fileCreateTempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
                return true;
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException | RuntimeException unused) {
            if (0 != 0) {
                file2.delete();
            }
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$prune$6(File file, String str) {
        return str.startsWith("own-");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void prune() {
        File[] fileArrListFiles = this.dir.listFiles(new FilenameFilter() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda6
            @Override // java.io.FilenameFilter
            public final boolean accept(File file, String str) {
                return AddonIcons.lambda$prune$6(file, str);
            }
        });
        if (fileArrListFiles == null || fileArrListFiles.length <= DISK_FILES_LIMIT) {
            return;
        }
        final long[] jArr = new long[fileArrListFiles.length];
        for (int i = 0; i < fileArrListFiles.length; i++) {
            jArr[i] = fileArrListFiles[i].lastModified();
        }
        int length = fileArrListFiles.length;
        Integer[] numArr = new Integer[length];
        for (int i2 = 0; i2 < length; i2++) {
            numArr[i2] = Integer.valueOf(i2);
        }
        Arrays.sort(numArr, new Comparator() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda7
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return AddonIcons.lambda$prune$7(jArr, (Integer) obj, (Integer) obj2);
            }
        });
        for (int i3 = 0; i3 < length / 2; i3++) {
            fileArrListFiles[numArr[i3].intValue()].delete();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$prune$7(long[] jArr, Integer num, Integer num2) {
        return Long.compare(jArr[num.intValue()], jArr[num2.intValue()]);
    }

    private Map<String, Object[]> previews() {
        Map<String, Object[]> map = previews;
        if (map != null) {
            return map;
        }
        previews = new HashMap();
        File file = new File(store().dir, "previews.json");
        try {
            if (file.isFile() && file.length() < 8388608) {
                JSONObject jSONObject = new JSONObject(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
                Iterator<String> itKeys = jSONObject.keys();
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray(next);
                    if (jSONArrayOptJSONArray != null && AddonIconSource.plausibleId(next)) {
                        String strOptString = jSONArrayOptJSONArray.optString(0, "");
                        Map<String, Object[]> map2 = previews;
                        if (!AddonIconSource.allowedImage(strOptString)) {
                            strOptString = "";
                        }
                        map2.put(next, new Object[]{strOptString, Long.valueOf(jSONArrayOptJSONArray.optLong(1, 0L))});
                    }
                }
            }
        } catch (IOException | JSONException unused) {
        }
        return previews;
    }

    private void savePreviews() {
        JSONObject jSONObject = new JSONObject();
        try {
            for (Map.Entry<String, Object[]> entry : previews.entrySet()) {
                jSONObject.put(entry.getKey(), new JSONArray().put(entry.getValue()[0]).put(entry.getValue()[1]));
            }
            File file = store().dir;
            if (file.isDirectory() || file.mkdirs()) {
                File file2 = new File(file, "previews.json.part");
                Files.write(file2.toPath(), jSONObject.toString().getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                Files.move(file2.toPath(), new File(file, "previews.json").toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | JSONException unused) {
        }
    }

    public static final class HttpStatus extends IOException {
        public HttpStatus(int i) {
            super("HTTP " + i);
        }
    }

    private static synchronized OkHttpClient http() {
        try {
            if (http == null) {
                OkHttpClient.Builder builder = new OkHttpClient.Builder();
                TimeUnit timeUnit = TimeUnit.SECONDS;
                http = builder.connectTimeout(10L, timeUnit).readTimeout(15L, timeUnit).callTimeout(30L, timeUnit).followRedirects(false).followSslRedirects(false).build();
            }
        } catch (Throwable th) {
            throw th;
        }
        return http;
    }

    private static Map<String, String> fetchDetails(List<String> list) throws IOException {
        try {
            return AddonIconSource.previews(new String(fetch(new Request.Builder().url("https://api.steampowered.com/ISteamRemoteStorage/GetPublishedFileDetails/v1/").post(RequestBody.create(AddonIconSource.detailsRequest(list), MediaType.get("application/x-www-form-urlencoded"))).build()), StandardCharsets.UTF_8));
        } catch (JSONException e) {
            throw new IOException("Steam returned malformed Workshop details", e);
        }
    }

    public static Response executePreview(Call call) throws IOException {
        try {
            return call.execute();
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
                InterruptedIOException interruptedIOException = new InterruptedIOException("Preview request interrupted");
                interruptedIOException.initCause(e);
                throw interruptedIOException;
            }
            if (e instanceof IOException) {
                throw ((IOException) e);
            }
            if (e instanceof RuntimeException) {
                throw ((RuntimeException) e);
            }
            throw new IOException("Preview request failed", e);
        }
    }

    /* JADX WARN: Code duplicated, block: B:44:0x0079 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private static byte[] fetch(Request request) throws IOException {
        Response responseExecutePreview = executePreview(http().newCall(request));
        try {
            ResponseBody responseBodyBody = responseExecutePreview.body();
            if (!responseExecutePreview.isSuccessful() || responseBodyBody == null) {
                throw new HttpStatus(responseExecutePreview.code());
            }
            if (responseBodyBody.contentLength() > 4194304) {
                throw new HttpStatus(413);
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            InputStream inputStreamByteStream = responseBodyBody.byteStream();
            try {
                byte[] bArr = new byte[Enums.EProtoAppType.k_EAppTypeSeries_VALUE];
                do {
                    int i = inputStreamByteStream.read(bArr);
                    if (i != -1) {
                        byteArrayOutputStream.write(bArr, 0, i);
                    } else {
                        inputStreamByteStream.close();
                        byte[] byteArray = byteArrayOutputStream.toByteArray();
                        responseExecutePreview.close();
                        return byteArray;
                    }
                    if (responseExecutePreview != null) {
                        try {
                            responseExecutePreview.close();
                        } catch (Throwable th) {
                            th.addSuppressed(th);
                        }
                    }
                    throw th;
                } while (byteArrayOutputStream.size() <= 4194304);
                throw new HttpStatus(413);
            } catch (Throwable th2) {
                if (inputStreamByteStream != null) {
                    try {
                        inputStreamByteStream.close();
                    } catch (Throwable th3) {
                        th2.addSuppressed(th3);
                    }
                }
                throw th2;
            }
        } catch (Throwable th4) {
            if (responseExecutePreview != null) {
                responseExecutePreview.close();
            }
            throw th4;
        }
    }

    private static String hash(String str) {
        return AddonPreviewStore.hash(str);
    }

    private static ThreadFactory threads(final String str) {
        return new ThreadFactory() { // from class: com.gmodvr.flat.AddonIcons$$ExternalSyntheticLambda10
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                return AddonIcons.lambda$threads$8(str, runnable);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Thread lambda$threads$8(String str, Runnable runnable) {
        Thread thread = new Thread(runnable, str);
        thread.setDaemon(true);
        thread.setPriority(2);
        return thread;
    }

    public static final class Tile extends Drawable {
        private int alpha;
        private final int fill;
        private final int ink;
        private final String label;
        private final Paint paint;
        private final int stack;

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        public Tile(String str, int i, int i2, int i3) {
            Paint paint = new Paint(1);
            this.paint = paint;
            this.alpha = 255;
            this.label = str;
            this.fill = i;
            this.ink = i2;
            this.stack = i3;
            paint.setTypeface(Typeface.create(Skin.MONO, 1));
            paint.setTextAlign(Paint.Align.CENTER);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float fWidth = bounds.width();
            float fHeight = bounds.height();
            float f = bounds.left;
            float f2 = bounds.top;
            if (this.stack != 0) {
                float fRound = Math.round(0.14f * fWidth);
                this.paint.setColor(this.stack);
                this.paint.setAlpha((Color.alpha(this.stack) * this.alpha) / 255);
                float f3 = f + fWidth;
                float f4 = f2 + fHeight;
                canvas.drawRect(f + fRound, f2, f3, f4 - fRound, this.paint);
                this.paint.setColor(this.fill);
                this.paint.setAlpha((Color.alpha(this.fill) * this.alpha) / 255);
                f2 += fRound;
                canvas.drawRect(f, f2, f3 - fRound, f4, this.paint);
                fWidth -= fRound;
                fHeight -= fRound;
            } else {
                this.paint.setColor(this.fill);
                this.paint.setAlpha((Color.alpha(this.fill) * this.alpha) / 255);
                canvas.drawRect(f, f2, f + fWidth, f2 + fHeight, this.paint);
            }
            this.paint.setColor(this.ink);
            this.paint.setAlpha((Color.alpha(this.ink) * this.alpha) / 255);
            this.paint.setLetterSpacing(this.label.length() > 1 ? 0.04f : 0.0f);
            float f5 = (this.label.length() <= 1 ? 0.5f : 0.34f) * fHeight;
            this.paint.setTextSize(f5);
            float fMeasureText = this.paint.measureText(this.label);
            if (fMeasureText > fWidth * 0.8f) {
                this.paint.setTextSize(((f5 * fWidth) * 0.8f) / fMeasureText);
            }
            Paint.FontMetrics fontMetrics = this.paint.getFontMetrics();
            canvas.drawText(this.label, f + (fWidth / 2.0f), (f2 + (fHeight / 2.0f)) - ((fontMetrics.ascent + fontMetrics.descent) / 2.0f), this.paint);
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
            this.alpha = i;
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
            this.paint.setColorFilter(colorFilter);
            invalidateSelf();
        }
    }
}
