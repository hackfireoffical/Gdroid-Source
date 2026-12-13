package com.sourcevrport.platform;

import android.R;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Presentation;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.webkit.ConsoleMessage;
import android.webkit.MimeTypeMap;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.webkit.JavaScriptReplyProxy;
import androidx.webkit.ScriptHandler;
import androidx.webkit.WebMessageCompat;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import java.io.ByteArrayInputStream;
import java.lang.ref.WeakReference;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.bouncycastle.i18n.MessageBundle;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class GModWebView {
    private static final String ASSETS = "https://gmod-assets.invalid/";
    private static final String EDITABLE_JS = "(()=>{let e=document.activeElement;while(e&&e.shadowRoot&&e.shadowRoot.activeElement)e=e.shadowRoot.activeElement;if(!e)return false;if(e.tagName==='IFRAME'||e.tagName==='FRAME')return null;if(e.isContentEditable)return true;if(e.tagName==='TEXTAREA')return !e.readOnly&&!e.disabled;if(e.tagName==='INPUT')return !e.readOnly&&!e.disabled&&!/^(button|checkbox|color|file|hidden|image|radio|range|reset|submit)$/i.test(e.type);return false;})()";
    private static final String PAUSE_MEDIA_JS = "(()=>{window.__gmodPausedMedia=[];document.querySelectorAll('audio,video').forEach(m=>{if(!m.paused){m.pause();window.__gmodPausedMedia.push(m);}});})()";
    private static final String RESUME_MEDIA_JS = "(()=>{(window.__gmodPausedMedia||[]).forEach(m=>{let p=m.play();if(p&&p.catch)p.catch(()=>{});});window.__gmodPausedMedia=[];})()";
    private static boolean dataDirectorySet;
    private static final Handler UI = new Handler(Looper.getMainLooper());
    private static final ConcurrentHashMap<Integer, Page> PAGES = new ConcurrentHashMap<>();
    private static final AtomicInteger NEXT = new AtomicInteger(1);
    private static volatile WeakReference<Activity> activity = new WeakReference<>(null);

    public interface Operation {
        void run(Page page);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static native byte[] readAsset(String str);

    private GModWebView() {
    }

    public static void initialize(Activity activity2) {
        if (!dataDirectorySet && Build.VERSION.SDK_INT >= 28) {
            dataDirectorySet = true;
            try {
                WebView.setDataDirectorySuffix("engine");
            } catch (IllegalStateException unused) {
            }
        }
        activity = new WeakReference<>(activity2);
    }

    public static Activity owner() {
        return activity.get();
    }

    public static void shutdown(Activity activity2) {
        if (activity.get() != activity2) {
            return;
        }
        Iterator<Integer> it = PAGES.keySet().iterator();
        while (it.hasNext()) {
            destroy(it.next().intValue());
        }
        activity.clear();
    }

    public static int create(int i, int i2) {
        return create(i, i2, true);
    }

    public static int createReadOnly(int i, int i2) {
        return create(i, i2, false, true);
    }

    public static int create(int i, int i2, boolean z) {
        return create(i, i2, z, false);
    }

    private static int create(final int i, final int i2, final boolean z, final boolean z2) {
        Activity activity2 = activity.get();
        if (activity2 == null || activity2.isFinishing()) {
            return 0;
        }
        final int andIncrement = NEXT.getAndIncrement();
        final Page page = new Page(andIncrement, activity2);
        PAGES.put(Integer.valueOf(andIncrement), page);
        UI.post(new Runnable() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                GModWebView.lambda$create$0(andIncrement, page, i, i2, z, z2);
            }
        });
        return andIncrement;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$create$0(int i, Page page, int i2, int i3, boolean z, boolean z2) {
        if (PAGES.containsKey(Integer.valueOf(i))) {
            try {
                page.create(i2, i3, z, z2);
            } catch (Throwable th) {
                page.event("fatal", th.toString());
                page.release();
            }
        }
    }

    private static void post(final int i, final Operation operation) {
        UI.post(new Runnable() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                GModWebView.lambda$post$1(i, operation);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$post$1(int i, Operation operation) {
        Page page = PAGES.get(Integer.valueOf(i));
        if (page == null || page.web == null) {
            return;
        }
        try {
            operation.run(page);
        } catch (RuntimeException e) {
            page.event("error", e.toString());
        }
    }

    public static void setForeground(final boolean z) {
        UI.post(new Runnable() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                GModWebView.lambda$setForeground$2(z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$setForeground$2(boolean z) {
        for (Page page : PAGES.values()) {
            if (page.web != null && !page.closed) {
                if (z) {
                    try {
                        page.web.onResume();
                        page.web.evaluateJavascript(RESUME_MEDIA_JS, null);
                    } catch (RuntimeException e) {
                        page.event("error", e.toString());
                    }
                } else {
                    page.web.evaluateJavascript(PAUSE_MEDIA_JS, null);
                    page.web.onPause();
                }
            }
        }
    }

    public static void destroy(int i) {
        final Page pageRemove = PAGES.remove(Integer.valueOf(i));
        if (pageRemove == null) {
            return;
        }
        synchronized (pageRemove.assetLock) {
            pageRemove.closed = true;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            pageRemove.release();
            return;
        }
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        UI.post(new Runnable() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda15
            @Override // java.lang.Runnable
            public final void run() {
                GModWebView.lambda$destroy$3(pageRemove, countDownLatch);
            }
        });
        try {
            countDownLatch.await(5L, TimeUnit.SECONDS);
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$destroy$3(Page page, CountDownLatch countDownLatch) {
        try {
            page.release();
        } finally {
            countDownLatch.countDown();
        }
    }

    public static void command(int i, int i2, String str, int i3, int i4) {
        switch (i2) {
            case 0:
                navigate(i, str);
                break;
            case 1:
                html(i, str, "");
                break;
            case 2:
                script(i, str);
                break;
            case 3:
                resize(i, i3, i4);
                break;
            case 4:
                stop(i);
                break;
            case 5:
                wheel(i, i3);
                break;
            case 6:
                key(i, i3, i4 != 0);
                break;
            case 7:
                text(i, str);
                break;
            case 8:
                loadingState(i, str);
                break;
        }
    }

    public static void resize(int i, final int i2, final int i3) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda8
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                page.resize(i2, i3);
            }
        });
    }

    public static void navigate(int i, final String str) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda1
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$navigate$5(str, page);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$navigate$5(String str, Page page) {
        String strAssetURL = assetURL(str);
        if (GModWebAsset.isAssetOrigin(strAssetURL, ASSETS)) {
            page.assetOnly = true;
        }
        page.pendingUrl = strAssetURL;
        page.web.loadUrl(strAssetURL);
    }

    public static void html(int i, final String str, final String str2) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda11
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$html$6(str2, str, page);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$html$6(String str, String str2, Page page) {
        String strAssetURL = str.isEmpty() ? ASSETS : assetURL(str);
        page.pendingUrl = strAssetURL;
        page.web.loadDataWithBaseURL(strAssetURL, str2.replace("asset://", ASSETS), "text/html", "UTF-8", null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$script$7(String str, Page page) {
        page.web.evaluateJavascript(str, null);
    }

    public static void script(int i, final String str) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda5
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$script$7(str, page);
            }
        });
    }

    private static void loadingState(int i, final String str) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda4
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$loadingState$9(str, page);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$loadingState$9(String str, final Page page) {
        final long j = page.navigation;
        if (page.loadingPage) {
            page.awaitingLoadingState = true;
            page.pixels.set(null);
        }
        page.web.evaluateJavascript("(()=>{" + str + "})()", new ValueCallback() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda3
            @Override // android.webkit.ValueCallback
            public final void onReceiveValue(Object obj) {
                GModWebView.lambda$loadingState$8(page, j, (String) obj);
            }
        });
    }

    /* JADX INFO: renamed from: com.sourcevrport.platform.GModWebView$1, reason: invalid class name */
    public class AnonymousClass1 extends WebView.VisualStateCallback {
        final /* synthetic */ long val$navigation;
        final /* synthetic */ Page val$p;

        public AnonymousClass1(Page page, long j) {
            this.val$p = page;
            this.val$navigation = j;
        }

        @Override // android.webkit.WebView.VisualStateCallback
        public void onComplete(long j) {
            if (this.val$p.closed) {
                return;
            }
            final Page page = this.val$p;
            if (page.web != null) {
                long j2 = page.navigation;
                final long j3 = this.val$navigation;
                if (j2 != j3) {
                    return;
                }
                final Runnable runnable = new Runnable() { // from class: com.sourcevrport.platform.GModWebView$1$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        GModWebView.AnonymousClass1.lambda$onComplete$0(page, j3);
                    }
                };
                if (Build.VERSION.SDK_INT >= 29 && this.val$p.web.isHardwareAccelerated()) {
                    this.val$p.web.getViewTreeObserver().registerFrameCommitCallback(runnable);
                    this.val$p.web.postInvalidateOnAnimation();
                } else {
                    final Page page2 = this.val$p;
                    page2.web.postOnAnimation(new Runnable() { // from class: com.sourcevrport.platform.GModWebView$1$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            GModWebView.AnonymousClass1.lambda$onComplete$1(page2, runnable);
                        }
                    });
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static /* synthetic */ void lambda$onComplete$0(Page page, long j) {
            if (page.closed || page.web == null || page.navigation != j) {
                return;
            }
            try {
                ImageReader imageReader = page.reader;
                Image imageAcquireLatestImage = imageReader == null ? null : imageReader.acquireLatestImage();
                if (imageAcquireLatestImage != null) {
                    imageAcquireLatestImage.close();
                }
            } catch (IllegalStateException unused) {
            }
            page.minimumFrameNanos = System.nanoTime();
            page.lastFrame = 0L;
            page.pixels.set(null);
            page.awaitingLoadingState = false;
            page.event("loading-state");
            page.web.postInvalidateOnAnimation();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static /* synthetic */ void lambda$onComplete$1(Page page, Runnable runnable) {
            page.web.postOnAnimation(runnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$loadingState$8(Page page, long j, String str) {
        WebView webView;
        if (page.closed || (webView = page.web) == null || page.navigation != j) {
            return;
        }
        webView.postVisualStateCallback(j, new AnonymousClass1(page, j));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$stop$10(Page page) {
        page.web.stopLoading();
    }

    public static void stop(int i) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda13
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$stop$10(page);
            }
        });
    }

    public static void bind(int i, final String str, final String str2) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda18
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$bind$11(str, str2, page);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$bind$11(String str, String str2, Page page) {
        page.bindings.put(str + "\u0000" + str2, new String[]{str, str2});
        page.installBindings();
    }

    public static void reply(int i, int i2, String str) {
        script(i, "window.__gmodReply&&window.__gmodReply(" + i2 + "," + str + ");");
    }

    public static String[] events(int i) {
        String strPoll;
        Page page = PAGES.get(Integer.valueOf(i));
        if (page == null) {
            return new String[0];
        }
        ArrayList arrayList = new ArrayList();
        while (arrayList.size() < 128 && (strPoll = page.events.poll()) != null) {
            arrayList.add(strPoll);
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static byte[] pixels(int i) {
        Page page = PAGES.get(Integer.valueOf(i));
        if (page == null) {
            return null;
        }
        return page.pixels.getAndSet(null);
    }

    public static void pointer(final int i, final int i2, final int i3, final int i4, final int i5) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda14
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$pointer$14(i5, i2, i3, i4, i, page);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$pointer$14(int i, int i2, int i3, int i4, final int i5, final Page page) {
        String str;
        int i6;
        int i7;
        int i8 = 0;
        int i9 = 2;
        if (i == 3) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            if (i2 == 1) {
                page.touchDownTime = jUptimeMillis;
            }
            MotionEvent.PointerProperties pointerProperties = new MotionEvent.PointerProperties();
            pointerProperties.id = 0;
            pointerProperties.toolType = 1;
            MotionEvent.PointerCoords pointerCoords = new MotionEvent.PointerCoords();
            pointerCoords.x = i3;
            pointerCoords.y = i4;
            pointerCoords.pressure = 1.0f;
            pointerCoords.size = 1.0f;
            if (i2 == 1) {
                i7 = 0;
            } else {
                i7 = i2 == 2 ? 1 : 2;
            }
            MotionEvent motionEventObtain = MotionEvent.obtain(page.touchDownTime, jUptimeMillis, i7, 1, new MotionEvent.PointerProperties[]{pointerProperties}, new MotionEvent.PointerCoords[]{pointerCoords}, 0, 0, 1.0f, 1.0f, 0, 0, 4098, 0);
            page.web.dispatchTouchEvent(motionEventObtain);
            motionEventObtain.recycle();
            return;
        }
        page.mouseX = i3;
        page.mouseY = i4;
        if (i != 0 || page.otherButtons != 0) {
            if (i == 1) {
                i8 = 2;
            } else if (i == 2) {
                i8 = 4;
            }
            if (i2 == 1) {
                page.otherButtons |= i8;
                page.web.requestFocus();
            }
            if (i2 == 2) {
                page.otherButtons &= ~i8;
            }
            if (i2 == 1) {
                str = "mousedown";
            } else {
                str = i2 == 2 ? "mouseup" : "mousemove";
            }
            String str2 = (i == 1 && i2 == 2) ? "e.dispatchEvent(new MouseEvent('contextmenu',o));" : "";
            WebView webView = page.web;
            StringBuilder sb = new StringBuilder();
            sb.append("(()=>{let e=document.elementFromPoint(");
            sb.append(i3);
            sb.append(",");
            sb.append(i4);
            sb.append(");if(e){let o={bubbles:true,cancelable:true,button:");
            if (i != 1) {
                i9 = i == 2 ? 1 : -1;
            }
            sb.append(i9);
            sb.append(",buttons:");
            sb.append(page.otherButtons);
            sb.append(",clientX:");
            sb.append(i3);
            sb.append(",clientY:");
            sb.append(i4);
            sb.append("};e.dispatchEvent(new MouseEvent('");
            sb.append(str);
            sb.append("',o));");
            sb.append(str2);
            sb.append("}})()");
            webView.evaluateJavascript(sb.toString(), null);
            return;
        }
        long jUptimeMillis2 = SystemClock.uptimeMillis();
        if (i2 == 1) {
            i6 = 0;
        } else if (i2 == 2) {
            i6 = 1;
        } else {
            i6 = page.down ? 2 : 7;
        }
        if (i2 == 1) {
            page.down = true;
            page.downTime = jUptimeMillis2;
            page.web.requestFocus();
        }
        if (i2 == 2) {
            page.down = false;
        }
        MotionEvent motionEventObtain2 = MotionEvent.obtain(page.downTime, jUptimeMillis2, i6, i3, i4, 0);
        motionEventObtain2.setSource(8194);
        if (i6 == 7) {
            page.web.dispatchGenericMotionEvent(motionEventObtain2);
        } else {
            page.web.dispatchTouchEvent(motionEventObtain2);
        }
        motionEventObtain2.recycle();
        if (i2 == 2) {
            UI.postDelayed(new Runnable() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    GModWebView.lambda$pointer$13(i5, page);
                }
            }, 150L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$pointer$13(int i, final Page page) {
        WebView webView;
        if (PAGES.get(Integer.valueOf(i)) != page || (webView = page.web) == null) {
            return;
        }
        webView.evaluateJavascript(EDITABLE_JS, new ValueCallback() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda16
            @Override // android.webkit.ValueCallback
            public final void onReceiveValue(Object obj) {
                GModWebView.lambda$pointer$12(page, (String) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$pointer$12(Page page, String str) {
        if ("true".equals(str) || "false".equals(str)) {
            page.event("ime", "true".equals(str) ? "1" : "0");
        }
    }

    public static void wheel(int i, final int i2) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda2
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$wheel$15(i2, page);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$wheel$15(int i, Page page) {
        MotionEvent.PointerProperties pointerProperties = new MotionEvent.PointerProperties();
        pointerProperties.id = 0;
        pointerProperties.toolType = 3;
        MotionEvent.PointerCoords pointerCoords = new MotionEvent.PointerCoords();
        pointerCoords.x = page.mouseX;
        pointerCoords.y = page.mouseY;
        pointerCoords.setAxisValue(9, i);
        long jUptimeMillis = SystemClock.uptimeMillis();
        MotionEvent motionEventObtain = MotionEvent.obtain(jUptimeMillis, jUptimeMillis, 8, 1, new MotionEvent.PointerProperties[]{pointerProperties}, new MotionEvent.PointerCoords[]{pointerCoords}, page.keyMeta, 0, 1.0f, 1.0f, 0, 0, 8194, 0);
        page.web.dispatchGenericMotionEvent(motionEventObtain);
        motionEventObtain.recycle();
    }

    public static void key(int i, final int i2, final boolean z) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda12
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$key$16(i2, z, page);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$key$16(int i, boolean z, Page page) {
        int i2;
        page.web.requestFocus();
        if (i == 59 || i == 60) {
            i2 = 1;
        } else if (i == 113 || i == 114) {
            i2 = 4096;
        } else {
            i2 = (i == 57 || i == 58) ? 2 : 0;
        }
        int i3 = page.keyMeta;
        page.keyMeta = z ? i2 | i3 : (~i2) & i3;
        int i4 = KeyCharacterMap.load(-1).get(i, page.keyMeta);
        if (i4 >= 32 && (page.keyMeta & 4098) == 0) {
            String str = new String(Character.toChars(i4));
            WebView webView = page.web;
            StringBuilder sb = new StringBuilder();
            sb.append("(()=>{let e=document.activeElement;if(e)window.__gmodCancelText=!e.dispatchEvent(new KeyboardEvent('");
            sb.append(z ? "keydown" : "keyup");
            sb.append("',{key:");
            sb.append(JSONObject.quote(str));
            sb.append(",bubbles:true,cancelable:true,shiftKey:");
            sb.append((page.keyMeta & 1) != 0);
            sb.append("}));})()");
            webView.evaluateJavascript(sb.toString(), null);
            return;
        }
        long jUptimeMillis = SystemClock.uptimeMillis();
        page.web.dispatchKeyEvent(new KeyEvent(jUptimeMillis, jUptimeMillis, !z ? 1 : 0, i, 0, page.keyMeta));
    }

    public static void text(int i, final String str) {
        post(i, new Operation() { // from class: com.sourcevrport.platform.GModWebView$$ExternalSyntheticLambda9
            @Override // com.sourcevrport.platform.GModWebView.Operation
            public final void run(GModWebView.Page page) {
                GModWebView.lambda$text$17(str, page);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$text$17(String str, Page page) {
        page.web.evaluateJavascript("(()=>{if(window.__gmodCancelText){window.__gmodCancelText=false;return;}document.execCommand('insertText',false," + JSONObject.quote(str) + ");})()", null);
    }

    private static String assetURL(String str) {
        if (str.startsWith("asset://")) {
            return ASSETS + str.substring(8);
        }
        if (str.startsWith("file://")) {
            return ASSETS + str.substring(7).replaceFirst("^/+", "");
        }
        if (!str.startsWith("html/") && !str.startsWith("data/") && !str.startsWith("lua/")) {
            return str;
        }
        return ASSETS + str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String mime(String str) {
        String mimeTypeFromExtension = MimeTypeMap.getSingleton().getMimeTypeFromExtension(MimeTypeMap.getFileExtensionFromUrl(str));
        if (str.endsWith(".js")) {
            return "application/javascript";
        }
        return mimeTypeFromExtension == null ? "application/octet-stream" : mimeTypeFromExtension;
    }

    public static final class Page {
        volatile boolean assetOnly;
        boolean awaitingLoadingState;
        volatile boolean closed;
        VirtualDisplay display;
        ScriptHandler documentScript;
        boolean down;
        long downTime;
        int height;
        final int id;
        int keyMeta;
        long lastFrame;
        boolean loadingPage;
        boolean messageListener;
        long minimumFrameNanos;
        int mouseX;
        int mouseY;
        long navigation;
        int otherButtons;
        final Activity owner;
        Presentation presentation;
        ImageReader reader;
        long touchDownTime;
        WebView web;
        int width;
        final ConcurrentLinkedQueue<String> events = new ConcurrentLinkedQueue<>();
        final AtomicReference<byte[]> pixels = new AtomicReference<>();
        final Map<String, String[]> bindings = new HashMap();
        final Object assetLock = new Object();
        volatile String mainUrl = "about:blank";
        volatile String pendingUrl = "about:blank";

        public Page(int i, Activity activity) {
            this.id = i;
            this.owner = activity;
        }

        public void event(Object... objArr) {
            if (this.events.size() < 1024) {
                this.events.add(new JSONArray((Collection) Arrays.asList(objArr)).toString());
            }
        }

        @SuppressLint({"SetJavaScriptEnabled"})
        public void create(int i, int i2, boolean z, boolean z2) {
            this.loadingPage = z2;
            this.awaitingLoadingState = z2;
            resize(i, i2);
            WebView webView = new WebView(this.presentation.getContext());
            this.web = webView;
            webView.setBackgroundColor(0);
            WebSettings settings = this.web.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setMediaPlaybackRequiresUserGesture(false);
            settings.setMixedContentMode(2);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setSupportMultipleWindows(true);
            settings.setJavaScriptCanOpenWindowsAutomatically(true);
            settings.setUserAgentString(settings.getUserAgentString().replace("; wv", "") + " Valve Source Client GMod/13 GModVR");
            if (WebViewFeature.isFeatureSupported("ALGORITHMIC_DARKENING")) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, false);
            }
            if (z && WebViewFeature.isFeatureSupported("WEB_MESSAGE_LISTENER")) {
                this.messageListener = true;
                WebViewCompat.addWebMessageListener(this.web, "__gmodNative", Collections.singleton("*"), new WebViewCompat.WebMessageListener() { // from class: com.sourcevrport.platform.GModWebView$Page$$ExternalSyntheticLambda0
                    @Override // androidx.webkit.WebViewCompat.WebMessageListener
                    public final void onPostMessage(WebView webView2, WebMessageCompat webMessageCompat, Uri uri, boolean z3, JavaScriptReplyProxy javaScriptReplyProxy) {
                        this.f$0.lambda$create$0(webView2, webMessageCompat, uri, z3, javaScriptReplyProxy);
                    }
                });
            } else {
                event("console", "DHTML Lua callbacks disabled: no frame-aware browser bridge.");
            }
            this.web.setWebViewClient(new WebViewClient() { // from class: com.sourcevrport.platform.GModWebView.Page.1
                @Override // android.webkit.WebViewClient
                public void onPageStarted(WebView webView2, String str, Bitmap bitmap) {
                    Page page = Page.this;
                    page.navigation++;
                    if (page.loadingPage) {
                        page.awaitingLoadingState = true;
                        page.pixels.set(null);
                    }
                    if (str == null || str.equals("about:blank") || str.startsWith("data:")) {
                        Page page2 = Page.this;
                        page2.mainUrl = page2.pendingUrl;
                    } else {
                        Page.this.mainUrl = str;
                        Page.this.pendingUrl = str;
                    }
                    Page.this.event("begin", str);
                    Page.this.installBindings();
                }

                @Override // android.webkit.WebViewClient
                public void onPageFinished(WebView webView2, String str) {
                    Page.this.installBindings();
                    Page.this.event("ready", str);
                }

                @Override // android.webkit.WebViewClient
                public void onScaleChanged(WebView webView2, float f, float f2) {
                    float f3 = webView2.getResources().getDisplayMetrics().density;
                    Page page = Page.this;
                    if (page.loadingPage || f2 <= 1.01f * f3 || !page.mainUrl.startsWith(GModWebView.ASSETS)) {
                        return;
                    }
                    String strGamePath = GModWebAsset.gamePath(Uri.parse(Page.this.mainUrl).getPath().substring(1));
                    if ("html/dupes.html".equals(strGamePath) || "html/saves.html".equals(strGamePath)) {
                        webView2.zoomBy(f3 / f2);
                    }
                }

                @Override // android.webkit.WebViewClient
                public WebResourceResponse shouldInterceptRequest(WebView webView2, WebResourceRequest webResourceRequest) {
                    String string = webResourceRequest.getUrl().toString();
                    byte[] asset = null;
                    if (!string.startsWith(GModWebView.ASSETS) && !string.startsWith("asset://")) {
                        return null;
                    }
                    boolean z3 = true;
                    String strSubstring = string.startsWith(GModWebView.ASSETS) ? webResourceRequest.getUrl().getPath().substring(1) : string.substring(8);
                    int iIndexOf = strSubstring.indexOf(63);
                    if (iIndexOf >= 0) {
                        strSubstring = strSubstring.substring(0, iIndexOf);
                    }
                    if (webResourceRequest.isForMainFrame()) {
                        Page.this.pendingUrl = string;
                    } else if ((!GModWebAsset.isAssetOrigin(Page.this.mainUrl, GModWebView.ASSETS) && !GModWebAsset.isAssetOrigin(Page.this.pendingUrl, GModWebView.ASSETS)) || !GModWebAsset.initiatorAllowed(webResourceRequest.getRequestHeaders(), GModWebView.ASSETS)) {
                        z3 = false;
                    }
                    String strGamePath = z3 ? GModWebAsset.gamePath(strSubstring) : null;
                    String[] strArrMapImagePaths = z3 ? GModWebAsset.mapImagePaths(strSubstring) : null;
                    if (strGamePath != null || strArrMapImagePaths != null) {
                        synchronized (Page.this.assetLock) {
                            try {
                                try {
                                    if (!Page.this.closed && strArrMapImagePaths != null) {
                                        int length = strArrMapImagePaths.length;
                                        byte[] bArr = null;
                                        int i3 = 0;
                                        while (true) {
                                            if (i3 >= length) {
                                                asset = bArr;
                                                break;
                                            }
                                            String str = strArrMapImagePaths[i3];
                                            byte[] asset2 = GModWebView.readAsset(str);
                                            if (asset2 != null) {
                                                strSubstring = str;
                                                asset = asset2;
                                                break;
                                            }
                                            i3++;
                                            bArr = asset2;
                                        }
                                    } else if (!Page.this.closed) {
                                        asset = GModWebView.readAsset(strGamePath);
                                    }
                                } catch (Throwable th) {
                                    throw th;
                                }
                            } catch (UnsatisfiedLinkError unused) {
                            }
                        }
                    }
                    String strContentType = GModWebAsset.contentType(GModWebView.mime(strSubstring), asset);
                    byte[] bArrRewriteURLs = GModWebAsset.rewriteURLs(strContentType, asset, GModWebView.ASSETS);
                    int i4 = bArrRewriteURLs == null ? 404 : 200;
                    String str2 = bArrRewriteURLs == null ? "Not Found" : "OK";
                    HashMap map = new HashMap();
                    if (bArrRewriteURLs == null) {
                        bArrRewriteURLs = new byte[0];
                    }
                    return new WebResourceResponse(strContentType, "UTF-8", i4, str2, map, new ByteArrayInputStream(bArrRewriteURLs));
                }

                @Override // android.webkit.WebViewClient
                public void onReceivedError(WebView webView2, WebResourceRequest webResourceRequest, WebResourceError webResourceError) {
                    if (webResourceRequest.isForMainFrame()) {
                        Page.this.event("error", webResourceError.getDescription().toString());
                        Page page = Page.this;
                        if (page.loadingPage) {
                            String string = webResourceRequest.getUrl().toString();
                            webView2.stopLoading();
                            webView2.loadDataWithBaseURL(string, "<!doctype html><html><head><style>html,body{background:transparent}</style></head><body></body></html>", "text/html", "UTF-8", string);
                            return;
                        }
                        page.event("ready", webResourceRequest.getUrl().toString());
                    }
                }

                @Override // android.webkit.WebViewClient
                public boolean onRenderProcessGone(WebView webView2, RenderProcessGoneDetail renderProcessGoneDetail) {
                    Page.this.event("fatal", "The browser renderer stopped");
                    Page.this.release();
                    return true;
                }
            });
            this.web.setWebChromeClient(new WebChromeClient() { // from class: com.sourcevrport.platform.GModWebView.Page.2
                @Override // android.webkit.WebChromeClient
                public void onReceivedTitle(WebView webView2, String str) {
                    Page.this.event(MessageBundle.TITLE_ENTRY, str);
                }

                @Override // android.webkit.WebChromeClient
                public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                    Page.this.event("console", consoleMessage.message());
                    return true;
                }

                @Override // android.webkit.WebChromeClient
                public boolean onCreateWindow(final WebView webView2, final boolean z3, boolean z4, Message message) {
                    final WebView webView3 = new WebView(Page.this.owner);
                    webView3.setWebViewClient(new WebViewClient() { // from class: com.sourcevrport.platform.GModWebView.Page.2.1
                        @Override // android.webkit.WebViewClient
                        public boolean shouldOverrideUrlLoading(WebView webView4, WebResourceRequest webResourceRequest) {
                            Page.this.event("child", webView2.getUrl(), webResourceRequest.getUrl().toString(), Boolean.valueOf(z3));
                            webView2.loadUrl(webResourceRequest.getUrl().toString());
                            webView3.destroy();
                            return true;
                        }
                    });
                    ((WebView.WebViewTransport) message.obj).setWebView(webView3);
                    message.sendToTarget();
                    return true;
                }
            });
            installBindings();
            attach();
            this.web.loadUrl("about:blank");
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$create$0(WebView webView, WebMessageCompat webMessageCompat, Uri uri, boolean z, JavaScriptReplyProxy javaScriptReplyProxy) {
            String data = webMessageCompat.getType() == 0 ? webMessageCompat.getData() : null;
            if (!z || data == null || data.length() > 1052672) {
                return;
            }
            if (!this.assetOnly || GModWebAsset.isAssetOrigin(uri.toString(), GModWebView.ASSETS)) {
                try {
                    JSONArray jSONArray = new JSONArray(data);
                    bridgeCall(jSONArray.getString(0), jSONArray.getString(1), jSONArray.getString(2), jSONArray.getInt(3));
                } catch (JSONException unused) {
                    event("error", "Invalid Lua callback arguments");
                }
            }
        }

        public void bridgeCall(String str, String str2, String str3, int i) {
            if (str3.length() > 1048576) {
                return;
            }
            try {
                event("call", str, str2, new JSONArray(str3), Integer.valueOf(i));
            } catch (JSONException unused) {
                event("error", "Invalid Lua callback arguments");
            }
        }

        public void installBindings() {
            if (this.messageListener) {
                StringBuilder sb = new StringBuilder("(()=>{if(window.top!==window)return;window.__gmodPost=window.__gmodPost||((o,f,a,i)=>{let n=window.__gmodNative;if(!n)return;n.postMessage(JSON.stringify([o,f,a,i]));});window.__gmodCallbacks=window.__gmodCallbacks||{};window.__gmodCallId=window.__gmodCallId||0;window.__gmodReply=(id,args)=>{let f=window.__gmodCallbacks[id];delete window.__gmodCallbacks[id];if(f)f.apply(null,args);};");
                for (String[] strArr : this.bindings.values()) {
                    String strQuote = JSONObject.quote(strArr[0]);
                    String strQuote2 = JSONObject.quote(strArr[1]);
                    if (strArr[1].isEmpty()) {
                        sb.append("window[");
                        sb.append(strQuote);
                        sb.append("]=window[");
                        sb.append(strQuote);
                        sb.append("]||{};");
                    } else {
                        sb.append("window[");
                        sb.append(strQuote);
                        sb.append("]=window[");
                        sb.append(strQuote);
                        sb.append("]||{};window[");
                        sb.append(strQuote);
                        sb.append("][");
                        sb.append(strQuote2);
                        sb.append("]=function(...args){let id=++window.__gmodCallId;if(typeof args[args.length-1]==='function')window.__gmodCallbacks[id]=args.pop();window.__gmodPost(");
                        sb.append(strQuote);
                        sb.append(',');
                        sb.append(strQuote2);
                        sb.append(",JSON.stringify(args),id);};");
                    }
                }
                sb.append("})()");
                ScriptHandler scriptHandler = this.documentScript;
                if (scriptHandler != null) {
                    scriptHandler.remove();
                    this.documentScript = null;
                }
                if (WebViewFeature.isFeatureSupported("DOCUMENT_START_SCRIPT")) {
                    this.documentScript = WebViewCompat.addDocumentStartJavaScript(this.web, sb.toString(), Collections.singleton("*"));
                }
                this.web.evaluateJavascript(sb.toString(), null);
            }
        }

        public void resize(int i, int i2) {
            int iMax = Math.max(64, Math.min(4096, i));
            int iMax2 = Math.max(64, Math.min(4096, i2));
            if (iMax == this.width && iMax2 == this.height && this.reader != null) {
                return;
            }
            ImageReader imageReader = this.reader;
            this.width = iMax;
            this.height = iMax2;
            this.pixels.set(null);
            ImageReader imageReaderNewInstance = ImageReader.newInstance(iMax, iMax2, 1, 3);
            this.reader = imageReaderNewInstance;
            imageReaderNewInstance.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() { // from class: com.sourcevrport.platform.GModWebView$Page$$ExternalSyntheticLambda1
                @Override // android.media.ImageReader.OnImageAvailableListener
                public final void onImageAvailable(ImageReader imageReader2) {
                    this.f$0.lambda$resize$1(imageReader2);
                }
            }, GModWebView.UI);
            VirtualDisplay virtualDisplay = this.display;
            if (virtualDisplay != null) {
                virtualDisplay.resize(iMax, iMax2, displayDensity(iMax, iMax2));
                this.display.setSurface(this.reader.getSurface());
                if (imageReader != null) {
                    imageReader.close();
                    return;
                }
                return;
            }
            VirtualDisplay virtualDisplayCreateVirtualDisplay = ((DisplayManager) this.owner.getSystemService("display")).createVirtualDisplay("GMod DHTML " + this.id, iMax, iMax2, displayDensity(iMax, iMax2), this.reader.getSurface(), 10);
            this.display = virtualDisplayCreateVirtualDisplay;
            if (virtualDisplayCreateVirtualDisplay == null) {
                throw new IllegalStateException("Cannot create the browser display");
            }
            Presentation presentation = new Presentation(this.owner, this.display.getDisplay(), (this.owner.getResources().getConfiguration().uiMode & 48) == 32 ? R.style.Theme.Material.Dialog.Presentation : R.style.Theme.Material.Light.Dialog.Presentation) { // from class: com.sourcevrport.platform.GModWebView.Page.3
                @Override // android.app.Dialog, android.content.DialogInterface
                public void cancel() {
                }
            };
            this.presentation = presentation;
            presentation.getWindow().setLayout(-1, -1);
            this.presentation.getWindow().addFlags(16777216);
            this.presentation.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            this.presentation.getWindow().setFormat(-3);
            if (this.web != null) {
                attach();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$resize$1(ImageReader imageReader) {
            try {
                Image imageAcquireLatestImage = imageReader.acquireLatestImage();
                if (imageAcquireLatestImage != null) {
                    try {
                        if (imageReader == this.reader && imageAcquireLatestImage.getWidth() == this.width && imageAcquireLatestImage.getHeight() == this.height) {
                            if (this.awaitingLoadingState) {
                                imageAcquireLatestImage.close();
                                return;
                            }
                            if (this.loadingPage && imageAcquireLatestImage.getTimestamp() < this.minimumFrameNanos) {
                                imageAcquireLatestImage.close();
                                return;
                            }
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            if (jUptimeMillis - this.lastFrame < 30) {
                                imageAcquireLatestImage.close();
                                return;
                            }
                            this.lastFrame = jUptimeMillis;
                            Image.Plane plane = imageAcquireLatestImage.getPlanes()[0];
                            ByteBuffer buffer = plane.getBuffer();
                            int rowStride = plane.getRowStride();
                            int pixelStride = plane.getPixelStride();
                            int i = this.width * this.height * 4;
                            byte[] bArr = new byte[i];
                            for (int i2 = 0; i2 < this.height; i2++) {
                                if (pixelStride == 4) {
                                    buffer.position(i2 * rowStride);
                                    int i3 = this.width;
                                    buffer.get(bArr, i2 * i3 * 4, i3 * 4);
                                } else {
                                    for (int i4 = 0; i4 < this.width; i4++) {
                                        for (int i5 = 0; i5 < 4; i5++) {
                                            bArr[(((this.width * i2) + i4) * 4) + i5] = buffer.get((i2 * rowStride) + (i4 * pixelStride) + i5);
                                        }
                                    }
                                }
                            }
                            for (int i6 = 0; i6 < i; i6 += 4) {
                                int i7 = bArr[i6 + 3] & 255;
                                if (i7 != 255) {
                                    for (int i8 = 0; i8 < 3; i8++) {
                                        int i9 = i6 + i8;
                                        bArr[i9] = i7 == 0 ? (byte) 0 : (byte) Math.min(255, (((bArr[i9] & 255) * 255) + (i7 / 2)) / i7);
                                    }
                                }
                            }
                            this.pixels.set(bArr);
                            imageAcquireLatestImage.close();
                            return;
                            event("error", e.toString());
                        }
                    } catch (Throwable th) {
                        try {
                            imageAcquireLatestImage.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                }
                if (imageAcquireLatestImage != null) {
                    imageAcquireLatestImage.close();
                }
            } catch (IllegalStateException | BufferUnderflowException e) {
                event("error", e.toString());
            }
        }

        public int displayDensity(int i, int i2) {
            if (this.loadingPage) {
                return Math.max(1, Math.round(Math.min(i / 1920.0f, i2 / 1080.0f) * 160.0f));
            }
            return 160;
        }

        public void attach() {
            if (this.web.getParent() instanceof ViewGroup) {
                ((ViewGroup) this.web.getParent()).removeView(this.web);
            }
            this.presentation.setContentView(this.web);
            this.presentation.show();
        }

        public void release() {
            WebView webView = this.web;
            if (webView != null) {
                webView.stopLoading();
                if (this.messageListener) {
                    WebViewCompat.removeWebMessageListener(this.web, "__gmodNative");
                }
                this.web.destroy();
                this.web = null;
            }
            Presentation presentation = this.presentation;
            if (presentation != null) {
                presentation.dismiss();
                this.presentation = null;
            }
            VirtualDisplay virtualDisplay = this.display;
            if (virtualDisplay != null) {
                virtualDisplay.release();
                this.display = null;
            }
            ImageReader imageReader = this.reader;
            if (imageReader != null) {
                imageReader.close();
                this.reader = null;
            }
            this.pixels.set(null);
        }
    }
}
