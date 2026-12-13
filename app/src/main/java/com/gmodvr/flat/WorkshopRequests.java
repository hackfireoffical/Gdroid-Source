package com.gmodvr.flat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bouncycastle.i18n.MessageBundle;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
final class WorkshopRequests {
    static final int MAX_FINISHED = 20;
    static final int MAX_WAITING = 200;
    private static final Map<String, WorkshopRequests> OPEN = new HashMap();
    private final File file;
    private int revision;
    private final List<Request> waiting = new ArrayList();
    private final List<Finished> finished = new ArrayList();

    public enum Placement {
        ALREADY,
        RESUME,
        START,
        WAIT,
        WAIT_THEN_START_FIRST
    }

    public static final class Request {
        final String disabled;
        final String key;
        final String language;
        final String profile;
        final String title;
        final String workshop;

        public Request(String str, String str2, String str3, String str4, String str5, String str6) {
            this.key = (str == null || str.isEmpty()) ? UUID.randomUUID().toString() : str;
            this.profile = WorkshopRequests.nonNull(str2);
            this.workshop = WorkshopRequests.nonNull(str3);
            this.language = (str4 == null || str4.isEmpty()) ? "english" : str4;
            this.title = WorkshopRequests.nonNull(str5).trim();
            this.disabled = WorkshopRequests.nonNull(str6);
        }

        public Request(String str, String str2, String str3, String str4, String str5) {
            this(null, str, str2, str3, str4, str5);
        }

        public String name() {
            if (!this.title.isEmpty()) {
                return this.title;
            }
            int length = this.workshop.isEmpty() ? 0 : this.workshop.split(",").length;
            if (length > 1) {
                return length + " Workshop items";
            }
            return "Workshop item " + this.workshop;
        }

        public boolean same(String str, String str2) {
            return this.profile.equals(str) && this.workshop.equals(str2);
        }

        public JSONObject toJson() throws JSONException {
            return new JSONObject().put("key", this.key).put("profile", this.profile).put("workshop", this.workshop).put("language", this.language).put(MessageBundle.TITLE_ENTRY, this.title).put("disabled", this.disabled);
        }

        public static Request fromJson(JSONObject jSONObject) throws JSONException {
            return new Request(jSONObject.optString("key", ""), jSONObject.getString("profile"), jSONObject.getString("workshop"), jSONObject.optString("language", "english"), jSONObject.optString(MessageBundle.TITLE_ENTRY, ""), jSONObject.optString("disabled", ""));
        }
    }

    public static final class Finished {
        final String disabled;
        final String key;
        final String language;
        final String message;
        final boolean ok;
        final String profile;
        final String retry;
        final String title;

        public Finished(String str, String str2, String str3, boolean z, String str4, String str5, String str6, String str7) {
            this.key = (str == null || str.isEmpty()) ? UUID.randomUUID().toString() : str;
            this.title = WorkshopRequests.nonNull(str2);
            this.message = WorkshopRequests.nonNull(str3);
            this.ok = z;
            this.profile = WorkshopRequests.nonNull(str4);
            this.retry = WorkshopRequests.nonNull(str5);
            this.disabled = WorkshopRequests.nonNull(str6);
            this.language = (str7 == null || str7.isEmpty()) ? "english" : str7;
        }

        public Finished(String str, String str2, boolean z, String str3, String str4, String str5, String str6) {
            this(null, str, str2, z, str3, str4, str5, str6);
        }

        public Request retryRequest() {
            String str = this.profile;
            String str2 = this.retry;
            return new Request(str, str2, this.language, this.title, WorkshopRequests.keep(this.disabled, str2));
        }

        public JSONObject toJson() throws JSONException {
            return new JSONObject().put("key", this.key).put(MessageBundle.TITLE_ENTRY, this.title).put("message", this.message).put("ok", this.ok).put("profile", this.profile).put("retry", this.retry).put("disabled", this.disabled).put("language", this.language);
        }

        public static Finished fromJson(JSONObject jSONObject) throws JSONException {
            return new Finished(jSONObject.optString("key", ""), jSONObject.optString(MessageBundle.TITLE_ENTRY, ""), jSONObject.optString("message", ""), jSONObject.optBoolean("ok", true), jSONObject.optString("profile", ""), jSONObject.optString("retry", ""), jSONObject.optString("disabled", ""), jSONObject.optString("language", "english"));
        }
    }

