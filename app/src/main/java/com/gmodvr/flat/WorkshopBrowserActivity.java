package com.gmodvr.flat;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcel;
import android.os.ResultReceiver;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public final class WorkshopBrowserActivity extends Activity {
    private static final String DESKTOP_VIEWPORT = "(() => {\n    if (window.top !== window || window.__gdroidDesktopViewport) return;\n    window.__gdroidDesktopViewport = true;\n    const desktop = 'width=1280';\n    let observedHead;\n    const observer = new MutationObserver(apply);\n    function apply() {\n        const head = document.head;\n        if (!head) return;\n        if (head !== observedHead) {\n            observedHead = head;\n            observer.disconnect();\n            observer.observe(document.documentElement, {childList: true});\n            observer.observe(head, {\n                childList: true,\n                subtree: true,\n                attributes: true,\n                attributeFilter: ['content', 'name'],\n            });\n        }\n        const viewports = head.querySelectorAll('meta[name=\"viewport\" i]');\n        for (const viewport of viewports) {\n            if (viewport.content !== desktop) viewport.content = desktop;\n        }\n        // Steam can stream its viewport later in the head. Add a fallback only after parsing.\n        if (viewports.length === 0 && document.readyState !== 'loading') {\n            const viewport = document.createElement('meta');\n            viewport.name = 'viewport';\n            viewport.content = desktop;\n            head.appendChild(viewport);\n        }\n    }\n    observer.observe(document, {childList: true, subtree: true});\n    document.addEventListener('DOMContentLoaded', apply, {once: true});\n    apply();\n})();\n";
    static final String FROM_DOWNLOADS = "from_downloads";
    static final String ITEM = "workshop_item";
    private static final int MAX_HISTORY_STATE_BYTES = 131072;
    static final String PAGE = "workshop_page";
    static final String RECEIVER = "workshop_receiver";
    private static final String RESTORE_CACHED_SCROLL = "(() => {\n    if (window.top !== window) return;\n    let previous;\n    addEventListener('pagehide', event => {\n        if (event.persisted) previous = {url: location.href, x: scrollX, y: scrollY};\n    });\n    addEventListener('pageshow', event => {\n        if (!event.persisted || !previous || history.scrollRestoration !== 'auto') return;\n        const {url, x, y} = previous;\n        requestAnimationFrame(() => requestAnimationFrame(() => {\n            if (location.href === url && scrollX === 0 && scrollY === 0 && (x || y)) {\n                scrollTo({left: x, top: y, behavior: 'instant'});\n            }\n        }));\n    });\n})();\n";
    private Button back;
    private Button download;
    private TextView downloads;
    private boolean failed;
    private Button forward;
    private ResultReceiver game;
    private Button home;
    private View navigation;
    private ProgressBar progress;
    private Skin skin;
    private TextView status;
    private boolean typing;
    private WebView web;
    private boolean loading = true;
    private final Set<String> sent = new HashSet();
    private String lastId = "";
    private String lastResult = "";
    private final Set<String> requested = new HashSet();
    private String reviewOpened = "";
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Runnable refresh = new Runnable() { // from class: com.gmodvr.flat.WorkshopBrowserActivity.1
        @Override // java.lang.Runnable
        public void run() {
            WorkshopBrowserActivity.this.update();
            WorkshopBrowserActivity.this.ui.postDelayed(this, 1000L);
        }
    };

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        String[] stringArray;
        super.onCreate(bundle);
        this.skin = Skin.of(this, getIntent().getStringExtra("franchise"));
        this.game = (ResultReceiver) getIntent().getParcelableExtra(RECEIVER);
        if (bundle != null && (stringArray = bundle.getStringArray("sent")) != null) {
            Collections.addAll(this.sent, stringArray);
        }
        layOutBehindSystemBars();
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundColor(this.skin.BG);
        Skin.fitSystemBars(frameLayout);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(this.skin.dp(8.0f), this.skin.dp(4.0f), this.skin.dp(8.0f), this.skin.dp(8.0f));
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        setContentView(frameLayout);
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this);
        this.navigation = horizontalScrollView;
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        horizontalScrollView.addView(linearLayout2);
        linearLayout.addView(horizontalScrollView, new LinearLayout.LayoutParams(-1, -2));
        button(linearLayout2, "Close", new Runnable() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.finish();
            }
        });
        this.back = button(linearLayout2, "Back", new Runnable() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$0();
            }
        });
        this.forward = button(linearLayout2, "Forward", new Runnable() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$1();
            }
        });
        this.home = button(linearLayout2, "Workshop home", new Runnable() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$2();
            }
        });
        button(linearLayout2, "Reload", new Runnable() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$3();
            }
        });
        if (this.game == null) {
            button(linearLayout2, "Downloads", new Runnable() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.openDownloads();
                }
            });
        }
        ProgressBar progressBarProgress = this.skin.progress();
        this.progress = progressBarProgress;
        progressBarProgress.setMax(100);
        linearLayout.addView(this.progress, new LinearLayout.LayoutParams(-1, this.skin.dp(3.0f)));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        TextView textViewText = this.skin.text("Loading Garry's Mod Workshop…", 13.0f, -7497309);
        this.status = textViewText;
        textViewText.setPadding(this.skin.dp(4.0f), this.skin.dp(8.0f), this.skin.dp(4.0f), this.skin.dp(8.0f));
        linearLayout.addView(this.status, new LinearLayout.LayoutParams(-1, -2));
        TextView textViewText2 = this.skin.text("", 12.5f, -7497309);
        this.downloads = textViewText2;
        textViewText2.setPadding(this.skin.dp(4.0f), 0, this.skin.dp(4.0f), this.skin.dp(8.0f));
        this.downloads.setMaxLines(2);
        this.downloads.setEllipsize(TextUtils.TruncateAt.END);
        this.downloads.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onCreate$4(view);
            }
        });
        linearLayout.addView(this.downloads, new LinearLayout.LayoutParams(-1, -2));
        Button buttonPrimary = this.skin.primary("Download this item", new Runnable() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.downloadCurrent();
            }
        });
        this.download = buttonPrimary;
        buttonPrimary.setEnabled(false);
        linearLayout.addView(this.download, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnApplyWindowInsetsListener
            public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                return this.f$0.lambda$onCreate$5(view, windowInsets);
            }
        });
        try {
            WebView webView = new WebView(this);
            this.web = webView;
            linearLayout3.addView(webView, new LinearLayout.LayoutParams(-1, -1));
            this.web.setBackgroundColor(this.skin.BG);
            WebSettings settings = this.web.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setMixedContentMode(1);
            settings.setSupportMultipleWindows(false);
            settings.setJavaScriptCanOpenWindowsAutomatically(false);
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);
            settings.setBuiltInZoomControls(true);
            settings.setDisplayZoomControls(false);
            settings.setUserAgentString(desktopUserAgent(settings.getUserAgentString()));
            boolean zIsFeatureSupported = WebViewFeature.isFeatureSupported("DOCUMENT_START_SCRIPT");
            if (zIsFeatureSupported) {
                WebViewCompat.addDocumentStartJavaScript(this.web, DESKTOP_VIEWPORT, Collections.singleton("https://steamcommunity.com"));
            }
            if (zIsFeatureSupported && WebViewFeature.isFeatureSupported("BACK_FORWARD_CACHE")) {
                PackageInfo currentWebViewPackage = WebView.getCurrentWebViewPackage();
                String str = currentWebViewPackage != null ? currentWebViewPackage.versionName : "";
                boolean z = ("156.0.8078.50".equals(str) || "157.0.8103.38".equals(str)) ? false : true;
                WebSettingsCompat.setBackForwardCacheEnabled(settings, z);
                if (z) {
                    WebViewCompat.addDocumentStartJavaScript(this.web, RESTORE_CACHED_SCROLL, Collections.singleton("https://steamcommunity.com"));
                }
            }
            CookieManager.getInstance().setAcceptThirdPartyCookies(this.web, false);
            this.web.setDownloadListener(new DownloadListener() { // from class: com.gmodvr.flat.WorkshopBrowserActivity$$ExternalSyntheticLambda9
                @Override // android.webkit.DownloadListener
                public final void onDownloadStart(String str2, String str3, String str4, String str5, long j) {
                    this.f$0.lambda$onCreate$6(str2, str3, str4, str5, j);
                }
            });
            this.web.setWebChromeClient(new WebChromeClient() { // from class: com.gmodvr.flat.WorkshopBrowserActivity.2
                @Override // android.webkit.WebChromeClient
                public void onProgressChanged(WebView webView2, int i) {
                    WorkshopBrowserActivity.this.progress.setProgress(i);
                }
            });
            this.web.setWebViewClient(new WebViewClient() { // from class: com.gmodvr.flat.WorkshopBrowserActivity.3
                @Override // android.webkit.WebViewClient
                public boolean shouldOverrideUrlLoading(WebView webView2, WebResourceRequest webResourceRequest) {
                    return !WorkshopLinks.communityPage(webResourceRequest.getUrl().toString()) && blockNavigation();
                }

                @Override // android.webkit.WebViewClient
                public boolean shouldOverrideUrlLoading(WebView webView2, String str2) {
                    return !WorkshopLinks.communityPage(str2) && blockNavigation();
                }

                private boolean blockNavigation() {
                    WorkshopBrowserActivity.this.status.setText("This browser opens Steam Community pages. Choose a Workshop item or collection to download.");
                    return true;
                }

                @Override // android.webkit.WebViewClient
                public void onPageStarted(WebView webView2, String str2, Bitmap bitmap) {
                    WorkshopBrowserActivity.this.loading = true;
                    WorkshopBrowserActivity.this.failed = false;
                    WorkshopBrowserActivity.this.update();
                }

                @Override // android.webkit.WebViewClient
                public void doUpdateVisitedHistory(WebView webView2, String str2, boolean z2) {
                    WorkshopBrowserActivity.this.update();
                }

                @Override // android.webkit.WebViewClient
                public void onPageCommitVisible(WebView webView2, String str2) {
                    pageReady(webView2, str2);
                }

                @Override // android.webkit.WebViewClient
                public void onPageFinished(WebView webView2, String str2) {
                    if (WorkshopLinks.communityPage(str2)) {
                        webView2.evaluateJavascript(WorkshopBrowserActivity.DESKTOP_VIEWPORT, null);
                    }
                    pageReady(webView2, str2);
                }

                private void pageReady(WebView webView2, String str2) {
                    if (webView2 == WorkshopBrowserActivity.this.web && WorkshopBrowserActivity.this.loading && str2.equals(webView2.getUrl())) {
                        WorkshopBrowserActivity.this.loading = false;
                        WorkshopBrowserActivity.this.update();
                    }
                }

                @Override // android.webkit.WebViewClient
                public void onReceivedError(WebView webView2, WebResourceRequest webResourceRequest, WebResourceError webResourceError) {
                    if (webResourceRequest.isForMainFrame()) {
                        WorkshopBrowserActivity.this.fail();
                    }
                }

                @Override // android.webkit.WebViewClient
                public void onReceivedHttpError(WebView webView2, WebResourceRequest webResourceRequest, WebResourceResponse webResourceResponse) {
                    if (webResourceRequest.isForMainFrame()) {
                        WorkshopBrowserActivity.this.fail();
                    }
                }

                @Override // android.webkit.WebViewClient
                public void onReceivedSslError(WebView webView2, SslErrorHandler sslErrorHandler, SslError sslError) {
                    sslErrorHandler.cancel();
                    WorkshopBrowserActivity.this.fail();
                }

                @Override // android.webkit.WebViewClient
                public boolean onRenderProcessGone(WebView webView2, RenderProcessGoneDetail renderProcessGoneDetail) {
                    WorkshopBrowserActivity.this.releaseWebView();
                    WorkshopBrowserActivity.this.fail();
                    return true;
                }
            });
            String string = bundle == null ? null : bundle.getString("url");
            Bundle bundle2 = WorkshopLinks.communityPage(string) ? bundle.getBundle("history") : null;
            if (bundle2 == null || this.web.restoreState(bundle2) == null) {
                String stringExtra = getIntent().getStringExtra(PAGE);
                WebView webView2 = this.web;
                if (!WorkshopLinks.communityPage(string)) {
                    string = WorkshopLinks.communityPage(stringExtra) ? stringExtra : WorkshopLinks.home();
                }
                webView2.loadUrl(string);
            }
            update();
        } catch (RuntimeException unused) {
            linearLayout3.addView(this.skin.text("Android System WebView is unavailable. Update or enable it, then tap Reload. You can also close this screen and paste a Workshop URL or item ID in Steam downloads.", 15.0f, -1643795));
            fail();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0() {
        WebView webView = this.web;
        if (webView == null || !webView.canGoBack()) {
            return;
        }
        this.web.goBack();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$1() {
        WebView webView = this.web;
        if (webView == null || !webView.canGoForward()) {
            return;
        }
        this.web.goForward();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$2() {
        this.web.loadUrl(WorkshopLinks.home());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$3() {
        WebView webView = this.web;
        if (webView == null) {
            recreate();
        } else {
            webView.reload();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$4(View view) {
        openDownloads();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ WindowInsets lambda$onCreate$5(View view, WindowInsets windowInsets) {
        boolean zKeyboardDocked = keyboardDocked(windowInsets);
        if (zKeyboardDocked != this.typing) {
            this.typing = zKeyboardDocked;
            update();
        }
        return windowInsets;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$6(String str, String str2, String str3, String str4, long j) {
        this.status.setText("Open an item or collection and use Download this item below.");
    }

    private void layOutBehindSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(1792);
        }
    }

    public static boolean keyboardDocked(WindowInsets windowInsets) {
        if (Build.VERSION.SDK_INT >= 30) {
            return windowInsets.getInsets(WindowInsets.Type.ime()).bottom > windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).bottom;
        }
        return windowInsets.getSystemWindowInsetBottom() > windowInsets.getStableInsetBottom();
    }

    public static String desktopUserAgent(String str) {
        return str.replaceFirst("\\([^)]*\\)", "(X11; Linux x86_64)").replace(" Mobile", "").replace(" Version/4.0", "");
    }

    private Button button(LinearLayout linearLayout, String str, Runnable runnable) {
        Button buttonSecondary = this.skin.secondary(str, runnable);
        buttonSecondary.setMinHeight(this.skin.dp(48.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMarginEnd(this.skin.dp(6.0f));
        int iDp = this.skin.dp(4.0f);
        layoutParams.bottomMargin = iDp;
        layoutParams.topMargin = iDp;
        linearLayout.addView(buttonSecondary, layoutParams);
        return buttonSecondary;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fail() {
        this.failed = true;
        this.loading = false;
        update();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void downloadCurrent() {
        String str;
        WebView webView = this.web;
        String strItemId = webView == null ? null : WorkshopLinks.itemId(webView.getUrl());
        if (strItemId == null || this.loading || this.failed) {
            return;
        }
        this.lastId = strItemId;
        if (this.game != null) {
            if (this.sent.add(strItemId)) {
                Bundle bundle = new Bundle();
                bundle.putString(ITEM, strItemId);
                this.game.send(-1, bundle);
            }
            this.lastResult = "Sent to the game. It downloads in the background; close the browser to see its progress.";
            update();
            return;
        }
        try {
            int iRequest = SteamDownloadService.request(this, GameContentProfile.GARRYSMOD.id, strItemId, SteamDownloadService.prefs(this).getString("language", "english"), pageTitle(), Collections.emptyList(), SteamDownloadService.savedOrAnonymous(this));
            this.requested.add(strItemId);
            if (iRequest == 0) {
                str = "Download started. Keep browsing to add more.";
            } else if (iRequest == -1) {
                str = "Already downloading or waiting.";
            } else if (SteamDownloadService.active()) {
                str = "Added to downloads (number " + iRequest + " in line). Keep browsing to add more.";
            } else {
                str = "Added to downloads. It starts after the unfinished download: open Downloads to resume or discard that one.";
            }
            this.lastResult = str;
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9);
            }
        } catch (Exception e) {
            this.lastResult = e.getMessage() != null ? e.getMessage() : "Could not start the download.";
        }
        update();
    }

    private void openRequiredReview() {
        if (this.game == null && !this.requested.isEmpty() && SteamDownloadService.awaitingRequiredReview()) {
            String string = SteamDownloadService.prefs(this).getString("token", "");
            if (string.isEmpty() || string.equals(this.reviewOpened)) {
                return;
            }
            String str = GameContentProfile.GARRYSMOD.id;
            Iterator<String> it = this.requested.iterator();
            while (it.hasNext()) {
                if (SteamDownloadService.isCurrent(this, str, it.next())) {
                    this.reviewOpened = string;
                    startActivity(new Intent(this, (Class<?>) WorkshopQueueActivity.class).putExtra("franchise", getIntent().getStringExtra("franchise")));
                    return;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openDownloads() {
        if (this.game != null) {
            return;
        }
        if (SteamDownloadService.awaitingSelection()) {
            startActivity(new Intent(this, (Class<?>) WorkshopQueueActivity.class).putExtra("franchise", getIntent().getStringExtra("franchise")));
        } else if (getIntent().getBooleanExtra(FROM_DOWNLOADS, false)) {
            finish();
        } else {
            startActivity(new Intent(this, (Class<?>) SteamDownloadActivity.class).putExtra("franchise", getIntent().getStringExtra("franchise")));
        }
    }

    private String pageTitle() {
        WebView webView = this.web;
        String strTrim = (webView == null || webView.getTitle() == null) ? "" : this.web.getTitle().trim();
        if (strTrim.toLowerCase(Locale.ROOT).startsWith("steam workshop::")) {
            strTrim = strTrim.substring(16).trim();
        }
        if (strTrim.contains("://") || strTrim.contains("steamcommunity.com")) {
            return "";
        }
        return strTrim.length() > 200 ? strTrim.substring(0, 200) : strTrim;
    }

    private String itemState(String str) {
        if (this.game != null) {
            if (this.sent.contains(str)) {
                return "Sent to the game";
            }
            return null;
        }
        String str2 = GameContentProfile.GARRYSMOD.id;
        if (SteamDownloadService.active() && SteamDownloadService.isCurrent(this, str2, str)) {
            return "Downloading now";
        }
        int iPosition = SteamDownloadService.requests(this).position(str2, str);
        if (iPosition <= 0) {
            return null;
        }
        return "Waiting in downloads (number " + iPosition + " in line)";
    }

    private String downloadsLine() {
        String str;
        if (this.game != null) {
            if (this.sent.isEmpty()) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            sb.append(this.sent.size());
            sb.append(this.sent.size() == 1 ? " item" : " items");
            sb.append(" sent to the game.");
            return sb.toString();
        }
        boolean zActive = SteamDownloadService.active();
        int size = SteamDownloadService.requests(this).size();
        if (size == 0) {
            str = "";
        } else {
            str = " · " + size + " waiting";
        }
        if (SteamDownloadService.awaitingSelection()) {
            StringBuilder sb2 = new StringBuilder();
            sb2.append(SteamDownloadService.awaitingRequiredReview() ? "Required items are" : "A collection is");
            sb2.append(" waiting for your review: tap here to choose what to download");
            sb2.append(str);
            sb2.append(".");
            return sb2.toString();
        }
        if (!zActive || SteamDownloadService.signingIn()) {
            if (size <= 0) {
                return "";
            }
            return "Downloads stopped with " + size + " waiting: tap here to resume.";
        }
        String strStatus = SteamDownloadService.status(this);
        int iIndexOf = strStatus.indexOf(10);
        StringBuilder sb3 = new StringBuilder();
        sb3.append("Downloads: ");
        if (iIndexOf >= 0) {
            strStatus = strStatus.substring(0, iIndexOf);
        }
        sb3.append(strStatus);
        sb3.append(str);
        return sb3.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update() {
        String str;
        String string;
        openRequiredReview();
        WebView webView = this.web;
        String strItemId = webView == null ? null : WorkshopLinks.itemId(webView.getUrl());
        String strItemState = strItemId != null ? itemState(strItemId) : null;
        boolean z = this.game == null && (SteamDownloadService.active() || !SteamDownloadService.requests(this).isEmpty());
        this.download.setEnabled((strItemId == null || this.loading || this.failed || strItemState != null) ? false : true);
        Button button = this.download;
        if (strItemState != null) {
            str = strItemState;
        } else {
            str = z ? "Add this item to downloads" : "Download this item";
        }
        button.setText(str);
        Button button2 = this.back;
        WebView webView2 = this.web;
        button2.setEnabled(webView2 != null && webView2.canGoBack());
        Button button3 = this.forward;
        WebView webView3 = this.web;
        button3.setEnabled(webView3 != null && webView3.canGoForward());
        this.home.setEnabled(this.web != null);
        int i = this.typing ? 8 : 0;
        this.navigation.setVisibility(i);
        this.status.setVisibility(i);
        this.download.setVisibility(i);
        String strDownloadsLine = downloadsLine();
        this.downloads.setText(strDownloadsLine);
        this.downloads.setVisibility((this.typing || strDownloadsLine.isEmpty()) ? 8 : 0);
        this.progress.setVisibility((!this.loading || this.typing) ? 8 : 0);
        String str2 = (strItemId == null || !strItemId.equals(this.lastId)) ? "" : this.lastResult;
        TextView textView = this.status;
        if (this.failed) {
            string = "Could not load Steam Workshop. Check your connection or Android System WebView, then tap Reload.";
        } else if (this.loading) {
            string = "Loading Garry's Mod Workshop…";
        } else if (strItemId == null) {
            string = "Search for an addon, then open its item or collection page.";
        } else if (str2.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("Workshop item ");
            sb.append(strItemId);
            sb.append(" · ");
            if (strItemState == null) {
                strItemState = "Ready to download";
            }
            sb.append(strItemState);
            string = sb.toString();
        } else {
            string = "Workshop item " + strItemId + " · " + str2;
        }
        textView.setText(string);
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        WebView webView = this.web;
        if (webView == null || !webView.canGoBack()) {
            super.onBackPressed();
        } else {
            this.web.goBack();
        }
    }

    @Override // android.app.Activity
    public void onSaveInstanceState(Bundle bundle) {
        bundle.putStringArray("sent", (String[]) this.sent.toArray(new String[0]));
        WebView webView = this.web;
        if (webView != null && WorkshopLinks.communityPage(webView.getUrl())) {
            bundle.putString("url", this.web.getUrl());
            Bundle bundle2 = new Bundle();
            this.web.saveState(bundle2);
            Parcel parcelObtain = Parcel.obtain();
            try {
                bundle2.writeToParcel(parcelObtain, 0);
                if (parcelObtain.dataSize() <= MAX_HISTORY_STATE_BYTES) {
                    bundle.putBundle("history", bundle2);
                }
                parcelObtain.recycle();
            } catch (Throwable th) {
                parcelObtain.recycle();
                throw th;
            }
        }
        super.onSaveInstanceState(bundle);
    }

    @Override // android.app.Activity
    public void onPause() {
        this.ui.removeCallbacks(this.refresh);
        WebView webView = this.web;
        if (webView != null) {
            webView.onPause();
        }
        super.onPause();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        WebView webView = this.web;
        if (webView != null) {
            webView.onResume();
        }
        this.ui.post(this.refresh);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseWebView() {
        WebView webView = this.web;
        if (webView == null) {
            return;
        }
        ((ViewGroup) webView.getParent()).removeView(this.web);
        this.web.stopLoading();
        this.web.destroy();
        this.web = null;
    }

    @Override // android.app.Activity
    public void onDestroy() {
        this.ui.removeCallbacksAndMessages(null);
        releaseWebView();
        super.onDestroy();
    }
}
