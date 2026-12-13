package com.gmodvr.flat;

import in.dragonbra.javasteam.types.ChunkData;
import in.dragonbra.javasteam.types.FileData;
import in.dragonbra.javasteam.util.Adler32;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.bouncycastle.pqc.jcajce.spec.McElieceCCA2KeyGenParameterSpec;
import org.tukaani.xz.common.Util;

/* JADX INFO: loaded from: classes.dex */
final class SteamTransfer implements AutoCloseable {
    static final int MAX_PARALLEL_CHUNKS = 4;
    private static final int PARALLEL_FILES = 4;
    static final long SLOT_HEAP_BYTES = 12582912;
    private final Semaphore chunkSlots;
    private final ExecutorService chunks;
    private final int parallelChunks;

    public interface Progress {
        void advance(long j, String str) throws Exception;
    }

    public interface Source {
        byte[] fetch(ChunkData chunkData) throws Exception;
    }

    public SteamTransfer() {
        this(Runtime.getRuntime().maxMemory());
    }

    public SteamTransfer(long j) {
        int iChunkSlots = chunkSlots(j);
        this.parallelChunks = iChunkSlots;
        this.chunks = Executors.newFixedThreadPool(iChunkSlots);
        this.chunkSlots = new Semaphore(iChunkSlots, true);
    }

    public static int chunkSlots(long j) {
        if (j <= 0 || j == Util.VLI_MAX) {
            return 4;
        }
        return (int) Math.max(1L, Math.min(4L, (j / 4) / SLOT_HEAP_BYTES));
    }

    public int parallelChunks() {
        return this.parallelChunks;
    }

    public static final class Request {
        final FileData data;
        final String name;
        final Source source;

        public Request(String str, FileData fileData, Source source) {
            this.name = str;
            this.data = fileData;
            this.source = source;
        }
    }

