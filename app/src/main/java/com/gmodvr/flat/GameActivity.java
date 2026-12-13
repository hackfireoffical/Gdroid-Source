package com.gmodvr.flat;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.provider.DocumentsContract;
import android.system.Os;
import android.util.Log;
import android.view.Display;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.Toast;
import com.sourcevrport.platform.GModCreationWorkshop;
import com.sourcevrport.platform.GModServerDirectory;
import com.sourcevrport.platform.GModSteamAuth;
import com.sourcevrport.platform.GModWebView;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverLogin;
import in.dragonbra.javasteam.steam.cdn.Client;
import in.dragonbra.javasteam.steam.handlers.steamuser.LogOnDetails;
import in.dragonbra.javasteam.steam.steamclient.SteamClient;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import org.libsdl.app.SDLActivity;

/* JADX INFO: loaded from: classes.dex */
public final class GameActivity extends SDLActivity {
    private static final String TAG = "GDroid";
    private static final int TOUCH_CONTROLS = 4201;
    private boolean addonEditPending;
    private String addonEditResult;
    private String[] arguments;
    private Storage.Lease lease;
    private String rendererNotice;
    private boolean rendererPending;
    private int[] surfaceSize;
    private File touchControlUser;
    private int[] windowBuffer;

    private static native void nativeCheckAddons();

    private static native void nativeSetForeground(boolean z);

    private static native void nativeTouchControlsChanged();

    private static native void nativeTrimMemory(int i);

    @Override // org.libsdl.app.SDLActivity
    public String[] getLibraries() {
        return new String[]{"SDL2", "launcher"};
    }

    @Override // org.libsdl.app.SDLActivity
    public String getMainFunction() {
        return "LauncherMainAndroid";
    }

    @Override // org.libsdl.app.SDLActivity
    public String[] getArguments() {
        return this.arguments;
    }

