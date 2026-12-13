package com.sourcevrport.platform;

import android.app.Activity;
import android.os.SystemClock;

/* JADX INFO: loaded from: classes.dex */
public final class GModMicrophone {
    private static final int REQUEST_CODE = 22095;
    private static final long REQUEST_INTERVAL_MS = 4000;
    private static long lastRequest = -4000;

    private GModMicrophone() {
    }

    public static int granted() {
        Activity activityOwner = GModWebView.owner();
        if (activityOwner == null) {
            return -1;
        }
        return activityOwner.checkSelfPermission("android.permission.RECORD_AUDIO") == 0 ? 1 : 0;
    }

    public static synchronized void request() {
        final Activity activityOwner = GModWebView.owner();
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (activityOwner != null && !activityOwner.isFinishing() && jElapsedRealtime - lastRequest >= REQUEST_INTERVAL_MS) {
            lastRequest = jElapsedRealtime;
            activityOwner.runOnUiThread(new Runnable() { // from class: com.sourcevrport.platform.GModMicrophone$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    GModMicrophone.lambda$request$0(activityOwner);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$request$0(Activity activity) {
        if (activity.isFinishing()) {
            return;
        }
        activity.requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, REQUEST_CODE);
    }
}