    public void download(final File file, Iterable<Request> iterable, final Progress progress) throws Exception {
        ExecutorService executorServiceNewFixedThreadPool = Executors.newFixedThreadPool(4);
        ExecutorCompletionService executorCompletionService = new ExecutorCompletionService(executorServiceNewFixedThreadPool);
        HashSet hashSet = new HashSet();
        final Object obj = new Object();
        final Progress progress2 = new Progress() { // from class: com.gmodvr.flat.SteamTransfer$$ExternalSyntheticLambda0
            @Override // com.gmodvr.flat.SteamTransfer.Progress
            public final void advance(long j, String str) throws Exception {
                SteamTransfer.lambda$download$0(obj, progress, j, str);
            }
        };
        boolean z = false;
        try {
            Iterator<Request> it = iterable.iterator();
            while (true) {
                if (it.hasNext() || !hashSet.isEmpty()) {
                    while (it.hasNext() && hashSet.size() < 4) {
                        if (Thread.currentThread().isInterrupted()) {
                            throw new InterruptedException();
                        }
                        final Request next = it.next();
                        hashSet.add(executorCompletionService.submit(new Callable() { // from class: com.gmodvr.flat.SteamTransfer$$ExternalSyntheticLambda1
                            @Override // java.util.concurrent.Callable
                            public final Object call() {
                                return this.f$0.lambda$download$1(file, next, progress2);
                            }
                        }));
                    }
                    Future futureTake = executorCompletionService.take();
                    hashSet.remove(futureTake);
                    result(futureTake);
                } else {
                    Iterator it2 = hashSet.iterator();
                    while (it2.hasNext()) {
                        ((Future) it2.next()).cancel(true);
                    }
                    executorServiceNewFixedThreadPool.shutdownNow();
                    while (!executorServiceNewFixedThreadPool.isTerminated()) {
                        try {
                            executorServiceNewFixedThreadPool.awaitTermination(1L, TimeUnit.SECONDS);
                        } catch (InterruptedException unused) {
                            z = true;
                        }
                    }
                    if (z) {
                        Thread.currentThread().interrupt();
                    }
                    if (Thread.currentThread().isInterrupted()) {
                        throw new InterruptedException();
                    }
                    return;
                }
            }
        } catch (Throwable th) {
            Iterator it3 = hashSet.iterator();
            while (it3.hasNext()) {
                ((Future) it3.next()).cancel(true);
            }
            executorServiceNewFixedThreadPool.shutdownNow();
            while (!executorServiceNewFixedThreadPool.isTerminated()) {
                try {
                    executorServiceNewFixedThreadPool.awaitTermination(1L, TimeUnit.SECONDS);
                } catch (InterruptedException unused2) {
                    z = true;
                }
            }
            if (z) {
                Thread.currentThread().interrupt();
                throw th;
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$download$0(Object obj, Progress progress, long j, String str) throws Exception {
        synchronized (obj) {
            try {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException();
                }
                progress.advance(j, str);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ Void lambda$download$1(File file, Request request, Progress progress) throws Exception {
        download(file, request.name, request.data, request.source, progress);
        return null;
    }

    private static <T> T result(Future<T> future) throws Exception {
        try {
            return future.get();
        } catch (ExecutionException e) {
            if (e.getCause() instanceof Exception) {
                throw ((Exception) e.getCause());
            }
            if (e.getCause() instanceof Error) {
                throw ((Error) e.getCause());
            }
            throw e;
        }
    }

    public static final class Downloaded {
        final byte[] bytes;
        final ChunkData chunk;

        public Downloaded(ChunkData chunkData, byte[] bArr) {
            this.chunk = chunkData;
            this.bytes = bArr;
        }
    }

    public void download(File file, String str, FileData fileData, Source source, final Progress progress) throws Exception {
        validate(fileData);
        File fileInside = SteamFiles.inside(file, str);
        SteamFiles.mkdir(fileInside.getParentFile());
        if (SteamFiles.matches(fileInside, fileData.getTotalSize(), fileData.getFileHash())) {
            progress.advance(fileData.getTotalSize(), str);
            return;
        }
        File fileInside2 = SteamFiles.inside(file, str + ".steam-" + SteamFiles.hex(fileData.getFileHash()) + ".part");
        final long[] jArr = {0};
        for (int i = 0; i < 2; i++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            final long[] jArr2 = {0};
            writePartial(fileInside2, str, fileData, source, new Progress() { // from class: com.gmodvr.flat.SteamTransfer$$ExternalSyntheticLambda4
                @Override // com.gmodvr.flat.SteamTransfer.Progress
                public final void advance(long j, String str2) throws Exception {
                    SteamTransfer.lambda$download$2(jArr2, progress, jArr, j, str2);
                }
            });
            if (SteamFiles.matches(fileInside2, fileData.getTotalSize(), fileData.getFileHash())) {
                SteamFiles.move(fileInside2, fileInside);
                return;
            }
            Files.deleteIfExists(fileInside2.toPath());
        }
        throw new IOException("Steam file failed SHA-1 verification after a fresh download: " + str + ". Resume to retry. If it keeps failing, report this filename.");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$download$2(long[] jArr, Progress progress, long[] jArr2, long j, String str) throws Exception {
        long j2 = jArr[0] + j;
        jArr[0] = j2;
        progress.advance(Math.max(0L, j2 - jArr2[0]), str);
        jArr2[0] = Math.max(jArr2[0], jArr[0]);
    }

    /* JADX WARN: Code duplicated, block: B:102:0x00e2 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:37:0x00c8 A[Catch: all -> 0x007a, TryCatch #4 {all -> 0x007a, blocks: (B:8:0x0029, B:9:0x0046, B:11:0x004c, B:14:0x0053, B:25:0x007e, B:27:0x0084, B:29:0x008c, B:31:0x0096, B:33:0x00aa, B:35:0x00c0, B:36:0x00c4, B:37:0x00c8, B:39:0x00ce, B:43:0x00e5, B:48:0x00f7, B:49:0x00fc, B:40:0x00d6, B:53:0x0107, B:56:0x010e, B:58:0x0118, B:64:0x0143, B:72:0x017f, B:73:0x0184, B:74:0x0185, B:75:0x019b, B:50:0x00fd, B:51:0x0102, B:59:0x011b, B:61:0x012b, B:63:0x0135, B:68:0x0154, B:69:0x0178, B:70:0x0179, B:71:0x017e), top: B:91:0x0029, outer: #3, inners: #2 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x00ce A[Catch: all -> 0x007a, TryCatch #4 {all -> 0x007a, blocks: (B:8:0x0029, B:9:0x0046, B:11:0x004c, B:14:0x0053, B:25:0x007e, B:27:0x0084, B:29:0x008c, B:31:0x0096, B:33:0x00aa, B:35:0x00c0, B:36:0x00c4, B:37:0x00c8, B:39:0x00ce, B:43:0x00e5, B:48:0x00f7, B:49:0x00fc, B:40:0x00d6, B:53:0x0107, B:56:0x010e, B:58:0x0118, B:64:0x0143, B:72:0x017f, B:73:0x0184, B:74:0x0185, B:75:0x019b, B:50:0x00fd, B:51:0x0102, B:59:0x011b, B:61:0x012b, B:63:0x0135, B:68:0x0154, B:69:0x0178, B:70:0x0179, B:71:0x017e), top: B:91:0x0029, outer: #3, inners: #2 }] */
    /* JADX WARN: Code duplicated, block: B:40:0x00d6 A[Catch: all -> 0x007a, TRY_LEAVE, TryCatch #4 {all -> 0x007a, blocks: (B:8:0x0029, B:9:0x0046, B:11:0x004c, B:14:0x0053, B:25:0x007e, B:27:0x0084, B:29:0x008c, B:31:0x0096, B:33:0x00aa, B:35:0x00c0, B:36:0x00c4, B:37:0x00c8, B:39:0x00ce, B:43:0x00e5, B:48:0x00f7, B:49:0x00fc, B:40:0x00d6, B:53:0x0107, B:56:0x010e, B:58:0x0118, B:64:0x0143, B:72:0x017f, B:73:0x0184, B:74:0x0185, B:75:0x019b, B:50:0x00fd, B:51:0x0102, B:59:0x011b, B:61:0x012b, B:63:0x0135, B:68:0x0154, B:69:0x0178, B:70:0x0179, B:71:0x017e), top: B:91:0x0029, outer: #3, inners: #2 }] */
    /* JADX WARN: Code duplicated, block: B:85:0x01b0 A[LOOP:3: B:83:0x01aa->B:85:0x01b0, LOOP_END] */
    private void writePartial(File file, String str, FileData fileData, final Source source, Progress progress) throws Exception {
        Iterator it;
        long length = file.isFile() ? file.length() : 0L;
        ExecutorCompletionService executorCompletionService = new ExecutorCompletionService(this.chunks);
        HashSet hashSet = new HashSet();
        boolean z = true;
        try {
            RandomAccessFile randomAccessFile = new RandomAccessFile(file, "rw");
            try {
                randomAccessFile.setLength(fileData.getTotalSize());
                ArrayList arrayList = new ArrayList(fileData.getChunks());
                arrayList.sort(Comparator.comparingLong(new SteamTransfer$$ExternalSyntheticLambda2()));
                int i = 0;
                while (true) {
                    if (i >= arrayList.size() && hashSet.isEmpty()) {
                        randomAccessFile.getFD().sync();
                        randomAccessFile.close();
                        Iterator it2 = hashSet.iterator();
                        while (it2.hasNext()) {
                            ((Future) it2.next()).cancel(z);
                            this.chunkSlots.release();
                        }
                        return;
                    }
                    while (true) {
                        if (i >= arrayList.size() || hashSet.size() >= this.parallelChunks) {
                            break;
                        }
                        if (Thread.currentThread().isInterrupted()) {
                            throw new InterruptedException();
                        }
                        final ChunkData chunkData = (ChunkData) arrayList.get(i);
                        if (chunkData.getOffset() + ((long) chunkData.getUncompressedLength()) <= length) {
                            int uncompressedLength = chunkData.getUncompressedLength();
                            byte[] bArr = new byte[uncompressedLength];
                            randomAccessFile.seek(chunkData.getOffset());
                            randomAccessFile.readFully(bArr);
                            if (matchesChunk(chunkData, bArr)) {
                                progress.advance(uncompressedLength, str);
                            } else {
                                if (hashSet.isEmpty()) {
                                    if (!this.chunkSlots.tryAcquire(0L, TimeUnit.SECONDS)) {
                                        break;
                                    }
                                } else {
                                    this.chunkSlots.acquire();
                                }
                                try {
                                    hashSet.add(executorCompletionService.submit(new Callable() { // from class: com.gmodvr.flat.SteamTransfer$$ExternalSyntheticLambda3
                                        @Override // java.util.concurrent.Callable
                                        public final Object call() {
                                            return SteamTransfer.lambda$writePartial$3(chunkData, source);
                                        }
                                    }));
                                } catch (Error | RuntimeException e) {
                                    this.chunkSlots.release();
                                    throw e;
                                }
                            }
                        } else {
                            if (hashSet.isEmpty()) {
                                if (!this.chunkSlots.tryAcquire(0L, TimeUnit.SECONDS)) {
                                    break;
                                    break;
                                }
                            } else {
                                this.chunkSlots.acquire();
                            }
                            hashSet.add(executorCompletionService.submit(new Callable() { // from class: com.gmodvr.flat.SteamTransfer$$ExternalSyntheticLambda3
                                @Override // java.util.concurrent.Callable
                                public final Object call() {
                                    return SteamTransfer.lambda$writePartial$3(chunkData, source);
                                }
                            }));
                        }
                        i++;
                    }
                    if (!hashSet.isEmpty()) {
                        Future futurePoll = executorCompletionService.poll(15L, TimeUnit.MINUTES);
                        if (futurePoll == null) {
                            throw new TimeoutException("Steam chunk download timed out: " + str);
                        }
                        hashSet.remove(futurePoll);
                        try {
                            Downloaded downloaded = (Downloaded) result(futurePoll);
                            if (Thread.currentThread().isInterrupted()) {
                                throw new InterruptedException();
                            }
                            if (!matchesChunk(downloaded.chunk, downloaded.bytes)) {
                                throw new IOException("Steam chunk failed integrity verification: " + str + " at byte " + downloaded.chunk.getOffset());
                            }
                            randomAccessFile.seek(downloaded.chunk.getOffset());
                            randomAccessFile.write(downloaded.bytes);
                            this.chunkSlots.release();
                            progress.advance(downloaded.bytes.length, str);
                        } catch (Throwable th) {
                            this.chunkSlots.release();
                            throw th;
                        }
                        it = hashSet.iterator();
                        while (it.hasNext()) {
                            ((Future) it.next()).cancel(true);
                            this.chunkSlots.release();
                        }
                        throw th;
                    }
                    z = true;
                }
            } catch (Throwable th2) {
                try {
                    randomAccessFile.close();
                    throw th2;
                } catch (Throwable th3) {
                    th2.addSuppressed(th3);
                    throw th2;
                }
            }
        } catch (Throwable th4) {
            it = hashSet.iterator();
            while (it.hasNext()) {
                ((Future) it.next()).cancel(true);
                this.chunkSlots.release();
            }
            throw th4;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Downloaded lambda$writePartial$3(ChunkData chunkData, Source source) throws Exception {
        return new Downloaded(chunkData, source.fetch(chunkData));
    }

    public static boolean matchesChunk(ChunkData chunkData, byte[] bArr) throws NoSuchAlgorithmException {
        return bArr != null && bArr.length == chunkData.getUncompressedLength() && Adler32.calculate(bArr) == chunkData.getChecksum() && MessageDigest.isEqual(MessageDigest.getInstance(McElieceCCA2KeyGenParameterSpec.SHA1).digest(bArr), chunkData.getChunkID());
    }

    public static void validate(FileData fileData) throws IOException {
        long jAddExact = 0;
        if (fileData.getTotalSize() < 0 || fileData.getFileHash().length != 20) {
            throw new IOException("Invalid Steam file metadata");
        }
        ArrayList<ChunkData> arrayList = new ArrayList(fileData.getChunks());
        arrayList.sort(Comparator.comparingLong(new SteamTransfer$$ExternalSyntheticLambda2()));
        for (ChunkData chunkData : arrayList) {
            if (chunkData.getOffset() != jAddExact || chunkData.getUncompressedLength() <= 0 || chunkData.getUncompressedLength() > 16777216 || chunkData.getCompressedLength() <= 0 || chunkData.getCompressedLength() > 16777216 || chunkData.getChunkID() == null || chunkData.getChunkID().length != 20) {
                throw new IOException("Invalid Steam chunk layout");
            }
            jAddExact = Math.addExact(jAddExact, chunkData.getUncompressedLength());
        }
        if (jAddExact != fileData.getTotalSize()) {
            throw new IOException("Steam chunks do not cover the file");
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.chunks.shutdownNow();
    }
}
