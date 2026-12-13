package com.gmodvr.flat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Insets;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ToggleButton;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
public final class ModManagerActivity extends Activity {
    static final String EXTRA_IN_GAME = "in_game";
    static final String EXTRA_REMOVE_ADDON = "remove_addon";
    private static final int MATCH = -1;
    private static final int WRAP = -2;
    private File addonsRoot;
    private Button deleteSelected;
    private boolean destroyed;
    private Button disableSelected;
    private Button enableSelected;
    private String focusedMod;
    private File gmodUser;
    private AddonIcons icons;
    private LinearLayout modList;
    private boolean operationInProgress;
    private Button permissionButton;
    private ModPresetsDialogs presets;
    private Button presetsButton;
    private int refreshGeneration;
    private boolean scanning;
    private EditText search;
    private TextView searchClear;
    private TextView searchSummary;
    private TextView selectAll;
    private Button selectButton;
    private boolean selecting;
    private LinearLayout selectionBar;
    private TextView selectionCount;
    private View selectionSpace;
    private long serverCacheBytes;
    private Skin skin;
    private TextView status;
    private ModToggleAll toggleAll;
    private Button toggleAllButton;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private List<AddonPresets.Entry> presetEntries = Collections.emptyList();
    private List<ModManager.GameSection> displayedSections = Collections.emptyList();
    private List<GmodAddons.Addon> addons = Collections.emptyList();
    private List<GmodAddons.Addon> localAddons = Collections.emptyList();
    private final Set<String> expandedCollections = new HashSet();
    private final Set<String> selected = new LinkedHashSet();
    private final Map<String, GmodAddons.Addon> selectableAddons = new LinkedHashMap();
    private final Map<String, ModManager.ModEntry> selectableMods = new LinkedHashMap();
    private final List<Runnable> checkMarks = new ArrayList();
    private ModFilter filter = ModFilter.ALL;
    private final Set<String> visibleKeys = new LinkedHashSet();
    private final Runnable searchLater = new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda43
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.applySearch();
        }
    };

    public interface AddonOperation {
        void run() throws Exception;
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        String string;
        super.onCreate(bundle);
        if (bundle != null) {
            ArrayList<String> stringArrayList = bundle.getStringArrayList("expandedCollections");
            if (stringArrayList != null) {
                this.expandedCollections.addAll(stringArrayList);
            }
            this.selecting = bundle.getBoolean("selecting");
            ArrayList<String> stringArrayList2 = bundle.getStringArrayList("selected");
            if (stringArrayList2 != null) {
                this.selected.addAll(stringArrayList2);
            }
            string = bundle.getString("query");
        } else {
            string = null;
        }
        buildViews();
        if (string == null || string.isEmpty()) {
            return;
        }
        this.filter = new ModFilter(string);
        this.search.setText(string);
    }

    @Override // android.app.Activity
    public void onSaveInstanceState(Bundle bundle) {
        bundle.putStringArrayList("expandedCollections", new ArrayList<>(this.expandedCollections));
        bundle.putBoolean("selecting", this.selecting);
        bundle.putStringArrayList("selected", new ArrayList<>(this.selected));
        EditText editText = this.search;
        bundle.putString("query", editText == null ? "" : editText.getText().toString());
        super.onSaveInstanceState(bundle);
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        if (this.operationInProgress) {
            return;
        }
        refresh(null);
    }

    @Override // android.app.Activity
    public void onDestroy() {
        this.destroyed = true;
        this.ui.removeCallbacks(this.searchLater);
        this.refreshGeneration++;
        this.worker.shutdownNow();
        this.icons.close();
        this.presets.close();
        super.onDestroy();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.selecting) {
            endSelection();
        } else {
            super.onBackPressed();
        }
    }

    private void buildViews() {
        this.skin = Skin.of(this, getIntent().getStringExtra("franchise"));
        this.icons = new AddonIcons(this, this.skin);
        String str = "Garry's Mod addons (srceng/garrysmod/addons, including Workshop downloads) and asset packs in custom/ folders. Long-press one, or tap Select, to switch several on or off or delete them at once. Addon presets save which addons are on and switch back to that set in one go; the in-game Addons menu shares them. Restart GDroid after changing custom asset packs.";
        if (getIntent().getBooleanExtra(EXTRA_IN_GAME, false)) {
            str = "Garry's Mod addons (srceng/garrysmod/addons, including Workshop downloads) and asset packs in custom/ folders. Long-press one, or tap Select, to switch several on or off or delete them at once. Addon presets save which addons are on and switch back to that set in one go; the in-game Addons menu shares them. Restart GDroid after changing custom asset packs. Addon changes reach the game when you go back: models, materials and sounds at once, addon scripts from the next map you start.";
        }
        LinearLayout linearLayoutScreen = this.skin.screen("Mod manager", str);
        this.presets = new ModPresetsDialogs(this, this.skin, presetHost());
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.addView(this.skin.secondary("Browse Workshop", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda31
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.browseWorkshop();
            }
        }), new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        Button buttonSecondary = this.skin.secondary("Addon presets", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda32
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildViews$0();
            }
        });
        this.presetsButton = buttonSecondary;
        buttonSecondary.setEnabled(false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        layoutParams.leftMargin = this.skin.dp(12.0f);
        linearLayout.addView(this.presetsButton, layoutParams);
        linearLayoutScreen.addView(linearLayout, this.skin.below(16.0f));
        Skin skin = this.skin;
        LinearLayout linearLayoutPanel = skin.panel(skin.accent);
        TextView textViewText = this.skin.text("", 14.0f, -1643795);
        this.status = textViewText;
        linearLayoutPanel.addView(textViewText);
        Button buttonPrimary = this.skin.primary("Grant storage access", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda33
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.requestStorageAccess();
            }
        });
        this.permissionButton = buttonPrimary;
        buttonPrimary.setVisibility(8);
        linearLayoutPanel.addView(this.permissionButton, this.skin.below(12.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        Button buttonSecondary2 = this.skin.secondary("Enable all", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda34
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.toggleAllMods();
            }
        });
        this.toggleAllButton = buttonSecondary2;
        buttonSecondary2.setEnabled(false);
        linearLayout2.addView(this.toggleAllButton, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        Button buttonSecondary3 = this.skin.secondary("Select", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda35
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.toggleSelectionMode();
            }
        });
        this.selectButton = buttonSecondary3;
        buttonSecondary3.setEnabled(false);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        layoutParams2.leftMargin = this.skin.dp(12.0f);
        linearLayout2.addView(this.selectButton, layoutParams2);
        linearLayoutPanel.addView(linearLayout2, this.skin.below(12.0f));
        buildSearch(linearLayoutPanel);
        linearLayoutScreen.addView(linearLayoutPanel, this.skin.below(20.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.modList = linearLayout3;
        linearLayout3.setOrientation(1);
        linearLayoutScreen.addView(this.modList);
        View view = new View(this);
        this.selectionSpace = view;
        view.setVisibility(8);
        linearLayoutScreen.addView(this.selectionSpace, new LinearLayout.LayoutParams(-1, this.skin.dp(120.0f)));
        buildSelectionBar();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildViews$0() {
        this.presets.open();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void browseWorkshop() {
        startActivity(new Intent(this, (Class<?>) WorkshopBrowserActivity.class).putExtra("franchise", getIntent().getStringExtra("franchise")));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean addonControlsAvailable() {
        return (this.operationInProgress || this.scanning) ? false : true;
    }

    private void buildSearch(LinearLayout linearLayout) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        EditText editTextInput = this.skin.input("Search: name, Workshop ID, type", 524289);
        this.search = editTextInput;
        editTextInput.setImeOptions(268435459);
        this.search.setContentDescription("Search addons and mods");
        this.search.addTextChangedListener(new TextWatcher() { // from class: com.gmodvr.flat.ModManagerActivity.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                ModManagerActivity.this.searchClear.setVisibility(editable.length() > 0 ? 0 : 8);
                ModManagerActivity.this.ui.removeCallbacks(ModManagerActivity.this.searchLater);
                ModManagerActivity.this.ui.postDelayed(ModManagerActivity.this.searchLater, 250L);
            }
        });
        this.search.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda5
            @Override // android.widget.TextView.OnEditorActionListener
            public final boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                return this.f$0.lambda$buildSearch$1(textView, i, keyEvent);
            }
        });
        linearLayout2.addView(this.search, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        TextView textViewLink = this.skin.link("Clear", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildSearch$2();
            }
        });
        this.searchClear = textViewLink;
        textViewLink.setVisibility(8);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(WRAP, WRAP);
        layoutParams.leftMargin = this.skin.dp(8.0f);
        linearLayout2.addView(this.searchClear, layoutParams);
        linearLayout.addView(linearLayout2, this.skin.below(12.0f));
        TextView textViewText = this.skin.text("", 12.0f, -7497309);
        this.searchSummary = textViewText;
        textViewText.setVisibility(8);
        linearLayout.addView(this.searchSummary, this.skin.below(6.0f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$buildSearch$1(TextView textView, int i, KeyEvent keyEvent) {
        if (i != 3) {
            return false;
        }
        this.ui.removeCallbacks(this.searchLater);
        applySearch();
        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(InputMethodManager.class);
        if (inputMethodManager == null) {
            return true;
        }
        inputMethodManager.hideSoftInputFromWindow(this.search.getWindowToken(), 0);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildSearch$2() {
        this.search.setText("");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applySearch() {
        if (this.destroyed) {
            return;
        }
        ModFilter modFilter = new ModFilter(this.search.getText().toString());
        if (modFilter.query().equals(this.filter.query())) {
            return;
        }
        this.filter = modFilter;
        this.focusedMod = null;
        if (this.scanning || this.operationInProgress) {
            return;
        }
        render();
    }

    private void buildSelectionBar() {
        ViewGroup viewGroup = (ViewGroup) findViewById(android.R.id.content);
        View childAt = viewGroup.getChildAt(0);
        viewGroup.removeView(childAt);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.addView(childAt, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout linearLayout = new LinearLayout(this);
        this.selectionBar = linearLayout;
        linearLayout.setOrientation(1);
        LayerDrawable layerDrawable = new LayerDrawable(new Drawable[]{new ColorDrawable(this.skin.SURFACE), new ColorDrawable(this.skin.accent)});
        layerDrawable.setLayerGravity(1, 55);
        layerDrawable.setLayerHeight(1, this.skin.dp(2.0f));
        this.selectionBar.setBackground(layerDrawable);
        this.selectionBar.setClickable(true);
        this.selectionBar.setVisibility(8);
        this.selectionBar.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda25
            @Override // android.view.View.OnApplyWindowInsetsListener
            public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                return ModManagerActivity.lambda$buildSelectionBar$3(view, windowInsets);
            }
        });
        Skin.Column column = new Skin.Column(this, this.skin.dp(680.0f));
        column.setPadding(this.skin.dp(20.0f), this.skin.dp(8.0f), this.skin.dp(20.0f), this.skin.dp(12.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        TextView textViewLabel = this.skin.label("", -1643795);
        this.selectionCount = textViewLabel;
        linearLayout2.addView(textViewLabel, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        TextView textViewLink = this.skin.link("All", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda26
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.toggleSelectAll();
            }
        });
        this.selectAll = textViewLink;
        linearLayout2.addView(textViewLink);
        linearLayout2.addView(this.skin.link("Cancel", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda27
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.endSelection();
            }
        }));
        column.addView(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.enableSelected = this.skin.secondary("Enable", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda28
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildSelectionBar$4();
            }
        });
        this.disableSelected = this.skin.secondary("Disable", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda29
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildSelectionBar$5();
            }
        });
        Button buttonSecondary = this.skin.secondary("Delete", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda30
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.confirmDeleteSelected();
            }
        });
        this.deleteSelected = buttonSecondary;
        buttonSecondary.setTextColor(new ColorStateList(new int[][]{new int[]{-16842910}, new int[0]}, new int[]{-10787217, -1548209}));
        Button[] buttonArr = {this.enableSelected, this.disableSelected, this.deleteSelected};
        for (int i = 0; i < 3; i++) {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
            if (i > 0) {
                layoutParams.leftMargin = this.skin.dp(10.0f);
            }
            linearLayout3.addView(buttonArr[i], layoutParams);
        }
        column.addView(linearLayout3, this.skin.below(4.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, WRAP);
        layoutParams2.gravity = 1;
        this.selectionBar.addView(column, layoutParams2);
        frameLayout.addView(this.selectionBar, new FrameLayout.LayoutParams(-1, WRAP, 80));
        setContentView(frameLayout);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ WindowInsets lambda$buildSelectionBar$3(View view, WindowInsets windowInsets) {
        if (Build.VERSION.SDK_INT >= 30) {
            Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(insets.left, 0, insets.right, insets.bottom);
        } else {
            view.setPadding(windowInsets.getSystemWindowInsetLeft(), 0, windowInsets.getSystemWindowInsetRight(), windowInsets.getSystemWindowInsetBottom());
        }
        return windowInsets;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildSelectionBar$4() {
        setSelectedEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildSelectionBar$5() {
        setSelectedEnabled(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                Intent intent = new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION");
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } catch (Exception unused) {
                startActivity(new Intent("android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"));
            }
        }
    }

    private void refresh(final String str) {
        if (this.destroyed || this.worker.isShutdown()) {
            return;
        }
        this.scanning = true;
        final int i = this.refreshGeneration + 1;
        this.refreshGeneration = i;
        setRowsEnabled(this.modList, false);
        updateSelection();
        if (Storage.usesSharedContent(this) && !LocalFolder.hasAccess(this)) {
            this.scanning = false;
            this.status.setText("Allow storage access to view and manage game mods.");
            this.permissionButton.setVisibility(0);
            List<GmodAddons.Addon> listEmptyList = Collections.emptyList();
            this.localAddons = listEmptyList;
            this.addons = listEmptyList;
            this.presetEntries = Collections.emptyList();
            this.addonsRoot = null;
            this.displayedSections = Collections.emptyList();
            this.serverCacheBytes = 0L;
            this.toggleAll = null;
            render();
            return;
        }
        this.permissionButton.setVisibility(8);
        this.status.setText(str != null ? str : "Scanning for custom mods…");
        this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda37
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$refresh$8(i, str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$refresh$8(final int i, final String str) {
        try {
            File file = new File(Storage.root(this), "user");
            final ArrayList arrayList = new ArrayList();
            for (GameContentProfile gameContentProfile : GameContentProfile.all()) {
                arrayList.addAll(ModManager.scan(Storage.content(this, gameContentProfile), file, Collections.singletonList(gameContentProfile)));
            }
            GameContentProfile gameContentProfile2 = GameContentProfile.GARRYSMOD;
            final File fileContent = Storage.content(this, gameContentProfile2);
            final File fileUser = Storage.user(this, gameContentProfile2);
            final List<GmodAddons.Addon> list = GmodAddons.list(fileContent);
            final List<GmodAddons.Addon> listListLocal = GmodAddons.listLocal(fileContent);
            ArrayList arrayList2 = new ArrayList(list);
            arrayList2.addAll(listListLocal);
            final List<AddonPresets.Entry> listEntries = AddonPresets.entries(arrayList2);
            final long jJoinCacheSize = GmodAddons.joinCacheSize(fileContent);
            this.ui.post(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda39
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$refresh$6(i, arrayList, fileContent, fileUser, list, listListLocal, listEntries, jJoinCacheSize, str);
                }
            });
        } catch (IOException e) {
            this.ui.post(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda40
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$refresh$7(i, e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$refresh$6(int i, List list, File file, File file2, List list2, List list3, List list4, long j, String str) {
        GmodAddons.Addon addon;
        if (this.destroyed || i != this.refreshGeneration) {
            return;
        }
        this.operationInProgress = false;
        this.scanning = false;
        this.displayedSections = list;
        this.addonsRoot = file;
        this.gmodUser = file2;
        this.addons = list2;
        this.localAddons = list3;
        this.presetEntries = list4;
        this.serverCacheBytes = j;
        render();
        String stringExtra = getIntent().getStringExtra(EXTRA_REMOVE_ADDON);
        if (stringExtra != null) {
            getIntent().removeExtra(EXTRA_REMOVE_ADDON);
            Iterator it = list2.iterator();
            do {
                if (!it.hasNext()) {
                    addon = null;
                    break;
                }
                addon = (GmodAddons.Addon) it.next();
            } while (!stringExtra.equals(addon.id));
            if (addon == null) {
                Iterator it2 = list3.iterator();
                while (it2.hasNext()) {
                    GmodAddons.Addon addon2 = (GmodAddons.Addon) it2.next();
                    if (stringExtra.equals(addon2.id) && !addon2.builtin) {
                        addon = addon2;
                        break;
                    }
                }
            }
            if (addon != null) {
                lambda$renderAddon$11(addon);
            } else {
                this.status.setText("This addon is no longer installed. Local copies can be deleted from the list below.");
            }
        }
        if (this.toggleAllButton != null && "toggle-all".equals(this.focusedMod)) {
            this.toggleAllButton.requestFocus();
        }
        if (this.selectButton != null && "select".equals(this.focusedMod)) {
            this.selectButton.requestFocus();
        }
        if (str == null && stringExtra == null) {
            int size = list2.size() + list3.size();
            Iterator it3 = list.iterator();
            while (it3.hasNext()) {
                size += ((ModManager.GameSection) it3.next()).mods.size();
            }
            String str2 = Storage.usesPrivateContent(this) ? "No addons yet. Download Workshop items from Steam." : "No addons yet. Download Workshop items from Steam, or copy addon folders into srceng/garrysmod/addons.";
            TextView textView = this.status;
            if (size != 0) {
                str2 = size + " addon(s) and mod(s) found.";
            }
            textView.setText(str2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$refresh$7(int i, IOException iOException) {
        if (this.destroyed || i != this.refreshGeneration) {
            return;
        }
        this.operationInProgress = false;
        this.scanning = false;
        this.status.setText("Error scanning mods: " + iOException.getMessage());
        updateSelection();
    }

    private void render() {
        this.icons.forget();
        this.checkMarks.clear();
        this.selectableAddons.clear();
        this.selectableMods.clear();
        for (GmodAddons.Addon addon : this.addons) {
            this.selectableAddons.put(addonKey(addon), addon);
        }
        for (GmodAddons.Addon addon2 : this.localAddons) {
            if (!addon2.builtin) {
                this.selectableAddons.put(addonKey(addon2), addon2);
            }
        }
        for (ModManager.GameSection gameSection : this.displayedSections) {
            for (ModManager.ModEntry modEntry : gameSection.mods) {
                this.selectableMods.put(modKey(gameSection, modEntry), modEntry);
            }
        }
        this.selected.removeIf(new Predicate() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda13
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return this.f$0.lambda$render$9((String) obj);
            }
        });
        if (this.selectableAddons.isEmpty() && this.selectableMods.isEmpty()) {
            this.selecting = false;
        }
        ModFilter.Shown shown = this.filter.shown(this.addons, this.localAddons, this.displayedSections);
        this.visibleKeys.clear();
        this.visibleKeys.addAll(shown.keys);
        this.toggleAll = shown.toggleAll;
        Button button = this.toggleAllButton;
        if (button != null) {
            button.setText(toggleAllTitle());
        }
        this.searchSummary.setVisibility(this.filter.active() ? 0 : 8);
        this.searchSummary.setText(shown.count + " of " + shown.total + " match");
        this.modList.removeAllViews();
        renderCollections(shown.groups);
        if (!shown.ungrouped.isEmpty()) {
            this.modList.addView(this.skin.section(shown.groups.isEmpty() ? "Garry's Mod addons" : "Other Workshop addons"), this.skin.below(28.0f));
            for (GmodAddons.Addon addon3 : shown.ungrouped) {
                renderAddon(this.modList, addon3, "addon/" + addon3.id);
            }
        }
        renderLocalAddons(shown.local);
        if (!this.filter.active()) {
            renderServerCache(this.serverCacheBytes);
        }
        renderSections(shown.sections);
        if (this.filter.active() && shown.count == 0) {
            this.modList.addView(this.skin.text("Nothing matches “" + this.filter.query() + "”. Search looks at names, Workshop IDs, authors, types (Map, Weapon, NPC…) and Steam tags.", 14.0f, -7497309), this.skin.below(28.0f));
        }
        updateSelection();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$render$9(String str) {
        return (this.selectableAddons.containsKey(str) || this.selectableMods.containsKey(str)) ? false : true;
    }

    private static String addonKey(GmodAddons.Addon addon) {
        return ModFilter.addonKey(addon);
    }

    private static String modKey(ModManager.GameSection gameSection, ModManager.ModEntry modEntry) {
        return ModFilter.modKey(gameSection, modEntry);
    }

    private void renderAddon(LinearLayout linearLayout, final GmodAddons.Addon addon, final String str) {
        String str2;
        final ToggleButton toggleButton = this.skin.toggle(addon.enabled);
        toggleButton.setEnabled((this.operationInProgress || addon.conflict) ? false : true);
        toggleButton.setContentDescription(addon.title());
        toggleButton.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda23
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$renderAddon$10(addon, toggleButton, str, view);
            }
        });
        String strAuthor = addon.author();
        String strTypeName = AddonIconSource.typeName(addon.meta);
        StringBuilder sb = new StringBuilder();
        if (strAuthor.isEmpty()) {
            strAuthor = "Workshop " + addon.id;
        }
        sb.append(strAuthor);
        if (strTypeName.isEmpty()) {
            str2 = "";
        } else {
            str2 = " · " + strTypeName;
        }
        sb.append(str2);
        item(linearLayout, addonKey(addon), this.icons.addon(addon), addon.title(), sb.toString(), this.skin.tag(addon.conflict ? "Conflict" : GmodAddons.sizeText(addon.size), addon.conflict ? -1548209 : -10787217), toggleButton, new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda24
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$renderAddon$11(addon);
            }
        }, str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderAddon$10(GmodAddons.Addon addon, ToggleButton toggleButton, String str, View view) {
        switchAddon(addon, toggleButton.isChecked(), str);
    }

    private void switchAddon(final GmodAddons.Addon addon, final boolean z, String str) {
        this.focusedMod = str;
        StringBuilder sb = new StringBuilder();
        sb.append(z ? "Enabling " : "Disabling ");
        sb.append(addon.title());
        runAddon(sb.toString(), new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda15
            @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
            public final void run() throws Exception {
                this.f$0.lambda$switchAddon$12(addon, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$switchAddon$12(GmodAddons.Addon addon, boolean z) throws Exception {
        GmodAddons.setEnabled(this.addonsRoot, this.gmodUser, addon, z);
    }

    private void item(LinearLayout linearLayout, final String str, ImageView imageView, String str2, String str3, View view, ToggleButton toggleButton, Runnable runnable, String str4) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        if (view != null) {
            linearLayout2.addView(view);
        }
        View view2 = null;
        if (this.selecting) {
            final CheckBox checkBox = str == null ? null : checkBox(str2);
            if (checkBox != null) {
                linearLayout2.addView(checkBox, checkParams());
                checkBox.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda9
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view3) {
                        this.f$0.lambda$item$13(str, view3);
                    }
                });
            }
            final LinearLayout linearLayoutRow = this.skin.row(imageView, str2, str3, linearLayout2, null);
            if (checkBox != null) {
                linearLayoutRow.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda10
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view3) {
                        this.f$0.lambda$item$14(str, view3);
                    }
                });
                this.checkMarks.add(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda11
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$item$15(str, checkBox, linearLayoutRow);
                    }
                });
                view2 = checkBox;
            }
            linearLayout.addView(linearLayoutRow);
        } else {
            if (toggleButton != null) {
                linearLayout2.addView(toggleButton, switchParams());
                view2 = toggleButton;
            }
            if (runnable != null) {
                Button buttonTrash = this.skin.trash("Delete " + str2, runnable);
                buttonTrash.setEnabled(this.operationInProgress ^ true);
                linearLayout2.addView(buttonTrash, trashParams());
            }
            View viewRow = this.skin.row(imageView, str2, str3, linearLayout2, null);
            if (str != null) {
                viewRow.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda12
                    @Override // android.view.View.OnLongClickListener
                    public final boolean onLongClick(View view3) {
                        return this.f$0.lambda$item$16(str, view3);
                    }
                });
            }
            linearLayout.addView(viewRow);
        }
        if (view2 == null || !str4.equals(this.focusedMod)) {
            return;
        }
        view2.requestFocus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$item$13(String str, View view) {
        toggleSelected(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$item$14(String str, View view) {
        toggleSelected(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$item$15(String str, CheckBox checkBox, LinearLayout linearLayout) {
        boolean zContains = this.selected.contains(str);
        checkBox.setChecked(zContains);
        this.skin.selected(linearLayout, zContains);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$item$16(String str, View view) {
        startSelection(Collections.singletonList(str));
        return true;
    }

    private CheckBox checkBox(String str) {
        CheckBox checkBoxCheck = this.skin.check("");
        checkBoxCheck.setContentDescription(str);
        checkBoxCheck.setEnabled((this.operationInProgress || this.scanning) ? false : true);
        return checkBoxCheck;
    }

    private LinearLayout.LayoutParams switchParams() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(this.skin.dp(52.0f), this.skin.dp(30.0f));
        layoutParams.leftMargin = this.skin.dp(12.0f);
        return layoutParams;
    }

    private LinearLayout.LayoutParams trashParams() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(this.skin.dp(36.0f), this.skin.dp(30.0f));
        layoutParams.leftMargin = this.skin.dp(8.0f);
        return layoutParams;
    }

    private LinearLayout.LayoutParams checkParams() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(WRAP, WRAP);
        layoutParams.leftMargin = this.skin.dp(6.0f);
        return layoutParams;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: confirmRemoveAddon, reason: merged with bridge method [inline-methods] */
    public void lambda$renderAddon$11(final GmodAddons.Addon addon) {
        if (this.operationInProgress || this.scanning) {
            return;
        }
        new AlertDialog.Builder(this).setTitle("Delete " + addon.title() + "?").setMessage(addon.local() ? "Deletes this local addon. Keep a copy if you want to restore it later." : "Deletes the addon's files from every collection that uses it. Download it again from Steam to restore it.").setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda54
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmRemoveAddon$18(addon, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmRemoveAddon$18(final GmodAddons.Addon addon, DialogInterface dialogInterface, int i) {
        runAddon("Deleting " + addon.title(), new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda44
            @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
            public final void run() throws Exception {
                this.f$0.lambda$confirmRemoveAddon$17(addon);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmRemoveAddon$17(GmodAddons.Addon addon) throws Exception {
        GmodAddons.remove(this.addonsRoot, this.gmodUser, addon);
    }

    private void renderLocalAddons(List<GmodAddons.Addon> list) {
        StringBuilder sb;
        String string;
        if (list.isEmpty()) {
            return;
        }
        this.modList.addView(this.skin.section("Local addons (added by hand)"), this.skin.below(28.0f));
        for (final GmodAddons.Addon addon : list) {
            final String str = "local/" + addon.id;
            final ToggleButton toggleButton = this.skin.toggle(addon.enabled);
            toggleButton.setEnabled((this.operationInProgress || addon.conflict || addon.builtin) ? false : true);
            toggleButton.setContentDescription(addon.title());
            toggleButton.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda46
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$renderLocalAddons$19(addon, toggleButton, str, view);
                }
            });
            StringBuilder sb2 = new StringBuilder();
            sb2.append(addon.kind == GmodAddons.Kind.LOCAL_GMA ? "Archive " : "Folder ");
            sb2.append(addon.id);
            String string2 = sb2.toString();
            String strTypeName = AddonIconSource.typeName(addon.meta);
            if (addon.builtin) {
                string = "Part of " + getString(R.string.app_name) + ": " + addon.id;
            } else if (addon.conflict) {
                string = string2 + " is in both addons and addons_disabled; remove one copy";
            } else {
                StringBuilder sb3 = new StringBuilder();
                if (addon.author().isEmpty()) {
                    sb = new StringBuilder();
                    sb.append("Local · ");
                } else {
                    sb = new StringBuilder();
                    sb.append("Local · ");
                    sb.append(string2);
                    sb.append(" · ");
                    string2 = addon.author();
                }
                sb.append(string2);
                sb3.append(sb.toString());
                sb3.append(strTypeName.isEmpty() ? "" : " · " + strTypeName);
                string = sb3.toString();
            }
            String str2 = string;
            item(this.modList, addon.builtin ? null : addonKey(addon), this.icons.addon(addon), addon.title(), str2, this.skin.tag(addon.conflict ? "Conflict" : addon.builtin ? getString(R.string.app_name) : GmodAddons.sizeText(addon.size), addon.conflict ? -1548209 : -10787217), toggleButton, null, str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderLocalAddons$19(GmodAddons.Addon addon, ToggleButton toggleButton, String str, View view) {
        switchAddon(addon, toggleButton.isChecked(), str);
    }

    private void renderServerCache(long j) {
        Button buttonSecondary;
        if (j <= 0) {
            return;
        }
        this.modList.addView(this.skin.section("Server content"), this.skin.below(28.0f));
        if (this.selecting) {
            buttonSecondary = null;
        } else {
            buttonSecondary = this.skin.secondary("Clear", new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$renderServerCache$21();
                }
            });
            buttonSecondary.setEnabled(!this.operationInProgress);
        }
        Button button = buttonSecondary;
        this.modList.addView(this.skin.row(this.icons.tile("SRV", false), "Downloaded for multiplayer servers", GmodAddons.sizeText(j) + ". Used only while joining the servers that require it; downloaded again when needed.", button, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderServerCache$20() throws Exception {
        GmodAddons.clearJoinCache(this.addonsRoot);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderServerCache$21() {
        runAddon("Clearing server content", new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda50
            @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
            public final void run() throws Exception {
                this.f$0.lambda$renderServerCache$20();
            }
        });
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void renderCollections(List<GmodAddons.Group> list) {
        String str;
        LinearLayout linearLayoutRow;
        View view;
        if (list.isEmpty()) {
            return;
        }
        this.modList.addView(this.skin.section("Workshop collections"), this.skin.below(28.0f));
        LinearLayout linearLayout = this.modList;
        Skin skin = this.skin;
        if (!this.selecting) {
            str = "Expand a collection to manage its addons individually. Shared addons change in every collection that uses them.";
        } else if (this.filter.active()) {
            str = "The box on a collection picks the addons of it the search shows; expand it to pick them one by one.";
        } else {
            str = "The box on a collection picks all of its addons; expand it to pick them one by one.";
        }
        linearLayout.addView(skin.text(str, 13.0f, -7497309));
        for (final GmodAddons.Group group : list) {
            final String str2 = "collection/" + group.id;
            int iEnabled = group.enabled();
            final List<GmodAddons.Addon> listMembers = this.filter.members(group);
            final ArrayList arrayList = new ArrayList();
            Iterator<GmodAddons.Addon> it = listMembers.iterator();
            while (it.hasNext()) {
                arrayList.add(addonKey(it.next()));
            }
            final LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            linearLayout2.setPadding(this.skin.dp(16.0f), 0, 0, 0);
            boolean z = this.filter.opensForMembers(group) || this.expandedCollections.contains(group.id);
            linearLayout2.setVisibility(z ? 0 : 8);
            if (z) {
                renderGroupMembers(linearLayout2, group, listMembers);
            }
            Runnable runnable = new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda17
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$renderCollections$22(linearLayout2, group, listMembers);
                }
            };
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setGravity(16);
            StringBuilder sb = new StringBuilder();
            sb.append(iEnabled);
            sb.append(" of ");
            sb.append(group.addons.size());
            sb.append(" enabled · ");
            sb.append(GmodAddons.sizeText(group.size()));
            sb.append(group.shared() > 0 ? " · " + group.shared() + " shared" : "");
            sb.append(listMembers.size() < group.addons.size() ? " · " + listMembers.size() + " match" : "");
            String string = sb.toString();
            if (this.selecting) {
                final TextView textViewTag = this.skin.tag("", -10787217);
                linearLayout3.addView(textViewTag);
                final CheckBox checkBox = checkBox("Select every addon of " + group.name());
                linearLayout3.addView(checkBox, checkParams());
                checkBox.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda18
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view2) {
                        this.f$0.lambda$renderCollections$23(arrayList, view2);
                    }
                });
                this.checkMarks.add(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda19
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$renderCollections$24(arrayList, checkBox, textViewTag);
                    }
                });
                linearLayoutRow = this.skin.row(this.icons.collection(group), group.name(), string, linearLayout3, runnable);
                view = checkBox;
            } else {
                final ToggleButton toggleButton = this.skin.toggle(iEnabled == group.addons.size());
                toggleButton.setEnabled(!this.operationInProgress);
                toggleButton.setContentDescription(group.name());
                toggleButton.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda20
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view2) {
                        this.f$0.lambda$renderCollections$26(str2, toggleButton, group, view2);
                    }
                });
                linearLayout3.addView(toggleButton, switchParams());
                Button buttonTrash = this.skin.trash("Delete collection " + group.name(), new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda21
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$renderCollections$27(group);
                    }
                });
                buttonTrash.setEnabled(this.operationInProgress ^ true);
                linearLayout3.addView(buttonTrash, trashParams());
                linearLayoutRow = this.skin.row(this.icons.collection(group), group.name(), string, linearLayout3, runnable);
                linearLayoutRow.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda22
                    @Override // android.view.View.OnLongClickListener
                    public final boolean onLongClick(View view2) {
                        return this.f$0.lambda$renderCollections$28(arrayList, view2);
                    }
                });
                view = toggleButton;
            }
            linearLayoutRow.setContentDescription(group.name() + ", " + iEnabled + " of " + group.addons.size() + " enabled. Show or hide addons.");
            this.modList.addView(linearLayoutRow);
            this.modList.addView(linearLayout2);
            if (str2.equals(this.focusedMod)) {
                view.requestFocus();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderCollections$22(LinearLayout linearLayout, GmodAddons.Group group, List list) {
        if (this.operationInProgress || this.scanning) {
            return;
        }
        if (linearLayout.getVisibility() == 0) {
            this.expandedCollections.remove(group.id);
            linearLayout.setVisibility(8);
            return;
        }
        this.expandedCollections.add(group.id);
        if (linearLayout.getChildCount() == 0) {
            renderGroupMembers(linearLayout, group, list);
        }
        linearLayout.setVisibility(0);
        updateSelection();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderCollections$23(List list, View view) {
        toggleSelected(list);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderCollections$24(List list, CheckBox checkBox, TextView textView) {
        Iterator it = list.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (this.selected.contains((String) it.next())) {
                i++;
            }
        }
        checkBox.setChecked(i == list.size());
        textView.setText(i + "/" + list.size());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderCollections$26(String str, ToggleButton toggleButton, final GmodAddons.Group group, View view) {
        this.focusedMod = str;
        final boolean zIsChecked = toggleButton.isChecked();
        StringBuilder sb = new StringBuilder();
        sb.append(zIsChecked ? "Enabling " : "Disabling ");
        sb.append("collection ");
        sb.append(group.name());
        runAddon(sb.toString(), new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda45
            @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
            public final void run() throws Exception {
                this.f$0.lambda$renderCollections$25(group, zIsChecked);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderCollections$25(GmodAddons.Group group, boolean z) throws Exception {
        GmodAddons.setGroupEnabled(this.addonsRoot, this.gmodUser, group, z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$renderCollections$28(List list, View view) {
        startSelection(list);
        return true;
    }

    private void renderGroupMembers(LinearLayout linearLayout, GmodAddons.Group group, List<GmodAddons.Addon> list) {
        for (GmodAddons.Addon addon : list) {
            renderAddon(linearLayout, addon, "collection/" + group.id + "/addon/" + addon.id);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: confirmRemoveGroup, reason: merged with bridge method [inline-methods] */
    public void lambda$renderCollections$27(final GmodAddons.Group group) {
        String str;
        String str2;
        if (this.operationInProgress || this.scanning) {
            return;
        }
        int iShared = group.shared();
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(this.skin.dp(24.0f), this.skin.dp(12.0f), this.skin.dp(24.0f), 0);
        Skin skin = this.skin;
        StringBuilder sb = new StringBuilder();
        if (iShared == group.addons.size()) {
            str = "Remove this collection from the Mod manager? ";
        } else {
            str = "Delete " + (group.addons.size() - iShared) + " addon(s) used only by this collection? ";
        }
        sb.append(str);
        if (iShared > 0) {
            str2 = "The " + iShared + " shared addon(s) will stay installed in their other collections. ";
        } else {
            str2 = "";
        }
        sb.append(str2);
        sb.append("Download deleted addons again from Steam to restore them.");
        linearLayout.addView(skin.text(sb.toString(), 14.0f, -1643795));
        final CheckBox checkBox = new CheckBox(this);
        checkBox.setText("Also delete " + iShared + " shared addon(s) from all collections");
        checkBox.setTextColor(-1643795);
        if (iShared > 0) {
            linearLayout.addView(checkBox);
        }
        new AlertDialog.Builder(this).setTitle("Delete " + group.name() + "?").setView(linearLayout).setPositiveButton("Delete collection", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda36
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmRemoveGroup$30(checkBox, group, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmRemoveGroup$30(CheckBox checkBox, final GmodAddons.Group group, DialogInterface dialogInterface, int i) {
        final boolean zIsChecked = checkBox.isChecked();
        runAddon("Deleting collection " + group.name(), new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda38
            @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
            public final void run() throws Exception {
                this.f$0.lambda$confirmRemoveGroup$29(group, zIsChecked);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmRemoveGroup$29(GmodAddons.Group group, boolean z) throws Exception {
        GmodAddons.removeGroup(this.addonsRoot, this.gmodUser, group, z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleSelectionMode() {
        if (this.selecting) {
            endSelection();
        } else {
            startSelection(Collections.emptyList());
        }
    }

    private void startSelection(Collection<String> collection) {
        if (this.operationInProgress || this.scanning) {
            return;
        }
        this.selecting = true;
        this.selected.clear();
        this.selected.addAll(collection);
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void endSelection() {
        Button button;
        if (this.selecting) {
            boolean zHasFocus = this.selectionBar.hasFocus();
            this.selecting = false;
            this.selected.clear();
            render();
            if (!zHasFocus || (button = this.selectButton) == null) {
                return;
            }
            button.requestFocus();
        }
    }

    private void toggleSelected(String str) {
        toggleSelected(Collections.singletonList(str));
    }

    private void toggleSelected(Collection<String> collection) {
        if (!this.operationInProgress && !this.scanning) {
            if (this.selected.containsAll(collection)) {
                this.selected.removeAll(collection);
            } else {
                this.selected.addAll(collection);
            }
        }
        updateSelection();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleSelectAll() {
        toggleSelected(new ArrayList(this.visibleKeys));
    }

    private int hiddenSelected() {
        Iterator<String> it = this.selected.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (!this.visibleKeys.contains(it.next())) {
                i++;
            }
        }
        return i;
    }

    private void updateSelection() {
        String str;
        String string;
        if (this.selectionBar == null) {
            return;
        }
        boolean zAddonControlsAvailable = addonControlsAvailable();
        Iterator<Runnable> it = this.checkMarks.iterator();
        while (it.hasNext()) {
            it.next().run();
        }
        boolean z = false;
        this.selectionBar.setVisibility(this.selecting ? 0 : 8);
        this.selectionSpace.setVisibility(this.selecting ? 0 : 8);
        int size = this.visibleKeys.size();
        Button button = this.presetsButton;
        if (button != null) {
            button.setEnabled((!zAddonControlsAvailable || this.selecting || this.addonsRoot == null) ? false : true);
        }
        Button button2 = this.selectButton;
        if (button2 != null) {
            button2.setText(this.selecting ? "Cancel" : "Select");
            this.selectButton.setEnabled(canSelect());
            this.toggleAllButton.setEnabled(canToggleAll());
        }
        if (this.selecting) {
            ModBatch modBatchSelection = selection();
            int iCount = modBatchSelection.count();
            int iHiddenSelected = hiddenSelected();
            long jAddonBytes = modBatchSelection.addonBytes();
            TextView textView = this.selectionCount;
            if (iCount == 0) {
                string = "None selected";
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append(iCount);
                sb.append(" selected");
                String str2 = "";
                if (jAddonBytes > 0) {
                    str = " · " + GmodAddons.sizeText(jAddonBytes);
                } else {
                    str = "";
                }
                sb.append(str);
                if (iHiddenSelected > 0) {
                    str2 = " · " + iHiddenSelected + " hidden by search";
                }
                sb.append(str2);
                string = sb.toString();
            }
            textView.setText(string);
            this.selectAll.setText((size <= 0 || !this.selected.containsAll(this.visibleKeys)) ? "All" : "None");
            this.selectAll.setEnabled(zAddonControlsAvailable && size > 0);
            this.enableSelected.setEnabled(zAddonControlsAvailable && iCount > 0);
            this.disableSelected.setEnabled(zAddonControlsAvailable && iCount > 0);
            Button button3 = this.deleteSelected;
            if (zAddonControlsAvailable && iCount > 0) {
                z = true;
            }
            button3.setEnabled(z);
        }
    }

    private ModBatch selection() {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (String str : this.selected) {
            GmodAddons.Addon addon = this.selectableAddons.get(str);
            if (addon != null) {
                arrayList2.add(addon);
            }
            ModManager.ModEntry modEntry = this.selectableMods.get(str);
            if (modEntry != null) {
                arrayList.add(modEntry);
            }
        }
        return new ModBatch(arrayList, arrayList2);
    }

    private static String mods(int i) {
        if (i == 1) {
            return "1 mod";
        }
        return i + " mods";
    }

    private void setSelectedEnabled(final boolean z) {
        final ModBatch modBatchSelection = selection();
        if (modBatchSelection.count() == 0 || this.operationInProgress || this.scanning) {
            return;
        }
        finishSelection();
        StringBuilder sb = new StringBuilder();
        sb.append(z ? "Enabling " : "Disabling ");
        sb.append(mods(modBatchSelection.count()));
        runAddon(sb.toString(), new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda8
            @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
            public final void run() throws Exception {
                this.f$0.lambda$setSelectedEnabled$31(modBatchSelection, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setSelectedEnabled$31(ModBatch modBatch, boolean z) throws Exception {
        modBatch.setEnabled(this.addonsRoot, this.gmodUser, z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDeleteSelected() {
        String str;
        final ModBatch modBatchSelection = selection();
        final int iCount = modBatchSelection.count();
        if (iCount == 0 || this.operationInProgress || this.scanning) {
            return;
        }
        int iPermanent = modBatchSelection.permanent();
        int iShared = modBatchSelection.shared();
        long jAddonBytes = modBatchSelection.addonBytes();
        if (jAddonBytes > 0) {
            str = "Frees " + GmodAddons.sizeText(jAddonBytes) + ". ";
        } else {
            str = "";
        }
        StringBuilder sb = new StringBuilder(str);
        if (iPermanent == 0) {
            sb.append("Download ");
            sb.append(iCount == 1 ? "it" : "them");
            sb.append(" again from Steam to restore ");
            sb.append(iCount == 1 ? "it." : "them.");
        } else {
            if (iPermanent == iCount) {
                sb.append(iCount == 1 ? "It was" : "These were");
                sb.append(" copied in by hand, so the launcher cannot download ");
                sb.append(iCount == 1 ? "it" : "them");
                sb.append(" again: deleting removes ");
                sb.append(iCount == 1 ? "its" : "their");
                sb.append(" files for good. Turn ");
                sb.append(iCount == 1 ? "it" : "them");
                sb.append(" off instead to keep ");
                sb.append(iCount == 1 ? "it." : "them.");
            } else {
                sb.append("Workshop addons can be downloaded again from Steam, but ");
                sb.append(iPermanent);
                sb.append(iPermanent == 1 ? " was" : " were");
                sb.append(" copied in by hand: deleting removes ");
                sb.append(iPermanent == 1 ? "its" : "their");
                sb.append(" files for good.");
            }
        }
        if (iShared > 0) {
            sb.append(' ');
            sb.append(iShared);
            sb.append(iShared == 1 ? " belongs" : " belong");
            sb.append(" to more than one collection and ");
            sb.append(iShared == 1 ? "is" : "are");
            sb.append(" deleted from all of them.");
        }
        int iHiddenSelected = hiddenSelected();
        if (iHiddenSelected > 0) {
            sb.append(' ');
            sb.append(iHiddenSelected);
            sb.append(iHiddenSelected == 1 ? " of them is" : " of them are");
            sb.append(" picked but not shown by the current search.");
        }
        new AlertDialog.Builder(this).setTitle("Delete " + mods(iCount) + "?").setMessage(sb.toString()).setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda48
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmDeleteSelected$33(iCount, modBatchSelection, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmDeleteSelected$33(int i, final ModBatch modBatch, DialogInterface dialogInterface, int i2) {
        if (this.operationInProgress || this.scanning) {
            return;
        }
        finishSelection();
        runAddon("Deleting " + mods(i), new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda7
            @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
            public final void run() throws Exception {
                this.f$0.lambda$confirmDeleteSelected$32(modBatch);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmDeleteSelected$32(ModBatch modBatch) throws Exception {
        modBatch.delete(this.addonsRoot, this.gmodUser);
    }

    private void finishSelection() {
        this.focusedMod = this.selectionBar.hasFocus() ? "select" : null;
        this.selecting = false;
        this.selected.clear();
        render();
    }

    /* JADX INFO: renamed from: com.gmodvr.flat.ModManagerActivity$2, reason: invalid class name */
    public class AnonymousClass2 implements ModPresetsDialogs.Host {
        public AnonymousClass2() {
        }

        @Override // com.gmodvr.flat.ModPresetsDialogs.Host
        public boolean idle() {
            return (!ModManagerActivity.this.addonControlsAvailable() || ModManagerActivity.this.selecting || ModManagerActivity.this.addonsRoot == null || ModManagerActivity.this.destroyed) ? false : true;
        }

        @Override // com.gmodvr.flat.ModPresetsDialogs.Host
        public File common() {
            return ModManagerActivity.this.addonsRoot;
        }

        @Override // com.gmodvr.flat.ModPresetsDialogs.Host
        public File userGame() {
            return ModManagerActivity.this.gmodUser;
        }

        @Override // com.gmodvr.flat.ModPresetsDialogs.Host
        public List<AddonPresets.Entry> entries() {
            return ModManagerActivity.this.presetEntries;
        }

        @Override // com.gmodvr.flat.ModPresetsDialogs.Host
        public void apply(String str, final AddonPresets.Changes changes, Runnable runnable) {
            ModManagerActivity.this.focusedMod = null;
            ModManagerActivity.this.runAddon(str, new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$2$$ExternalSyntheticLambda0
                @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
                public final void run() throws Exception {
                    this.f$0.lambda$apply$0(changes);
                }
            }, runnable);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$apply$0(AddonPresets.Changes changes) throws Exception {
            ModManagerActivity.this.applyPreset(changes);
        }

        @Override // com.gmodvr.flat.ModPresetsDialogs.Host
        public void status(String str) {
            if (ModManagerActivity.this.destroyed) {
                return;
            }
            ModManagerActivity.this.status.setText(str);
        }

        @Override // com.gmodvr.flat.ModPresetsDialogs.Host
        public void downloadWorkshop(String str) {
            ModManagerActivity.this.startActivity(new Intent(ModManagerActivity.this, (Class<?>) SteamDownloadActivity.class).putExtra("franchise", ModManagerActivity.this.getIntent().getStringExtra("franchise")).putExtra("workshop_item", str));
        }

        @Override // com.gmodvr.flat.ModPresetsDialogs.Host
        public void downloadList(AddonPresets.Download download) {
            if (ModManagerActivity.this.destroyed) {
                return;
            }
            try {
                ModManagerActivity modManagerActivity = ModManagerActivity.this;
                SteamDownloadService.startList(modManagerActivity, download.ids, download.title, download.disabled, SteamDownloadService.savedOrAnonymous(modManagerActivity));
                if (Build.VERSION.SDK_INT >= 33 && ModManagerActivity.this.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
                    ModManagerActivity.this.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9);
                }
                ModManagerActivity.this.startActivity(new Intent(ModManagerActivity.this, (Class<?>) SteamDownloadActivity.class).putExtra("franchise", ModManagerActivity.this.getIntent().getStringExtra("franchise")));
            } catch (Exception e) {
                ModManagerActivity.this.status.setText("Could not download the missing addons: " + e.getMessage());
            }
        }
    }

    private ModPresetsDialogs.Host presetHost() {
        return new AnonymousClass2();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyPreset(AddonPresets.Changes changes) throws IOException {
        ArrayList arrayList = new ArrayList();
        try {
            new ModBatch(Collections.emptyList(), changes.disable).setEnabled(this.addonsRoot, this.gmodUser, false);
        } catch (IOException e) {
            arrayList.add(e.getMessage());
        }
        try {
            new ModBatch(Collections.emptyList(), changes.enable).setEnabled(this.addonsRoot, this.gmodUser, true);
        } catch (IOException e2) {
            arrayList.add(e2.getMessage());
        }
        if (!arrayList.isEmpty()) {
            throw new IOException(String.join("; ", arrayList));
        }
    }

    private boolean canSelect() {
        return addonControlsAvailable() && (this.selecting || !this.visibleKeys.isEmpty());
    }

    private boolean canToggleAll() {
        ModToggleAll modToggleAll;
        return addonControlsAvailable() && !this.selecting && (modToggleAll = this.toggleAll) != null && modToggleAll.count() > 0;
    }

    private String toggleAllTitle() {
        StringBuilder sb = new StringBuilder();
        ModToggleAll modToggleAll = this.toggleAll;
        sb.append((modToggleAll == null || modToggleAll.enable) ? "Enable " : "Disable ");
        sb.append(this.filter.active() ? "shown" : "all");
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleAllMods() {
        String str;
        if (canToggleAll()) {
            final ModToggleAll modToggleAll = this.toggleAll;
            this.focusedMod = "toggle-all";
            if (this.filter.active()) {
                str = mods(modToggleAll.count()) + " shown";
            } else {
                str = "all mods";
            }
            StringBuilder sb = new StringBuilder();
            sb.append(modToggleAll.enable ? "Enabling " : "Disabling ");
            sb.append(str);
            runAddon(sb.toString(), new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda41
                @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
                public final void run() throws Exception {
                    this.f$0.lambda$toggleAllMods$34(modToggleAll);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$toggleAllMods$34(ModToggleAll modToggleAll) throws Exception {
        modToggleAll.apply(this.addonsRoot, this.gmodUser);
    }

    private void setRowsEnabled(View view, boolean z) {
        if ((view instanceof ToggleButton) || (view instanceof Button)) {
            view.setEnabled(z);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                setRowsEnabled(viewGroup.getChildAt(i), z);
            }
        }
    }

    private void runAddon(String str, AddonOperation addonOperation) {
        runAddon(str, addonOperation, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runAddon(final String str, final AddonOperation addonOperation, final Runnable runnable) {
        if (this.operationInProgress || this.scanning || this.destroyed || this.worker.isShutdown()) {
            return;
        }
        this.operationInProgress = true;
        this.refreshGeneration++;
        setRowsEnabled(this.modList, false);
        updateSelection();
        this.status.setText(str + "…");
        this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda47
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$runAddon$36(addonOperation, str, runnable);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$runAddon$36(AddonOperation addonOperation, String str, final Runnable runnable) {
        final String str2;
        try {
            updateGameFiles(addonOperation);
            str2 = "Done: " + str.toLowerCase(Locale.ROOT);
        } catch (Exception e) {
            str2 = "Failed: " + e.getMessage();
        }
        this.ui.post(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda42
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$runAddon$35(str2, runnable);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$runAddon$35(String str, Runnable runnable) {
        this.operationInProgress = false;
        refresh(str);
        if (runnable == null || this.destroyed) {
            return;
        }
        runnable.run();
    }

    private void updateGameFiles(AddonOperation addonOperation) throws Exception {
        synchronized (Storage.CONTENT_EDITS) {
            try {
                if (!Storage.content(this, GameContentProfile.GARRYSMOD).equals(this.addonsRoot)) {
                    throw new IOException("The game storage location changed. Try again after the list refreshes.");
                }
                addonOperation.run();
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void renderSections(List<ModManager.GameSection> list) {
        for (ModManager.GameSection gameSection : list) {
            if (!gameSection.mods.isEmpty()) {
                this.modList.addView(this.skin.section(gameSection.profile.displayName), this.skin.below(28.0f));
                for (final ModManager.ModEntry modEntry : gameSection.mods) {
                    final String str = gameSection.profile.id + "/" + modEntry.name;
                    final ToggleButton toggleButton = this.skin.toggle(modEntry.enabled);
                    toggleButton.setEnabled((this.operationInProgress || modEntry.conflict) ? false : true);
                    toggleButton.setContentDescription(modEntry.name);
                    toggleButton.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda16
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            this.f$0.lambda$renderSections$37(str, modEntry, toggleButton, view);
                        }
                    });
                    ModManager.Kind kind = modEntry.kind;
                    ModManager.Kind kind2 = ModManager.Kind.FOLDER;
                    String str2 = "VPK";
                    String str3 = kind == kind2 ? "Folder" : kind == ModManager.Kind.VPK ? "VPK" : "Mixed";
                    if (kind == kind2) {
                        str2 = "DIR";
                    } else if (kind != ModManager.Kind.VPK) {
                        str2 = "MIX";
                    }
                    LinearLayout linearLayout = this.modList;
                    String strModKey = modKey(gameSection, modEntry);
                    ImageView imageViewTile = this.icons.tile(str2, true ^ modEntry.enabled);
                    String str4 = modEntry.name;
                    Skin skin = this.skin;
                    boolean z = modEntry.conflict;
                    if (z) {
                        str3 = "Conflict";
                    }
                    item(linearLayout, strModKey, imageViewTile, str4, null, skin.tag(str3, z ? -1548209 : -10787217), toggleButton, null, str);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderSections$37(String str, ModManager.ModEntry modEntry, ToggleButton toggleButton, View view) {
        this.focusedMod = str;
        toggleMod(modEntry, toggleButton.isChecked());
    }

    private void toggleMod(final ModManager.ModEntry modEntry, final boolean z) {
        if (this.operationInProgress || this.destroyed || this.worker.isShutdown()) {
            return;
        }
        this.operationInProgress = true;
        this.refreshGeneration++;
        setRowsEnabled(this.modList, false);
        updateSelection();
        TextView textView = this.status;
        StringBuilder sb = new StringBuilder();
        sb.append(z ? "Enabling " : "Disabling ");
        sb.append(modEntry.name);
        sb.append("…");
        textView.setText(sb.toString());
        this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda49
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$toggleMod$41(modEntry, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$toggleMod$41(final ModManager.ModEntry modEntry, final boolean z) {
        try {
            updateGameFiles(new AddonOperation() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda51
                @Override // com.gmodvr.flat.ModManagerActivity.AddonOperation
                public final void run() throws Throwable {
                    ModManager.setEnabled(modEntry, z);
                }
            });
            this.ui.post(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda52
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$toggleMod$39(z, modEntry);
                }
            });
        } catch (Exception e) {
            this.ui.post(new Runnable() { // from class: com.gmodvr.flat.ModManagerActivity$$ExternalSyntheticLambda53
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$toggleMod$40(modEntry, e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$toggleMod$39(boolean z, ModManager.ModEntry modEntry) {
        this.operationInProgress = false;
        StringBuilder sb = new StringBuilder();
        sb.append(z ? "Enabled " : "Disabled ");
        sb.append(modEntry.name);
        sb.append(". Restart GDroid to apply this asset pack change.");
        refresh(sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$toggleMod$40(ModManager.ModEntry modEntry, Exception exc) {
        this.operationInProgress = false;
        refresh("Failed to update " + modEntry.name + ": " + exc.getMessage());
    }
}