    public static Placement placement(boolean z, boolean z2, boolean z3, boolean z4, boolean z5) {
        if (z && z3) {
            return Placement.ALREADY;
        }
        if (!z && z2 && z3) {
            return Placement.RESUME;
        }
        if (z || z2 || z4) {
            return Placement.WAIT;
        }
        return z5 ? Placement.START : Placement.WAIT_THEN_START_FIRST;
    }

    private WorkshopRequests(File file) {
        this.file = file;
    }

    public static WorkshopRequests at(File file) {
        WorkshopRequests workshopRequests;
        String absolutePath = file.getAbsolutePath();
        Map<String, WorkshopRequests> map = OPEN;
        synchronized (map) {
            try {
                workshopRequests = map.get(absolutePath);
                if (workshopRequests == null) {
                    workshopRequests = new WorkshopRequests(file);
                    workshopRequests.read();
                    map.put(absolutePath, workshopRequests);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return workshopRequests;
    }

    public static void forgetAll() {
        Map<String, WorkshopRequests> map = OPEN;
        synchronized (map) {
            map.clear();
        }
    }

    public synchronized int revision() {
        return this.revision;
    }

    public synchronized boolean isEmpty() {
        return this.waiting.isEmpty();
    }

    public synchronized int size() {
        return this.waiting.size();
    }

    public synchronized List<Request> waiting() {
        return new ArrayList(this.waiting);
    }

    public synchronized Request peek() {
        return this.waiting.isEmpty() ? null : this.waiting.get(0);
    }

    public synchronized int position(String str, String str2) {
        int i = 0;
        while (i < this.waiting.size()) {
            boolean zSame = this.waiting.get(i).same(str, str2);
            i++;
            if (zSame) {
                return i;
            }
        }
        return 0;
    }

    public synchronized int add(Request request) throws IOException {
        if (position(request.profile, request.workshop) > 0) {
            return 0;
        }
        if (this.waiting.size() >= 200) {
            throw new IOException("The download queue is full (200 waiting). Wait for some to finish.");
        }
        this.waiting.add(request);
        commit(new Runnable() { // from class: com.gmodvr.flat.WorkshopRequests$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$add$0();
            }
        });
        return this.waiting.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$add$0() {
        List<Request> list = this.waiting;
        list.remove(list.size() - 1);
    }

    public synchronized boolean remove(String str) throws IOException {
        for (final int i = 0; i < this.waiting.size(); i++) {
            if (this.waiting.get(i).key.equals(str)) {
                final Request requestRemove = this.waiting.remove(i);
                commit(new Runnable() { // from class: com.gmodvr.flat.WorkshopRequests$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$remove$1(i, requestRemove);
                    }
                });
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$remove$1(int i, Request request) {
        this.waiting.add(i, request);
    }

    /* JADX WARN: Code duplicated, block: B:10:0x001c  */
    public synchronized boolean removeSame(String str, String str2) throws IOException {
        boolean z;
        int iPosition = position(str, str2);
        if (iPosition > 0) {
            z = remove(this.waiting.get(iPosition - 1).key);
        }
        return z;
    }

    public synchronized void clearWaiting() throws IOException {
        if (this.waiting.isEmpty()) {
            return;
        }
        final ArrayList arrayList = new ArrayList(this.waiting);
        this.waiting.clear();
        commit(new Runnable() { // from class: com.gmodvr.flat.WorkshopRequests$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$clearWaiting$2(arrayList);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$clearWaiting$2(List list) {
        this.waiting.addAll(list);
    }

    public synchronized List<Finished> finished() {
        return new ArrayList(this.finished);
    }

    public synchronized void finished(Finished finished) throws IOException {
        try {
            final ArrayList arrayList = new ArrayList(this.finished);
            this.finished.add(0, finished);
            while (this.finished.size() > 20) {
                List<Finished> list = this.finished;
                list.remove(list.size() - 1);
            }
            commit(new Runnable() { // from class: com.gmodvr.flat.WorkshopRequests$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$finished$3(arrayList);
                }
            });
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$finished$3(List list) {
        this.finished.clear();
        this.finished.addAll(list);
    }

    public synchronized boolean removeFinished(String str) throws IOException {
        for (final int i = 0; i < this.finished.size(); i++) {
            if (this.finished.get(i).key.equals(str)) {
                final Finished finishedRemove = this.finished.remove(i);
                commit(new Runnable() { // from class: com.gmodvr.flat.WorkshopRequests$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$removeFinished$4(i, finishedRemove);
                    }
                });
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$removeFinished$4(int i, Finished finished) {
        this.finished.add(i, finished);
    }

    public synchronized void clearFinished() throws IOException {
        if (this.finished.isEmpty()) {
            return;
        }
        final ArrayList arrayList = new ArrayList(this.finished);
        this.finished.clear();
        commit(new Runnable() { // from class: com.gmodvr.flat.WorkshopRequests$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$clearFinished$5(arrayList);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$clearFinished$5(List list) {
        this.finished.addAll(list);
    }

    public static String keep(String str, String str2) {
        if (str.isEmpty() || str2.isEmpty()) {
            return "";
        }
        HashSet hashSet = new HashSet(Arrays.asList(str2.split(",")));
        StringBuilder sb = new StringBuilder();
        for (String str3 : str.split(",")) {
            if (hashSet.contains(str3)) {
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(str3);
            }
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String nonNull(String str) {
        return str == null ? "" : str;
    }

    private void commit(Runnable runnable) throws IOException {
        try {
            write();
            this.revision++;
        } catch (IOException | RuntimeException e) {
            runnable.run();
            if (!(e instanceof IOException)) {
                throw new IOException("Could not save the download queue", e);
            }
        }
    }

    private void write() throws IOException {
        File parentFile = this.file.getAbsoluteFile().getParentFile();
        if (parentFile != null && !parentFile.isDirectory() && !parentFile.mkdirs()) {
            throw new IOException("Cannot create " + parentFile);
        }
        JSONObject jSONObject = new JSONObject();
        try {
            JSONArray jSONArray = new JSONArray();
            JSONArray jSONArray2 = new JSONArray();
            Iterator<Request> it = this.waiting.iterator();
            while (it.hasNext()) {
                jSONArray.put(it.next().toJson());
            }
            Iterator<Finished> it2 = this.finished.iterator();
            while (it2.hasNext()) {
                jSONArray2.put(it2.next().toJson());
            }
            jSONObject.put("version", 1).put("waiting", jSONArray).put("finished", jSONArray2);
            File file = new File(this.file.getPath() + ".tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            try {
                fileOutputStream.write(jSONObject.toString().getBytes(StandardCharsets.UTF_8));
                fileOutputStream.getFD().sync();
                fileOutputStream.close();
                Files.move(file.toPath(), this.file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (JSONException e) {
            throw new IOException("Could not encode the download queue", e);
        }
    }

    private void read() {
        this.waiting.clear();
        this.finished.clear();
        try {
            if (this.file.isFile()) {
                JSONObject jSONObject = new JSONObject(new String(Files.readAllBytes(this.file.toPath()), StandardCharsets.UTF_8));
                if (jSONObject.optInt("version") != 1) {
                    return;
                }
                JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("waiting");
                JSONArray jSONArrayOptJSONArray2 = jSONObject.optJSONArray("finished");
                if (jSONArrayOptJSONArray != null) {
                    for (int i = 0; i < jSONArrayOptJSONArray.length() && this.waiting.size() < 200; i++) {
                        try {
                            this.waiting.add(Request.fromJson(jSONArrayOptJSONArray.getJSONObject(i)));
                        } catch (JSONException unused) {
                        }
                    }
                }
                if (jSONArrayOptJSONArray2 != null) {
                    for (int i2 = 0; i2 < jSONArrayOptJSONArray2.length() && this.finished.size() < 20; i2++) {
                        try {
                            this.finished.add(Finished.fromJson(jSONArrayOptJSONArray2.getJSONObject(i2)));
                        } catch (JSONException unused2) {
                        }
                    }
                }
            }
        } catch (IOException | JSONException unused3) {
            this.waiting.clear();
            this.finished.clear();
        }
    }
}
