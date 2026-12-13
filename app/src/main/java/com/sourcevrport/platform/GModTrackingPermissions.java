package com.sourcevrport.platform;

import android.app.Activity;
import android.os.SystemClock;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public final class GModTrackingPermissions {
    private static final int REQUEST_CODE = 18004;
    private static final long REQUEST_INTERVAL_MS = 4000;
    private static long lastRequest = -4000;

    private GModTrackingPermissions() {
    }

    public static int granted(String str) {
        Activity activityOwner = GModWebView.owner();
        if (activityOwner == null || str == null) {
            return -1;
        }
        return activityOwner.checkSelfPermission(str) == 0 ? 1 : 0;
    }

    public static synchronized boolean request(String[] strArr) {
        try {
            final Activity activityOwner = GModWebView.owner();
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            if (activityOwner != null && !activityOwner.isFinishing() && strArr != null && jElapsedRealtime - lastRequest >= REQUEST_INTERVAL_MS) {
                final ArrayList arrayList = new ArrayList();
                for (String str : strArr) {
                    if (str != null && activityOwner.checkSelfPermission(str) != 0) {
                        arrayList.add(str);
                    }
                }
                if (arrayList.isEmpty()) {
                    return false;
                }
                lastRequest = jElapsedRealtime;
                activityOwner.runOnUiThread(new Runnable() { // from class: com.sourcevrport.platform.GModTrackingPermissions$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        GModTrackingPermissions.lambda$request$0(activityOwner, arrayList);
                    }
                });
                return true;
            }
            return false;
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$request$0(Activity activity, ArrayList arrayList) {
        if (activity.isFinishing()) {
            return;
        }
        activity.requestPermissions((String[]) arrayList.toArray(new String[0]), REQUEST_CODE);
    }
}