    @Override // org.libsdl.app.SDLActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        String str;
        String str2 = "";
        String stringExtra = getIntent().getStringExtra("profile");
        GameContentProfile gameContentProfileForId = stringExtra != null ? GameContentProfile.forId(stringExtra) : GameContentProfile.DEFAULT;
        if (gameContentProfileForId == null) {
            gameContentProfileForId = GameContentProfile.DEFAULT;
        }
        try {
            this.lease = Storage.lock(this);
            Storage.recoverContent(this);
            String stringExtra2 = getIntent().getStringExtra("mod_path");
            GameMod gameMod = stringExtra2 == null ? null : GameMod.read(new File(stringExtra2));
            RuntimeAssets.prepare(this, gameContentProfileForId, gameMod, selectDisplayMode(getSharedPreferences("settings", 0)));
            File fileUser = gameMod == null ? Storage.user(this, gameContentProfileForId) : gameMod.userDirectory(Storage.root(this), gameContentProfileForId);
            this.touchControlUser = fileUser;
            Storage.recoverUser(fileUser);
            if (Storage.customContent(this, gameContentProfileForId.id) != null) {
                GameFolder.check(gameContentProfileForId, Storage.content(this, gameContentProfileForId));
            }
            if (!Storage.ready(this, gameContentProfileForId)) {
                throw new IOException("Install or import " + gameContentProfileForId.displayName + " from the launcher first.");
            }
            File parentFile = fileUser.getParentFile();
            String str3 = getApplicationInfo().nativeLibraryDir;
            File fileEngineContent = Storage.engineContent(this, gameContentProfileForId);
            File fileRuntime = RuntimeAssets.runtime(this);
            Os.setenv("APP_DATA_PATH", parentFile.getAbsolutePath(), true);
            Os.setenv("VALVE_GAME_PATH", parentFile.getAbsolutePath(), true);
            Os.setenv("APP_LIB_PATH", str3, true);
            Os.setenv("APP_MOD_LIB", str3, true);
            Os.setenv("SOURCEVR_GAME", gameContentProfileForId.gameDir, true);
            Os.setenv("SOURCE_GAME", gameContentProfileForId.gameDir, true);
            Os.setenv("SOURCEVR_SHARED_CONTENT_PATH", fileEngineContent.getAbsolutePath(), true);
            Os.setenv("SOURCEVR_WRITE_GAME_PATH", fileUser.getAbsolutePath(), true);
            Os.setenv("EXTRAS_VPK_PATH", fileRuntime.getAbsolutePath(), true);
            Os.setenv("LANG", "en_US.UTF-8", true);
            Os.setenv("SDL_ANDROID_TRAP_BACK_BUTTON", "1", true);
            Os.setenv("GMOD_FLAT_VULKAN_CACHE", getCacheDir().getAbsolutePath(), true);
            Os.setenv("GMOD_FLAT_TEXTURE_CACHE", getCacheDir().getAbsolutePath(), true);
            Os.setenv("TMPDIR", getCacheDir().getAbsolutePath(), true);
            Os.setenv("SQLITE_TMPDIR", getCacheDir().getAbsolutePath(), true);
            CrashReporter.exportEnvironment(this);
            SharedPreferences sharedPreferences = getSharedPreferences("settings", 0);
            Point point = new Point();
            getWindowManager().getDefaultDisplay().getRealSize(point);
            int iMax = Math.max(point.x, point.y);
            int iMax2 = Math.max(1, Math.min(point.x, point.y));
            int iMin = Math.min(iMax2, sharedPreferences.getInt("height", 720));
            int iMax3 = Math.max(640, (((iMax * iMin) / iMax2) / 2) * 2);
            String stringExtra3 = getIntent().getStringExtra("action");
            String stringExtra4 = getIntent().getStringExtra("target");
            File file = new File(fileUser, "videoconfig_android.cfg");
            if (gameMod == null) {
                str = "launch_args";
            } else {
                str = "mod_launch_args_" + gameContentProfileForId.id + "_" + gameMod.id;
            }
            this.arguments = LaunchArguments.build(gameContentProfileForId, iMax3, iMin, stringExtra3, stringExtra4, sharedPreferences.getString(str, ""), file, LaunchArguments.heapSizeMB(this), LaunchArguments.lowRamDevice(this));
            if ("garrysmod".equals(gameContentProfileForId.id)) {
                this.arguments = LaunchArguments.withExtra(this.arguments, LaunchArguments.gameToggleArgs(sharedPreferences.getBoolean("gmod_npc_walkthrough", false), sharedPreferences.getBoolean("gmod_walk_anim", false), sharedPreferences.getBoolean("gmod_mute_failed_grab", false)));
            }
            boolean z = sharedPreferences.getBoolean("multicore_rendering", true);
            this.arguments = LaunchArguments.withMulticore(this.arguments, z);
            if (!z) {
                Log.i(TAG, "Multicore Rendering: off in the launcher");
            }
            boolean z2 = sharedPreferences.getBoolean("texture_memory_guard", true);
            this.arguments = LaunchArguments.withTextureMemoryGuard(this.arguments, z2);
            if (!z2) {
                Log.i(TAG, "Low-memory texture reduction: off in the launcher");
            }
            if (sharedPreferences.getBoolean("touch_menu_cursor", false)) {
                this.arguments = LaunchArguments.withExtra(this.arguments, LaunchSettings.menuCursorArgs(sharedPreferences.getInt("touch_menu_cursor_speed", 100)));
            }
            boolean zSelectsVulkan = RendererChoice.selectsVulkan(this.arguments);
            RendererChoice.Launch launchPrepareLaunch = RendererChoice.prepareLaunch(getFilesDir(), zSelectsVulkan, RendererChoice.deviceSupportsVulkan(this));
            this.arguments = RendererChoice.apply(this.arguments, launchPrepareLaunch.vulkan);
            boolean z3 = launchPrepareLaunch.vulkan;
            this.rendererPending = z3;
            this.rendererNotice = launchPrepareLaunch.notice;
            if (z3) {
                Os.setenv("SOURCEVR_RENDERER_FALLBACK_PATH", RendererChoice.marker(getFilesDir()).getAbsolutePath(), true);
            } else {
                Os.unsetenv("SOURCEVR_RENDERER_FALLBACK_PATH");
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Renderer: ");
            sb.append(launchPrepareLaunch.vulkan ? "native Vulkan" : "OpenGL ES");
            if (zSelectsVulkan && !launchPrepareLaunch.vulkan) {
                str2 = " (Vulkan requested but declined: " + launchPrepareLaunch.notice + ")";
            }
            sb.append(str2);
            Log.i(TAG, sb.toString());
            if ("garrysmod".equals(gameContentProfileForId.id)) {
                PlayerProfile.Snapshot snapshot = PlayerProfile.snapshot(this);
                String[] strArrWithPlayerName = LaunchArguments.withPlayerName(this.arguments, snapshot.execName, new File(fileUser, "cfg/android_player_name.cfg").length() > 0);
                this.arguments = strArrWithPlayerName;
                this.arguments = LaunchArguments.withLanguage(strArrWithPlayerName, snapshot.language);
                PlayerProfile.languageApplied(fileUser, snapshot.language);
            }
            this.surfaceSize = LaunchArguments.renderSize(this.arguments, file);
            getWindow().addFlags(128);
            GModWebView.initialize(this);
            final Context applicationContext = getApplicationContext();
            GModServerDirectory.IdentityProvider identityProvider = new GModServerDirectory.IdentityProvider() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda8
                @Override // com.sourcevrport.platform.GModServerDirectory.IdentityProvider
                public final LogOnDetails savedIdentity() {
                    return GameActivity.lambda$onCreate$0(applicationContext);
                }
            };
            GModServerDirectory.initialize(identityProvider);
            GModSteamAuth.initialize(identityProvider);
            GModCreationWorkshop.initialize(this.touchControlUser, identityProvider, new GModCreationWorkshop.ConnectionFactory() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda9
                @Override // com.sourcevrport.platform.GModCreationWorkshop.ConnectionFactory
                public final GModCreationWorkshop.Connection open(SteamClient steamClient, Client client) {
                    return GameActivity.lambda$onCreate$1(applicationContext, steamClient, client);
                }
            });
            super.onCreate(bundle);
            applySurfaceSize();
            String str4 = this.rendererNotice;
            if (str4 != null) {
                Toast.makeText(this, str4, 1).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Startup failed", e);
            if (this.rendererPending) {
                RendererChoice.retirePending(getFilesDir());
            }
            Intent intent = new Intent(this, (Class<?>) LauncherActivity.class);
            intent.putExtra("error", e.getMessage());
            intent.addFlags(67108864);
            startActivity(intent);
            Storage.Lease lease = this.lease;
            if (lease != null) {
                try {
                    lease.close();
                } catch (IOException unused) {
                }
            }
            finish();
            CrashReporter.exitNormally(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ LogOnDetails lambda$onCreate$0(Context context) throws Exception {
        SteamRuntime.prepare(context);
        return SteamIdentityProvider.savedIdentity(context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ GModCreationWorkshop.Connection lambda$onCreate$1(Context context, SteamClient steamClient, Client client) throws Exception {
        SteamRuntime.prepare(context);
        return SteamSession.openCreationWorkshop(steamClient, client);
    }

    private void applySurfaceSize() {
        int[] iArr = this.surfaceSize;
        if (iArr != null) {
            fitWindowBuffer(iArr[0], iArr[1], "launch");
        }
    }

    private boolean hardwareScalerEnabled() {
        if (SDLActivity.mBrokenLibraries) {
            return false;
        }
        SharedPreferences sharedPreferences = getSharedPreferences("settings", 0);
        return LaunchSettings.useHardwareScaler(this.arguments, sharedPreferences.getBoolean("hw_scaler", true), sharedPreferences.getBoolean("vulkan_hw_scaler", false));
    }

    public static void engineVideoMode(final int i, final int i2) {
        SDLActivity sDLActivity = SDLActivity.mSingleton;
        if (sDLActivity instanceof GameActivity) {
            final GameActivity gameActivity = (GameActivity) sDLActivity;
            gameActivity.runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.fitWindowBuffer(i, i2, "engine video mode");
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fitWindowBuffer(int i, int i2, String str) {
        if (isFinishing() || !hardwareScalerEnabled()) {
            return;
        }
        Point point = new Point();
        getWindowManager().getDefaultDisplay().getRealSize(point);
        int iMax = Math.max(point.x, point.y);
        int iMin = Math.min(point.x, point.y);
        int[] iArrFixedSize = WindowBuffer.fixedSize(i, i2, point.x, point.y);
        if (Arrays.equals(iArrFixedSize, this.windowBuffer)) {
            return;
        }
        if (iArrFixedSize == null) {
            if (SDLActivity.setSurfaceSizeFromLayout()) {
                this.windowBuffer = null;
                Log.i(TAG, "Window buffer follows the display " + iMax + "x" + iMin + " (" + str + " " + i + "x" + i2 + ")");
                return;
            }
            return;
        }
        if (SDLActivity.setSurfaceFixedSize(iArrFixedSize[0], iArrFixedSize[1])) {
            this.windowBuffer = iArrFixedSize;
            Log.i(TAG, "Window buffer " + iArrFixedSize[0] + "x" + iArrFixedSize[1] + " scaled by the display to " + iMax + "x" + iMin + " (" + str + ")");
        }
    }

    private float selectDisplayMode(SharedPreferences sharedPreferences) {
        int i = sharedPreferences.getInt("fps", 60);
        if (!sharedPreferences.getBoolean("display_pacing", true)) {
            return 0.0f;
        }
        try {
            Display defaultDisplay = getWindowManager().getDefaultDisplay();
            Display.Mode mode = defaultDisplay.getMode();
            ArrayList arrayList = new ArrayList();
            for (Display.Mode mode2 : defaultDisplay.getSupportedModes()) {
                if (mode2.getPhysicalWidth() == mode.getPhysicalWidth() && mode2.getPhysicalHeight() == mode.getPhysicalHeight()) {
                    arrayList.add(mode2);
                }
            }
            int size = arrayList.size();
            float[] fArr = new float[size];
            for (int i2 = 0; i2 < size; i2++) {
                fArr[i2] = ((Display.Mode) arrayList.get(i2)).getRefreshRate();
            }
            int iChoose = DisplayPacing.choose(fArr, i);
            if (iChoose < 0) {
                return 0.0f;
            }
            Display.Mode mode3 = (Display.Mode) arrayList.get(iChoose);
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            attributes.preferredDisplayModeId = mode3.getModeId();
            getWindow().setAttributes(attributes);
            Log.i(TAG, "Display mode " + mode3.getRefreshRate() + " Hz for a " + i + " FPS cap");
            return mode3.getRefreshRate();
        } catch (RuntimeException e) {
            Log.w(TAG, "Display mode selection failed", e);
            return 0.0f;
        }
    }

    private void sendEscape(boolean z) {
        if (SDLActivity.mBrokenLibraries || isFinishing()) {
            return;
        }
        if (z) {
            SDLActivity.onNativeKeyDown(SteammessagesClientserverLogin.CMsgClientLogon.GAMING_DEVICE_TYPE_FIELD_NUMBER);
        } else {
            SDLActivity.onNativeKeyUp(SteammessagesClientserverLogin.CMsgClientLogon.GAMING_DEVICE_TYPE_FIELD_NUMBER);
        }
    }

    @Override // org.libsdl.app.SDLActivity, android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == 4 && (keyEvent.getSource() & 8194) != 8194) {
            if (keyEvent.getAction() == 0 && keyEvent.getRepeatCount() == 0) {
                sendEscape(true);
            } else if (keyEvent.getAction() == 1) {
                sendEscape(false);
            }
            return true;
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    @Override // org.libsdl.app.SDLActivity, android.app.Activity
    public void onBackPressed() {
        sendEscape(true);
        sendEscape(false);
    }

    public synchronized void editGModAddons(final String str) {
        if (this.addonEditPending) {
            return;
        }
        this.addonEditPending = true;
        this.addonEditResult = null;
        new Thread(new Runnable() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$editGModAddons$3(str);
            }
        }, "game-addon-edit").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$editGModAddons$3(String str) {
        String message = "";
        try {
            String[] strArrSplit = str.split("\n");
            String str2 = strArrSplit[0];
            if (!"enable".equals(str2) && !"disable".equals(str2) && !"delete".equals(str2)) {
                throw new IOException("Unknown addon action.");
            }
            HashSet hashSet = new HashSet();
            for (int i = 1; i < strArrSplit.length; i++) {
                hashSet.add(new File(strArrSplit[i]).getCanonicalPath());
            }
            synchronized (Storage.CONTENT_EDITS) {
                try {
                    File fileContent = Storage.content(this, GameContentProfile.GARRYSMOD);
                    ArrayList arrayList = new ArrayList();
                    for (GmodAddons.Addon addon : GmodAddons.listAll(fileContent)) {
                        if (!addon.builtin && !"gmxr".equalsIgnoreCase(addon.id) && hashSet.remove(addon.folder.getCanonicalPath())) {
                            arrayList.add(addon);
                        }
                    }
                    if (!hashSet.isEmpty() || arrayList.isEmpty()) {
                        throw new IOException("The selected addons changed. Try again.");
                    }
                    ModBatch modBatch = new ModBatch(Collections.emptyList(), arrayList);
                    if ("delete".equals(str2)) {
                        modBatch.delete(fileContent, this.touchControlUser);
                    } else {
                        modBatch.setEnabled(fileContent, this.touchControlUser, "enable".equals(str2));
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        } catch (Exception e) {
            message = e.getMessage() == null ? "Addon changes could not be saved." : e.getMessage();
        }
        if (!SDLActivity.mBrokenLibraries) {
            try {
                nativeCheckAddons();
            } catch (UnsatisfiedLinkError e2) {
                Log.w(TAG, "Addon refresh is unavailable", e2);
            }
        }
        synchronized (this) {
            this.addonEditResult = message;
            this.addonEditPending = false;
        }
    }

    public synchronized void downloadGModWorkshopList(String str) {
        try {
            if (this.addonEditPending) {
                throw new IllegalStateException("An addon change is still running.");
            }
            final String[] strArrSplit = str.split("\n", -1);
            if (strArrSplit.length != 3 || strArrSplit[1].isEmpty()) {
                throw new IllegalArgumentException("Unknown addon action.");
            }
            if (!GameWorkshop.start(strArrSplit[1], strArrSplit[2])) {
                runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$downloadGModWorkshopList$4(strArrSplit);
                    }
                });
            }
            this.addonEditResult = "";
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$downloadGModWorkshopList$4(String[] strArr) {
        startActivity(new Intent(this, (Class<?>) SteamDownloadActivity.class).putExtra("workshop_list", strArr[1]).putExtra("workshop_list_title", strArr[0]).putExtra("workshop_list_disabled", strArr[2]));
    }

    public synchronized String takeGModAddonEditResult() {
        String str;
        str = this.addonEditResult;
        this.addonEditResult = null;
        return str;
    }

    public void browseGModWorkshop(final String str) {
        final ResultReceiver resultReceiver = new ResultReceiver(new Handler(Looper.getMainLooper())) { // from class: com.gmodvr.flat.GameActivity.1
            @Override // android.os.ResultReceiver
            public void onReceiveResult(int i, Bundle bundle) {
                String string = bundle == null ? null : bundle.getString("workshop_item");
                if (string == null || GameWorkshop.start(string, "")) {
                    return;
                }
                GameActivity.this.startActivity(new Intent(GameActivity.this, (Class<?>) SteamDownloadActivity.class).putExtra("workshop_item", string));
            }
        };
        runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$browseGModWorkshop$5(str, resultReceiver);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$browseGModWorkshop$5(String str, ResultReceiver resultReceiver) {
        startActivity(new Intent(this, (Class<?>) WorkshopBrowserActivity.class).putExtra("workshop_page", str).putExtra("workshop_receiver", resultReceiver));
    }

    public void openTouchControls(String str) {
        final boolean z = false;
        final String[] strArrSplit = str == null ? new String[0] : str.split("\n", 2);
        if (strArrSplit.length > 0 && "custom".equals(strArrSplit[0])) {
            z = true;
        }
        runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$openTouchControls$6(z, strArrSplit);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openTouchControls$6(boolean z, String[] strArr) {
        Intent intentPutExtra = new Intent(this, (Class<?>) (z ? CustomButtonsActivity.class : TouchLayoutActivity.class)).putExtra("in_game", true).putExtra("profile", getIntent().getStringExtra("profile")).putExtra("franchise", getIntent().getStringExtra("franchise")).putExtra("mod", getIntent().getStringExtra("mod_path")).putExtra("add_button", z);
        if (strArr.length > 1) {
            intentPutExtra.putExtra("touch_profile", strArr[1]);
        }
        startActivityForResult(intentPutExtra, TOUCH_CONTROLS);
    }

    @Override // android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        File file;
        super.onActivityResult(i, i2, intent);
        if (i != TOUCH_CONTROLS || (file = this.touchControlUser) == null || SDLActivity.mBrokenLibraries) {
            return;
        }
        try {
            CustomButtons.install(this, file);
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, "Could not apply custom touch controls", e);
            Toast.makeText(this, "Could not apply custom controls: " + e.getMessage(), 1).show();
        }
        try {
            nativeTouchControlsChanged();
        } catch (UnsatisfiedLinkError e2) {
            Log.w(TAG, "Touch editor reload is unavailable", e2);
        }
    }

    public void openGModURL(String str) {
        if (str == null) {
            return;
        }
        final Uri uri = Uri.parse(str);
        String scheme = uri.getScheme();
        if ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) {
            runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$openGModURL$7(uri);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openGModURL$7(Uri uri) {
        try {
            startActivity(new Intent("android.intent.action.VIEW", uri));
        } catch (RuntimeException unused) {
            Toast.makeText(this, "No browser is available to open this link.", 1).show();
        }
    }

    public void openGModFolder(String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        final File file = new File(str);
        runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$openGModFolder$8(file);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openGModFolder$8(File file) {
        if (viewFolder(file)) {
            return;
        }
        Toast.makeText(this, file.getAbsolutePath(), 1).show();
    }

    private static String canonical(File file) {
        try {
            return file.getCanonicalPath();
        } catch (IOException unused) {
            return file.getAbsolutePath();
        }
    }

    private boolean viewFolder(File file) {
        String strCanonical = canonical(Environment.getExternalStorageDirectory());
        String strCanonical2 = canonical(file);
        if (!strCanonical2.startsWith(strCanonical + "/")) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            if (strCanonical2.startsWith(strCanonical + "/Android/")) {
                return false;
            }
        }
        try {
            startActivity(new Intent("android.intent.action.VIEW").setDataAndType(DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:" + strCanonical2.substring(strCanonical.length() + 1)), "vnd.android.document/directory").addFlags(1));
            return true;
        } catch (RuntimeException unused) {
            return false;
        }
    }

    public void uninstallGModAddon(final String str) {
        if (str == null) {
            return;
        }
        if (str.startsWith("addons/")) {
            str = str.substring(7);
        } else if (str.startsWith("addons_disabled/")) {
            str = str.substring(16);
        }
        if (str.isEmpty() || str.equals(".") || str.equals("..") || str.contains("/") || str.contains("\\")) {
            return;
        }
        runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.GameActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$uninstallGModAddon$9(str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$uninstallGModAddon$9(String str) {
        startActivity(new Intent(this, (Class<?>) ModManagerActivity.class).putExtra("in_game", true).putExtra("remove_addon", str));
    }

    public void scanScreenshot(String str) {
        try {
            GameMedia.scanScreenshot(this, str, null);
        } catch (RuntimeException e) {
            Log.w(TAG, "Could not request gallery indexing for " + str, e);
        }
    }

    private void setDiagnosticForeground(boolean z) {
        if (SDLActivity.mBrokenLibraries) {
            return;
        }
        try {
            nativeSetForeground(z);
        } catch (UnsatisfiedLinkError unused) {
            Log.w(TAG, "Frame watchdog library not loaded");
        }
    }

    @Override // org.libsdl.app.SDLActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        setDiagnosticForeground(true);
        if (SDLActivity.mBrokenLibraries) {
            return;
        }
        try {
            nativeCheckAddons();
        } catch (UnsatisfiedLinkError unused) {
            Log.w(TAG, "nativeCheckAddons: native library not loaded");
        }
    }

    @Override // org.libsdl.app.SDLActivity, android.app.Activity
    public void onPause() {
        setDiagnosticForeground(false);
        super.onPause();
    }

    @Override // org.libsdl.app.SDLActivity, android.app.Activity
    public void onStop() {
        GModWebView.setForeground(false);
        super.onStop();
    }

    @Override // org.libsdl.app.SDLActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        GModWebView.setForeground(true);
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks2
    public void onTrimMemory(int i) {
        super.onTrimMemory(i);
        if (SDLActivity.mBrokenLibraries) {
            return;
        }
        try {
            nativeTrimMemory(i);
        } catch (UnsatisfiedLinkError unused) {
            Log.w(TAG, "onTrimMemory(" + i + "): native library not loaded");
        }
    }

    @Override // org.libsdl.app.SDLActivity, android.app.Activity
    public void onDestroy() {
        GameWorkshop.cancel();
        GModWebView.shutdown(this);
        GModServerDirectory.shutdown();
        GModCreationWorkshop.shutdown();
        GModSteamAuth.shutdown();
        setDiagnosticForeground(false);
        super.onDestroy();
        Storage.Lease lease = this.lease;
        if (lease != null) {
            try {
                lease.close();
            } catch (IOException unused) {
            }
        }
        CrashReporter.exitNormally(this);
    }
}
