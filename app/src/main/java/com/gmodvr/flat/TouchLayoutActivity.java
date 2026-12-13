package com.gmodvr.flat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.protobuf.DescriptorProtos;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class TouchLayoutActivity extends Activity {
    private static final int EXPORT = 2;
    static final String EXTRA_IN_GAME = "in_game";
    private static final int IMPORT = 1;
    private static final String JOYSTICK_BASE = "vgui/touch/joystick_base";
    private static final String JOYSTICK_KNOB = "vgui/touch/joystick_knob";
    private static final int JOYSTICK_KNOB_IMAGE = 2;
    private static final int JOYSTICK_RING = 1;
    private static final int PICK_IMAGE = 3;
    private LinearLayout body;
    private boolean busy;
    private boolean changed;
    private Button chooseCloseImage;
    private Button chooseImage;
    private Button chooseKnob;
    private Button chooseRing;
    private ControlColorPicker colorPicker;
    private List<CustomButtons.Entry> custom;
    private boolean customChanged;
    private String customStateId;
    private String defaults;
    private Intent deferredPickerData;
    private int deferredPickerRequest;
    private int deferredPickerResult;
    private Button exportButton;
    private File file;
    private TextView help;
    private String imageTarget;
    private int imageTargetJoystick;
    private boolean imageTargetMoreClose;
    private Button importButton;
    private LinearLayout inspector;
    private boolean joystick;
    private TextView joystickHint;
    private LinearLayout joystickImages;
    private TouchLayout layout;
    private LinearLayout moreCloseImages;
    private CheckBox moreEntry;
    private boolean moreOpen;
    private String original;
    private String originalCustom;
    private String pendingExport;
    private Spinner picker;
    private boolean presetUnedited;
    private Button presets;
    private Preview preview;
    private String profileFile;
    private Button reset;
    private Button restoreCloseImage;
    private Button restoreImage;
    private Button restoreKnob;
    private Button restoreRing;
    private Button save;
    private float screenAspect;
    private TouchLayout.Button selected;
    private boolean showHidden;
    private boolean showZones;
    private Skin skin;
    private CheckBox snap;
    private boolean updating;
    private File user;
    private CheckBox visible;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Map<String, Bitmap> icons = new HashMap();
    private final Map<Bitmap, Bitmap> neutralIcons = new HashMap();
    private final Map<String, String> customTextures = new HashMap();
    private final Map<String, CustomButtonImage> uploadedImages = new HashMap();
    private final SeekBar[] fields = new SeekBar[4];
    private final TextView[] labels = new TextView[4];

    public interface FileTask {
        void run() throws IOException;
    }

    public interface NameChosen {
        void chosen(String str);
    }

    @Override // android.app.Activity
    public void onCreate(final Bundle bundle) {
        super.onCreate(bundle);
        this.customStateId = bundle == null ? null : bundle.getString("customStateId");
        this.skin = Skin.of(this, getIntent().getStringExtra("franchise"));
        SharedPreferences sharedPreferences = getSharedPreferences("settings", 0);
        this.joystick = getIntent().getBooleanExtra("touch_show_joystick", sharedPreferences.getBoolean("touch", true) && sharedPreferences.getBoolean("touch_show_joystick", false));
        Point point = new Point();
        getWindowManager().getDefaultDisplay().getRealSize(point);
        this.screenAspect = Math.max(point.x, point.y) / Math.max(1, Math.min(point.x, point.y));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(this.skin.BG);
        Skin.fitSystemBars(linearLayout);
        setContentView(linearLayout);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(this.skin.dp(12.0f), this.skin.dp(4.0f), this.skin.dp(12.0f), this.skin.dp(4.0f));
        linearLayout2.addView(this.skin.secondary("Cancel", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda38
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.cancel();
            }
        }));
        TextView textViewHeading = this.skin.heading("Control layout", 20.0f);
        textViewHeading.setPadding(this.skin.dp(14.0f), 0, 0, 0);
        linearLayout2.addView(textViewHeading, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button buttonSecondary = this.skin.secondary("Presets", new TouchLayoutActivity$$ExternalSyntheticLambda25(this));
        this.presets = buttonSecondary;
        buttonSecondary.setEnabled(false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.rightMargin = this.skin.dp(8.0f);
        linearLayout2.addView(this.presets, layoutParams);
        Button buttonSecondary2 = this.skin.secondary("Reset", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda39
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.reset();
            }
        });
        this.reset = buttonSecondary2;
        linearLayout2.addView(buttonSecondary2);
        Button buttonPrimary = this.skin.primary("Save", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda40
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.save();
            }
        });
        this.save = buttonPrimary;
        buttonPrimary.setEnabled(false);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.leftMargin = this.skin.dp(8.0f);
        linearLayout2.addView(this.save, layoutParams2);
        linearLayout.addView(linearLayout2);
        TextView textViewText = this.skin.text("Loading controls…", 12.0f, -7497309);
        this.help = textViewText;
        textViewText.setPadding(this.skin.dp(14.0f), 0, this.skin.dp(14.0f), this.skin.dp(4.0f));
        linearLayout.addView(this.help);
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.body = linearLayout3;
        linearLayout.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda41
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$2(bundle);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$2(final Bundle bundle) {
        try {
            load(bundle);
            runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda46
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCreate$0(bundle);
                }
            });
        } catch (IOException | RuntimeException e) {
            runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda47
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCreate$1(e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0(Bundle bundle) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        buildEditor(bundle == null ? getIntent().getStringExtra("selected") : bundle.getString("selected"));
        int i = this.deferredPickerRequest;
        if (i != 0) {
            this.deferredPickerRequest = 0;
            onActivityResult(i, this.deferredPickerResult, this.deferredPickerData);
            this.deferredPickerData = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$1(Exception exc) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        this.help.setText("Could not open the layout: " + exc.getMessage());
        this.help.setTextColor(-1548209);
    }

    private void load(Bundle bundle) throws IOException {
        File fileUserDirectory;
        if (bundle != null && bundle.containsKey("draftError")) {
            throw new IOException(bundle.getString("draftError"));
        }
        String str = this.customStateId;
        String strOptString = null;
        JSONObject jSONObjectLoad = str == null ? null : ControlDrafts.load(this, str);
        this.pendingExport = jSONObjectLoad == null ? null : jSONObjectLoad.optString("pendingExport", null);
        this.imageTarget = jSONObjectLoad == null ? null : jSONObjectLoad.optString("imageTarget", null);
        boolean z = true;
        this.imageTargetMoreClose = jSONObjectLoad != null && jSONObjectLoad.optBoolean("imageTargetMoreClose");
        this.imageTargetJoystick = jSONObjectLoad == null ? 0 : jSONObjectLoad.optInt("imageTargetJoystick");
        this.uploadedImages.putAll(TouchLayoutImages.read(jSONObjectLoad == null ? null : jSONObjectLoad.optJSONObject("images")));
        GameContentProfile gameContentProfileForId = GameContentProfile.forId(getIntent().getStringExtra("profile"));
        if (gameContentProfileForId == null) {
            gameContentProfileForId = GameContentProfile.DEFAULT;
        }
        String stringExtra = getIntent().getStringExtra("mod");
        Storage.Lease leaseLock = inGame() ? null : Storage.lock(this);
        try {
            if (stringExtra == null) {
                fileUserDirectory = Storage.user(this, gameContentProfileForId);
            } else {
                fileUserDirectory = GameMod.read(new File(stringExtra)).userDirectory(Storage.root(this), gameContentProfileForId);
            }
            this.user = fileUserDirectory;
            Storage.recoverUser(fileUserDirectory);
            this.profileFile = bundle == null ? TouchLayout.profileFile(text(new File(this.user, "cfg/config.cfg"))) : bundle.getString("profileFile", "touch.cfg");
            String stringExtra2 = getIntent().getStringExtra("touch_profile");
            if (bundle == null && inGame() && stringExtra2 != null && stringExtra2.matches("[A-Za-z0-9_.-]+\\.cfg") && !stringExtra2.contains("..")) {
                this.profileFile = stringExtra2;
            }
            File fileChild = Storage.child(this.user, "cfg/" + this.profileFile);
            this.file = fileChild;
            this.original = bundle == null ? text(fileChild) : bundle.getString("original", "");
            this.defaults = RuntimeAssets.assetText(this, "touch_default.cfg");
            String string = bundle == null ? null : bundle.getString("draft");
            if (string == null) {
                string = this.original.trim().isEmpty() ? this.defaults : this.original;
            }
            this.layout = TouchLayout.parse(string, this.screenAspect);
            this.changed = bundle != null && bundle.getBoolean("changed");
            String strText = text(CustomButtons.file(this));
            if (jSONObjectLoad != null) {
                strText = jSONObjectLoad.optString("originalCustom", strText);
            }
            this.originalCustom = strText;
            if (jSONObjectLoad != null) {
                strOptString = jSONObjectLoad.optString("customDraft", null);
            }
            this.custom = strOptString == null ? CustomButtons.load(CustomButtons.file(this)) : CustomButtons.fromJson(strOptString);
            this.customChanged = bundle != null && bundle.getBoolean("customChanged");
            this.showHidden = bundle != null && bundle.getBoolean("showHidden");
            this.showZones = bundle != null && bundle.getBoolean("showZones");
            if (bundle == null || !bundle.getBoolean("moreOpen")) {
                z = false;
            }
            this.moreOpen = z;
            if (leaseLock != null) {
                leaseLock.close();
            }
            loadArtwork(this.layout, this.custom, this.uploadedImages, this.icons, this.customTextures);
            this.layout.placeSprintForJoystick(this.joystick);
        } catch (Throwable th) {
            if (leaseLock != null) {
                try {
                    leaseLock.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private void loadArtwork(TouchLayout touchLayout, List<CustomButtons.Entry> list, Map<String, CustomButtonImage> map, Map<String, Bitmap> map2, Map<String, String> map3) throws IOException {
        CustomButtonIcons customButtonIcons = new CustomButtonIcons(this);
        for (CustomButtons.Entry entry : list) {
            map2.put(entry.buttonName(), customButtonIcons.bitmap(entry));
            map3.put(entry.buttonName(), CustomButtons.textureName(entry, VtfWriter.rgba8888(256, 256, customButtonIcons.rgba(entry))));
        }
        touchLayout.mergeCustom(list, map3);
        TouchLayoutImages.load(this.user, touchLayout, map);
        for (Map.Entry<String, CustomButtonImage> entry2 : map.entrySet()) {
            map2.put(entry2.getKey(), CustomButtonIcons.bitmap(entry2.getValue()));
        }
        if (touchLayout.buttons.isEmpty()) {
            throw new IOException("This layout has no usable controls.");
        }
        ArrayList<TouchLayout.Button> arrayList = new ArrayList(touchLayout.buttons);
        arrayList.addAll(TouchLayout.parse(this.defaults, touchLayout.screenAspect).buttons);
        for (TouchLayout.Button button : arrayList) {
            if (!button.zone() && !map2.containsKey(button.name) && !map2.containsKey(button.texture)) {
                try {
                    String str = button.texture;
                    map2.put(str, texture(str));
                } catch (IOException | RuntimeException unused) {
                }
            }
        }
        String[] strArr = {JOYSTICK_BASE, JOYSTICK_KNOB, touchLayout.joystickBaseTexture, touchLayout.joystickKnobTexture, touchLayout.moreCloseTexture, "vgui/touch/sb_xg"};
        for (int i = 0; i < 6; i++) {
            String str2 = strArr[i];
            if (!map2.containsKey(str2)) {
                try {
                    map2.put(str2, texture(str2));
                } catch (IOException | RuntimeException unused2) {
                }
            }
        }
    }

    private Bitmap texture(String str) throws IOException {
        InputStream inputStreamNewInputStream;
        if (str.startsWith("vgui/touch/")) {
            inputStreamNewInputStream = getAssets().open("touch_preview/" + str.substring(11) + ".vtf");
        } else {
            inputStreamNewInputStream = Files.newInputStream(Storage.child(this.user, "materials/" + str + ".vtf").toPath(), new OpenOption[0]);
        }
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            Storage.copy(inputStreamNewInputStream, byteArrayOutputStream, 16777216L);
            VtfPreview vtfPreviewDecode = VtfPreview.decode(byteArrayOutputStream.toByteArray());
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(vtfPreviewDecode.pixels, vtfPreviewDecode.width, vtfPreviewDecode.height, Bitmap.Config.ARGB_8888);
            if (inputStreamNewInputStream != null) {
                inputStreamNewInputStream.close();
            }
            return bitmapCreateBitmap;
        } catch (Throwable th) {
            if (inputStreamNewInputStream != null) {
                try {
                    inputStreamNewInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static String text(File file) throws IOException {
        return file.isFile() ? new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8) : "";
    }

    private void buildEditor(String str) {
        TextView textView = this.help;
        StringBuilder sb = new StringBuilder();
        sb.append("Drag a control to move it, or onto ⋯ to put it in the ⋯ menu. Drag its corner to resize. ");
        sb.append(inGame() ? "Save to apply when you return to the game." : "Changes apply the next time the game starts.");
        textView.setText(sb.toString());
        Preview preview = new Preview();
        this.preview = preview;
        this.body.addView(preview, new LinearLayout.LayoutParams(0, -1, 1.0f));
        ScrollView scrollViewScroller = Skin.scroller(this);
        LinearLayout linearLayout = new LinearLayout(this);
        this.inspector = linearLayout;
        linearLayout.setOrientation(1);
        this.inspector.setPadding(this.skin.dp(10.0f), this.skin.dp(8.0f), this.skin.dp(12.0f), this.skin.dp(12.0f));
        this.inspector.setBackgroundColor(this.skin.SURFACE);
        scrollViewScroller.addView(this.inspector);
        this.body.addView(scrollViewScroller, new LinearLayout.LayoutParams(this.skin.dp(212.0f), -1));
        rebuildPicker();
        this.chooseImage = this.skin.secondary("Choose icon image…", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildEditor$3();
            }
        });
        this.restoreImage = this.skin.secondary("Restore preset icon", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda14
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.restoreImage();
            }
        });
        this.inspector.addView(this.chooseImage, this.skin.below(8.0f));
        this.inspector.addView(this.restoreImage, this.skin.below(4.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        this.moreCloseImages = linearLayout2;
        linearLayout2.setOrientation(1);
        this.chooseCloseImage = this.skin.secondary("Choose X icon image…", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda15
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildEditor$4();
            }
        });
        this.restoreCloseImage = this.skin.secondary("Restore preset X icon", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildEditor$5();
            }
        });
        this.moreCloseImages.addView(this.chooseCloseImage);
        this.moreCloseImages.addView(this.restoreCloseImage, this.skin.below(4.0f));
        this.inspector.addView(this.moreCloseImages, this.skin.below(8.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.joystickImages = linearLayout3;
        linearLayout3.setOrientation(1);
        this.chooseRing = this.skin.secondary("Choose joystick ring image…", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildEditor$6();
            }
        });
        this.restoreRing = this.skin.secondary("Restore preset ring", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda18
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildEditor$7();
            }
        });
        this.chooseKnob = this.skin.secondary("Choose joystick knob image…", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda19
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildEditor$8();
            }
        });
        this.restoreKnob = this.skin.secondary("Restore preset knob", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda20
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildEditor$9();
            }
        });
        this.joystickImages.addView(this.chooseRing);
        this.joystickImages.addView(this.restoreRing, this.skin.below(4.0f));
        this.joystickImages.addView(this.chooseKnob, this.skin.below(8.0f));
        this.joystickImages.addView(this.restoreKnob, this.skin.below(4.0f));
        this.joystickImages.addView(this.skin.text("Your knob keeps its own colors, also with Apply color to all buttons, until you pick a color for the move zone itself. The ring is drawn as it is.", 11.0f, -7497309), this.skin.below(4.0f));
        this.inspector.addView(this.joystickImages, this.skin.below(8.0f));
        TextView textViewText = this.skin.text("Turn on Show joystick in Settings to give the joystick your own ring and knob images.", 11.0f, -7497309);
        this.joystickHint = textViewText;
        this.inspector.addView(textViewText, this.skin.below(8.0f));
        this.inspector.addView(this.skin.text("Choose a PNG, JPG or WebP for any button. Transparent areas and proportions are kept.", 11.0f, -7497309), this.skin.below(4.0f));
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.importButton = this.skin.secondary("Import", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda21
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.importControls();
            }
        });
        this.exportButton = this.skin.secondary("Export", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda22
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.exportControls();
            }
        });
        linearLayout4.addView(this.importButton, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = this.skin.dp(6.0f);
        linearLayout4.addView(this.exportButton, layoutParams);
        ControlColorPicker controlColorPicker = new ControlColorPicker(this.skin, new IntConsumer() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda7
            @Override // java.util.function.IntConsumer
            public final void accept(int i) {
                this.f$0.lambda$buildEditor$10(i);
            }
        });
        this.colorPicker = controlColorPicker;
        this.inspector.addView(controlColorPicker, this.skin.below(10.0f));
        this.inspector.addView(this.skin.secondary("Apply color to all buttons", new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$buildEditor$11();
            }
        }), this.skin.below(4.0f));
        this.inspector.addView(linearLayout4, this.skin.below(8.0f));
        String[] strArr = {"Horizontal position", "Vertical position", "Width", "Height"};
        for (final int i = 0; i < this.fields.length; i++) {
            this.labels[i] = this.skin.text("", 12.0f, -7497309);
            this.inspector.addView(this.labels[i], this.skin.below(6.0f));
            SeekBar seekBar = new SeekBar(this);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(this.skin.accent);
            gradientDrawable.setSize(this.skin.dp(8.0f), this.skin.dp(20.0f));
            seekBar.setThumb(gradientDrawable);
            seekBar.setMax(DescriptorProtos.Edition.EDITION_2023_VALUE);
            seekBar.setContentDescription(strArr[i]);
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.gmodvr.flat.TouchLayoutActivity.1
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar seekBar2) {
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar seekBar2) {
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar seekBar2, int i2, boolean z) {
                    if (TouchLayoutActivity.this.updating || !z || TouchLayoutActivity.this.selected == null) {
                        return;
                    }
                    float f = TouchLayoutActivity.this.selected.x1;
                    float f2 = TouchLayoutActivity.this.selected.y1;
                    float fWidth = TouchLayoutActivity.this.selected.width();
                    float fHeight = TouchLayoutActivity.this.selected.height();
                    float f3 = i2 / 1000.0f;
                    int i3 = i;
                    TouchLayoutActivity.this.layout.rect(TouchLayoutActivity.this.selected, i3 == 0 ? f3 : f, i3 == 1 ? f3 : f2, i3 == 2 ? f3 : fWidth, i3 == 3 ? f3 : fHeight);
                    TouchLayoutActivity.this.edited();
                }
            });
            this.fields[i] = seekBar;
            this.inspector.addView(seekBar, new LinearLayout.LayoutParams(-1, this.skin.dp(32.0f)));
        }
        CheckBox checkBoxCheck = this.skin.check("Show button");
        this.visible = checkBoxCheck;
        checkBoxCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda9
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$buildEditor$12(compoundButton, z);
            }
        });
        this.inspector.addView(this.visible, this.skin.below(6.0f));
        CheckBox checkBoxCheck2 = this.skin.check("In the ⋯ menu");
        this.moreEntry = checkBoxCheck2;
        checkBoxCheck2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda10
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$buildEditor$13(compoundButton, z);
            }
        });
        this.inspector.addView(this.moreEntry);
        this.inspector.addView(this.skin.text("Tap ⋯ to open or close its menu. Drop a button on ⋯ to add it, or drag one out of the open menu to take it out. The menu lines its buttons up beside ⋯. The game's layout editor works the same way.", 11.0f, -7497309), this.skin.below(2.0f));
        CheckBox checkBoxCheck3 = this.skin.check("Snap to grid");
        this.snap = checkBoxCheck3;
        checkBoxCheck3.setChecked(this.layout.snap);
        this.snap.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda11
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$buildEditor$14(compoundButton, z);
            }
        });
        this.inspector.addView(this.snap);
        CheckBox checkBoxCheck4 = this.skin.check("Show move / look zones");
        checkBoxCheck4.setChecked(this.showZones);
        checkBoxCheck4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda12
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$buildEditor$15(compoundButton, z);
            }
        });
        this.inspector.addView(checkBoxCheck4);
        CheckBox checkBoxCheck5 = this.skin.check("Show hidden buttons");
        checkBoxCheck5.setChecked(this.showHidden);
        checkBoxCheck5.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda13
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$buildEditor$16(compoundButton, z);
            }
        });
        this.inspector.addView(checkBoxCheck5);
        this.inspector.addView(this.skin.text("Controls stay visible here while editing, even at low opacity.", 11.0f, -7497309), this.skin.below(8.0f));
        this.save.setEnabled(true);
        select(this.layout.find(str) != null ? this.layout.find(str) : firstButton());
        setBusy(this.busy);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$3() {
        pickImage(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$4() {
        pickImage(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$5() {
        changeMoreCloseImage(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$6() {
        pickJoystickImage(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$7() {
        changeJoystickImage(false, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$8() {
        pickJoystickImage(2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$9() {
        changeJoystickImage(true, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$10(int i) {
        TouchLayout.Button button;
        if (this.updating || this.busy || (button = this.selected) == null) {
            return;
        }
        if (button.color() != i || (this.selected.flags & 4096) == 0) {
            this.selected.color(i);
            edited();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$11() {
        if (this.selected == null || this.busy) {
            return;
        }
        this.colorPicker.commitHex();
        int iColor = this.selected.color();
        Iterator<TouchLayout.Button> it = this.layout.buttons.iterator();
        while (it.hasNext()) {
            TouchLayout.Button next = it.next();
            boolean z = next.command.equals("_move") && (!this.layout.customKnob() || next == this.selected);
            if (!next.zone() || z) {
                next.color(iColor);
            }
        }
        edited();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$12(CompoundButton compoundButton, boolean z) {
        TouchLayout.Button button;
        if (this.updating || (button = this.selected) == null) {
            return;
        }
        button.flags = z ? button.flags & (-2) : button.flags | 1;
        edited();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$13(CompoundButton compoundButton, boolean z) {
        TouchLayout.Button button;
        if (this.updating || (button = this.selected) == null || !this.layout.setInMore(button, z)) {
            return;
        }
        revealSelected();
        rebuildPicker();
        edited();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$14(CompoundButton compoundButton, boolean z) {
        TouchLayout touchLayout = this.layout;
        touchLayout.snap = z;
        if (z) {
            for (TouchLayout.Button button : touchLayout.buttons) {
                this.layout.rect(button, button.x1, button.y1, button.width(), button.height());
            }
        }
        edited();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$15(CompoundButton compoundButton, boolean z) {
        this.showZones = z;
        this.preview.invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildEditor$16(CompoundButton compoundButton, boolean z) {
        this.showHidden = z;
        this.preview.invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebuildPicker() {
        Spinner spinner = this.picker;
        if (spinner != null) {
            this.inspector.removeView(spinner);
        }
        ArrayList arrayList = new ArrayList();
        for (final TouchLayout.Button button : this.layout.buttons) {
            CustomButtons.Entry entryOrElse = this.custom.stream().filter(new Predicate() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda2
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return TouchLayoutActivity.lambda$rebuildPicker$17(button, (CustomButtons.Entry) obj);
                }
            }).findFirst().orElse(null);
            String strLabel = entryOrElse == null ? button.label() : "Custom: " + entryOrElse.label;
            if (button.inMore()) {
                strLabel = strLabel + " (⋯ menu)";
            }
            arrayList.add(strLabel);
        }
        Spinner spinner2 = this.skin.spinner(arrayList);
        this.picker = spinner2;
        spinner2.setContentDescription("Select a control");
        this.picker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.gmodvr.flat.TouchLayoutActivity.2
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
                if (TouchLayoutActivity.this.updating) {
                    return;
                }
                TouchLayout.Button button2 = TouchLayoutActivity.this.layout.buttons.get(i);
                if (button2 != TouchLayoutActivity.this.selected && button2.moreButton()) {
                    TouchLayoutActivity.this.moreOpen = true;
                }
                TouchLayoutActivity.this.select(button2);
            }
        });
        this.inspector.addView(this.picker, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$rebuildPicker$17(TouchLayout.Button button, CustomButtons.Entry entry) {
        return entry.buttonName().equals(button.name);
    }

    private TouchLayout.Button firstButton() {
        return this.layout.buttons.stream().filter(new Predicate() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return TouchLayoutActivity.lambda$firstButton$18((TouchLayout.Button) obj);
            }
        }).findFirst().orElse(this.layout.buttons.get(0));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$firstButton$18(TouchLayout.Button button) {
        return (button.zone() || button.hidden() || button.inMore()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void select(TouchLayout.Button button) {
        int iColor;
        boolean z = button != this.selected;
        this.selected = button;
        if (z) {
            revealSelected();
        }
        if (this.fields[0] == null) {
            return;
        }
        this.updating = true;
        this.picker.setSelection(this.layout.buttons.indexOf(button));
        float[] fArr = {button.x1, button.y1, button.width(), button.height()};
        String[] strArr = {"X", "Y", "Width", "Height"};
        int i = 0;
        while (true) {
            SeekBar[] seekBarArr = this.fields;
            if (i >= seekBarArr.length) {
                break;
            }
            seekBarArr[i].setProgress(Math.round(fArr[i] * 1000.0f));
            this.labels[i].setText(String.format(Locale.ROOT, "%s: %.1f%%", strArr[i], Float.valueOf(fArr[i] * 100.0f)));
            i++;
        }
        this.visible.setChecked(!button.hidden());
        this.moreEntry.setChecked(button.inMore());
        boolean z2 = button.command.equals("_move") && (button.flags & 4096) == 0;
        ControlColorPicker controlColorPicker = this.colorPicker;
        if (z2) {
            iColor = this.layout.customKnob() ? -1 : -5570816;
        } else {
            iColor = button.color();
        }
        controlColorPicker.setColor(iColor);
        this.updating = false;
        applyEnabled();
        this.preview.invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void revealSelected() {
        TouchLayout.Button button = this.selected;
        if (button == null) {
            return;
        }
        if (button.inMore()) {
            this.moreOpen = true;
        } else if (this.moreOpen) {
            TouchLayout touchLayout = this.layout;
            if (touchLayout.coveredByMore(this.selected, touchLayout.arrangeMore())) {
                this.moreOpen = false;
            }
        }
    }

    private void applyEnabled() {
        if (this.selected == null || this.moreEntry == null || this.busy) {
            return;
        }
        boolean z = false;
        for (SeekBar seekBar : this.fields) {
            seekBar.setEnabled(true ^ this.selected.inMore());
        }
        this.moreEntry.setEnabled(this.selected.canBeInMore());
        this.chooseImage.setEnabled(!this.selected.zone());
        this.chooseImage.setText(this.selected.moreButton() ? "Choose ⋯ icon image…" : "Choose icon image…");
        this.restoreImage.setText(this.selected.moreButton() ? "Restore preset ⋯ icon" : "Restore preset icon");
        int i = 8;
        this.moreCloseImages.setVisibility(this.selected.moreButton() ? 0 : 8);
        this.chooseCloseImage.setEnabled(this.selected.moreButton());
        this.restoreCloseImage.setEnabled(this.selected.moreButton() && !this.layout.moreCloseTexture.equals("vgui/touch/sb_xg"));
        CustomButtons.Entry entryOrElse = this.custom.stream().filter(new Predicate() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda52
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return this.f$0.lambda$applyEnabled$19((CustomButtons.Entry) obj);
            }
        }).findFirst().orElse(null);
        TouchLayout.Button buttonStockButton = stockButton(this.selected.name);
        this.restoreImage.setEnabled(!this.selected.zone() && (entryOrElse == null ? !(buttonStockButton == null || this.selected.texture.equals(buttonStockButton.texture)) : entryOrElse.image != null));
        boolean zEquals = this.selected.command.equals("_move");
        this.joystickImages.setVisibility((zEquals && this.joystick) ? 0 : 8);
        TextView textView = this.joystickHint;
        if (zEquals && !this.joystick) {
            i = 0;
        }
        textView.setVisibility(i);
        this.chooseRing.setEnabled(zEquals && this.joystick);
        this.chooseKnob.setEnabled(zEquals && this.joystick);
        this.restoreRing.setEnabled(zEquals && this.joystick && !this.layout.joystickBaseTexture.equals(JOYSTICK_BASE));
        Button button = this.restoreKnob;
        if (zEquals && this.joystick && this.layout.customKnob()) {
            z = true;
        }
        button.setEnabled(z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$applyEnabled$19(CustomButtons.Entry entry) {
        return entry.buttonName().equals(this.selected.name);
    }

    private boolean inGame() {
        return getIntent().getBooleanExtra(EXTRA_IN_GAME, false);
    }

    private TouchLayout.Button stockButton(String str) {
        try {
            return TouchLayout.parse(this.defaults, this.screenAspect).find(str);
        } catch (IOException unused) {
            return null;
        }
    }

    private void pickImage(boolean z) {
        TouchLayout.Button button = this.selected;
        if (button == null || button.zone() || this.busy) {
            return;
        }
        if (!z || this.selected.moreButton()) {
            this.imageTarget = this.selected.name;
            this.imageTargetMoreClose = z;
            openPicker(new Intent("android.intent.action.OPEN_DOCUMENT").setType("image/*").addCategory("android.intent.category.OPENABLE"), 3);
        }
    }

    private void pickJoystickImage(int i) {
        TouchLayout.Button button = this.selected;
        if (button == null || !button.command.equals("_move") || !this.joystick || this.busy) {
            return;
        }
        this.imageTarget = this.selected.name;
        this.imageTargetMoreClose = false;
        this.imageTargetJoystick = i;
        openPicker(new Intent("android.intent.action.OPEN_DOCUMENT").setType("image/*").addCategory("android.intent.category.OPENABLE"), 3);
    }

    private void changeJoystickImage(boolean z, CustomButtonImage customButtonImage) {
        String strName;
        TouchLayout.Button button = this.selected;
        if (button == null || !button.command.equals("_move") || this.busy) {
            return;
        }
        if (customButtonImage == null) {
            strName = z ? JOYSTICK_KNOB : JOYSTICK_BASE;
        } else {
            strName = TouchLayoutImages.name(customButtonImage);
        }
        if (customButtonImage != null) {
            this.uploadedImages.put(strName, customButtonImage);
            this.icons.put(strName, CustomButtonIcons.bitmap(customButtonImage));
        }
        if (z) {
            this.layout.joystickKnobTexture = strName;
            if (customButtonImage != null) {
                this.selected.flags &= -4097;
            }
        } else {
            this.layout.joystickBaseTexture = strName;
        }
        edited();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreImage() {
        TouchLayout.Button button = this.selected;
        if (button == null || button.zone() || this.busy) {
            return;
        }
        changeImage(this.selected, null);
    }

    private void changeMoreCloseImage(CustomButtonImage customButtonImage) {
        TouchLayout.Button button = this.selected;
        if (button == null || !button.moreButton() || this.busy) {
            return;
        }
        this.layout.moreCloseTexture = customButtonImage == null ? "vgui/touch/sb_xg" : TouchLayoutImages.name(customButtonImage);
        if (customButtonImage != null) {
            this.uploadedImages.put(this.layout.moreCloseTexture, customButtonImage);
            this.icons.put(this.layout.moreCloseTexture, CustomButtonIcons.bitmap(customButtonImage));
        }
        this.moreOpen = true;
        edited();
    }

    private void changeImage(TouchLayout.Button button, CustomButtonImage customButtonImage) {
        for (int i = 0; i < this.custom.size(); i++) {
            CustomButtons.Entry entry = this.custom.get(i);
            if (entry.buttonName().equals(button.name)) {
                CustomButtons.Entry entryWithImage = entry.withImage(customButtonImage);
                this.custom.set(i, entryWithImage);
                CustomButtonIcons customButtonIcons = new CustomButtonIcons(this);
                String strTextureName = CustomButtons.textureName(entryWithImage, VtfWriter.rgba8888(256, 256, customButtonIcons.rgba(entryWithImage)));
                button.texture = strTextureName;
                this.customTextures.put(button.name, strTextureName);
                this.icons.put(button.name, customButtonIcons.bitmap(entryWithImage));
                this.customChanged = true;
                edited();
                return;
            }
        }
        if (customButtonImage == null) {
            TouchLayout.Button buttonStockButton = stockButton(button.name);
            if (buttonStockButton == null) {
                return;
            } else {
                button.texture = buttonStockButton.texture;
            }
        } else {
            String strName = TouchLayoutImages.name(customButtonImage);
            button.texture = strName;
            this.uploadedImages.put(strName, customButtonImage);
            this.icons.put(button.texture, CustomButtonIcons.bitmap(customButtonImage));
        }
        if (button.moreButton()) {
            this.moreOpen = false;
        }
        edited();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void edited() {
        this.changed = true;
        this.presetUnedited = false;
        select(this.selected);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reset() {
        if (this.preview == null || this.busy) {
            return;
        }
        new AlertDialog.Builder(this).setTitle("Reset control layout?").setMessage("Restore the standard button positions, sizes, colors and icons. Your custom buttons stay. Tap Save to apply.").setPositiveButton("Reset", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda45
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$reset$20(dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$reset$20(DialogInterface dialogInterface, int i) {
        try {
            this.layout.reset(TouchLayout.parse(this.defaults, this.screenAspect), this.custom, this.customTextures);
            this.layout.placeSprintForJoystick(this.joystick);
            rebuildPicker();
            this.moreOpen = false;
            this.selected = firstButton();
            edited();
        } catch (IOException e) {
            error(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save() {
        if (this.layout == null || this.busy) {
            return;
        }
        ControlColorPicker controlColorPicker = this.colorPicker;
        if (controlColorPicker != null) {
            controlColorPicker.commitHex();
        }
        try {
            Storage.Lease leaseLock = inGame() ? null : Storage.lock(this);
            try {
                TouchLayoutImages.install(this.user, this.layout, this.uploadedImages);
                TouchLayoutTransfer.save(this.file, this.original, this.layout.cfg(this.profileFile), CustomButtons.file(this), this.originalCustom, this.customChanged ? this.custom : null);
                this.changed = false;
                Toast.makeText(this, "Control layout saved", 0).show();
                finish();
                if (leaseLock != null) {
                    leaseLock.close();
                }
            } catch (Throwable th) {
                if (leaseLock != null) {
                    try {
                        leaseLock.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException e) {
            error(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importControls() {
        if (this.layout == null || this.busy) {
            return;
        }
        openPicker(new Intent("android.intent.action.OPEN_DOCUMENT").setType("*/*").addCategory("android.intent.category.OPENABLE"), 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exportControls() {
        TouchLayout touchLayout = this.layout;
        if (touchLayout == null || this.busy) {
            return;
        }
        try {
            this.pendingExport = TouchLayoutTransfer.export(touchLayout, this.custom, this.uploadedImages);
            openPicker(new Intent("android.intent.action.CREATE_DOCUMENT").setType("application/json").addCategory("android.intent.category.OPENABLE").putExtra("android.intent.extra.TITLE", "gmod-controls.json"), 2);
        } catch (IOException e) {
            error(e.getMessage());
        }
    }

    public static final class Loaded {
        final List<CustomButtons.Entry> custom;
        final Map<String, CustomButtonImage> images;
        final TouchLayoutTransfer.Imported imported;
        final Map<String, Bitmap> icons = new HashMap();
        final Map<String, String> textures = new HashMap();

        public Loaded(TouchLayoutTransfer.Imported imported, List<CustomButtons.Entry> list) {
            this.imported = imported;
            this.custom = list;
            this.images = new HashMap(imported.images);
        }
    }

    private Loaded prepare(TouchLayoutTransfer.Imported imported, List<CustomButtons.Entry> list) throws IOException {
        List<CustomButtons.Entry> list2 = imported.custom;
        if (list2 != null) {
            list = list2;
        }
        Loaded loaded = new Loaded(imported, list);
        loadArtwork(imported.layout, loaded.custom, loaded.images, loaded.icons, loaded.textures);
        return loaded;
    }

    private void applyLoaded(Loaded loaded) {
        TouchLayoutTransfer.Imported imported = loaded.imported;
        this.layout = imported.layout;
        this.custom = loaded.custom;
        this.customChanged = (imported.custom != null) | this.customChanged;
        this.icons.clear();
        this.icons.putAll(loaded.icons);
        this.neutralIcons.clear();
        this.customTextures.clear();
        this.customTextures.putAll(loaded.textures);
        this.uploadedImages.clear();
        this.uploadedImages.putAll(loaded.images);
        this.changed = true;
        this.presetUnedited = false;
        this.moreOpen = false;
        this.body.removeAllViews();
        this.picker = null;
        buildEditor(null);
        setBusy(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void presets() {
        if (this.preview == null || this.busy) {
            return;
        }
        final List<ControlPresets.Preset> list = ControlPresets.list(ControlPresets.dir(this));
        AlertDialog.Builder negativeButton = new AlertDialog.Builder(this).setTitle("Control presets").setPositiveButton("Save current…", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda50
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$presets$21(dialogInterface, i);
            }
        }).setNegativeButton("Close", (DialogInterface.OnClickListener) null);
        if (list.isEmpty()) {
            negativeButton.setMessage("Save the controls you are editing as a preset, then load it here to switch back to them at any time. A preset keeps the layout, colors, icons and custom buttons, and every game can load it.");
        } else {
            int size = list.size();
            String[] strArr = new String[size];
            for (int i = 0; i < size; i++) {
                strArr[i] = list.get(i).name;
            }
            negativeButton.setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda51
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    this.f$0.lambda$presets$22(list, dialogInterface, i2);
                }
            });
        }
        negativeButton.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$presets$21(DialogInterface dialogInterface, int i) {
        savePresetAs();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$presets$22(List list, DialogInterface dialogInterface, int i) {
        presetActions((ControlPresets.Preset) list.get(i));
    }

    private void presetActions(final ControlPresets.Preset preset) {
        new AlertDialog.Builder(this).setTitle(preset.name).setItems(new String[]{"Load", "Replace with current controls", "Rename…", "Delete"}, new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda58
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$presetActions$23(preset, dialogInterface, i);
            }
        }).setNegativeButton("Back", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda59
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$presetActions$24(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$presetActions$23(ControlPresets.Preset preset, DialogInterface dialogInterface, int i) {
        if (i == 0) {
            confirmLoadPreset(preset);
            return;
        }
        if (i == 1) {
            confirmReplacePreset(preset);
        } else if (i == 2) {
            renamePreset(preset);
        } else {
            confirmDeletePreset(preset);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$presetActions$24(DialogInterface dialogInterface, int i) {
        presets();
    }

    private void askPresetName(String str, String str2, String str3, final NameChosen nameChosen) {
        final EditText editTextInput = this.skin.input("Preset name", 16385);
        editTextInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(40)});
        if (str3 != null) {
            editTextInput.setText(str3);
            editTextInput.setSelection(editTextInput.getText().length());
        }
        final TextView textViewText = this.skin.text("", 12.0f, -1548209);
        textViewText.setVisibility(8);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(this.skin.dp(24.0f), this.skin.dp(8.0f), this.skin.dp(24.0f), 0);
        linearLayout.addView(editTextInput);
        linearLayout.addView(textViewText, this.skin.below(6.0f));
        final AlertDialog alertDialogShow = new AlertDialog.Builder(this).setTitle(str).setView(linearLayout).setPositiveButton(str2, (DialogInterface.OnClickListener) null).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
        final Button button = alertDialogShow.getButton(-1);
        final Runnable runnable = new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda48
            @Override // java.lang.Runnable
            public final void run() {
                TouchLayoutActivity.lambda$askPresetName$25(button, editTextInput);
            }
        };
        editTextInput.addTextChangedListener(new TextWatcher() { // from class: com.gmodvr.flat.TouchLayoutActivity.3
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                textViewText.setVisibility(8);
                runnable.run();
            }
        });
        runnable.run();
        editTextInput.requestFocus();
        button.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda49
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                TouchLayoutActivity.lambda$askPresetName$26(editTextInput, textViewText, alertDialogShow, nameChosen, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$askPresetName$25(Button button, EditText editText) {
        button.setEnabled(!editText.getText().toString().trim().isEmpty());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$askPresetName$26(EditText editText, TextView textView, AlertDialog alertDialog, NameChosen nameChosen, View view) {
        try {
            String strName = ControlPresets.name(editText.getText().toString());
            alertDialog.dismiss();
            nameChosen.chosen(strName);
        } catch (IOException e) {
            textView.setText(e.getMessage());
            textView.setVisibility(0);
        }
    }

    private void savePresetAs() {
        askPresetName("Save as preset", "Save", null, new NameChosen() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda23
            @Override // com.gmodvr.flat.TouchLayoutActivity.NameChosen
            public final void chosen(String str) {
                this.f$0.lambda$savePresetAs$28(str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$savePresetAs$28(final String str) {
        ControlPresets.Preset presetFind = ControlPresets.find(ControlPresets.dir(this), str);
        if (presetFind == null) {
            writePreset(str);
            return;
        }
        new AlertDialog.Builder(this).setTitle("Replace preset “" + presetFind.name + "”?").setMessage("There is already a preset with this name. Replace it with the controls you are editing?").setPositiveButton("Replace", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda42
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$savePresetAs$27(str, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$savePresetAs$27(String str, DialogInterface dialogInterface, int i) {
        writePreset(str);
    }

    private void confirmReplacePreset(final ControlPresets.Preset preset) {
        new AlertDialog.Builder(this).setTitle("Replace preset “" + preset.name + "”?").setMessage("The preset will hold the controls you are editing instead of its own.").setPositiveButton("Replace", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda43
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmReplacePreset$29(preset, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda44
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmReplacePreset$30(preset, dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmReplacePreset$29(ControlPresets.Preset preset, DialogInterface dialogInterface, int i) {
        writePreset(preset.name);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmReplacePreset$30(ControlPresets.Preset preset, DialogInterface dialogInterface, int i) {
        presetActions(preset);
    }

    private void writePreset(final String str) {
        if (this.preview == null || this.busy) {
            return;
        }
        ControlColorPicker controlColorPicker = this.colorPicker;
        if (controlColorPicker != null) {
            controlColorPicker.commitHex();
        }
        try {
            final String strExport = TouchLayoutTransfer.export(this.layout, this.custom, this.uploadedImages);
            final File fileDir = ControlPresets.dir(this);
            presetWork("Saving preset…", "Could not save the preset", new FileTask() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda55
                @Override // com.gmodvr.flat.TouchLayoutActivity.FileTask
                public final void run() throws IOException {
                    ControlPresets.save(fileDir, str, strExport);
                }
            }, new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda56
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$writePreset$32(str);
                }
            });
        } catch (IOException e) {
            error("Could not save the preset: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$writePreset$32(String str) {
        Toast.makeText(this, "Saved preset “" + str + "”", 0).show();
    }

    private void confirmLoadPreset(final ControlPresets.Preset preset) {
        if (!this.changed || this.presetUnedited) {
            loadPreset(preset);
            return;
        }
        new AlertDialog.Builder(this).setTitle("Load preset “" + preset.name + "”?").setMessage("It replaces the changes you have not saved.").setPositiveButton("Load", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda53
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmLoadPreset$33(preset, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmLoadPreset$33(ControlPresets.Preset preset, DialogInterface dialogInterface, int i) {
        loadPreset(preset);
    }

    private void loadPreset(final ControlPresets.Preset preset) {
        if (this.preview == null || this.busy) {
            return;
        }
        final List<CustomButtons.Entry> list = this.custom;
        final String string = this.help.getText().toString();
        setBusy(true);
        this.help.setText("Loading preset…");
        this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda35
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$loadPreset$36(preset, list, string);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$loadPreset$36(final ControlPresets.Preset preset, List list, final String str) {
        try {
            InputStream inputStreamOpen = ControlPresets.open(preset);
            try {
                final Loaded loadedPrepare = prepare(TouchLayoutTransfer.read(inputStreamOpen, this.screenAspect), list);
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
                runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda36
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$loadPreset$34(loadedPrepare, preset);
                    }
                });
            } catch (Throwable th) {
                if (inputStreamOpen != null) {
                    try {
                        inputStreamOpen.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException e) {
            e = e;
            runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda37
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$loadPreset$35(str, e);
                }
            });
        } catch (RuntimeException e2) {
            e = e2;
            runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda37
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$loadPreset$35(str, e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$loadPreset$34(Loaded loaded, ControlPresets.Preset preset) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        applyLoaded(loaded);
        this.presetUnedited = true;
        this.help.setText("Loaded preset “" + preset.name + "”. Tap Save to apply it.");
        Toast.makeText(this, "Preset loaded — tap Save to apply", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$loadPreset$35(String str, Exception exc) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        setBusy(false);
        this.help.setText(str);
        error("Could not load the preset: " + exc.getMessage());
    }

    private void renamePreset(final ControlPresets.Preset preset) {
        askPresetName("Rename preset", "Rename", preset.name, new NameChosen() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda5
            @Override // com.gmodvr.flat.TouchLayoutActivity.NameChosen
            public final void chosen(String str) {
                this.f$0.lambda$renamePreset$38(preset, str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renamePreset$38(final ControlPresets.Preset preset, final String str) {
        final File fileDir = ControlPresets.dir(this);
        presetWork("Renaming preset…", "Could not rename the preset", new FileTask() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda24
            @Override // com.gmodvr.flat.TouchLayoutActivity.FileTask
            public final void run() throws IOException {
                ControlPresets.rename(fileDir, preset, str);
            }
        }, new TouchLayoutActivity$$ExternalSyntheticLambda25(this));
    }

    private void confirmDeletePreset(final ControlPresets.Preset preset) {
        new AlertDialog.Builder(this).setTitle("Delete preset “" + preset.name + "”?").setMessage("The controls you are editing, and the game's controls, stay as they are.").setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmDeletePreset$40(preset, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmDeletePreset$41(preset, dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmDeletePreset$40(final ControlPresets.Preset preset, DialogInterface dialogInterface, int i) {
        presetWork("Deleting preset…", "Could not delete the preset", new FileTask() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda34
            @Override // com.gmodvr.flat.TouchLayoutActivity.FileTask
            public final void run() throws IOException {
                ControlPresets.delete(preset);
            }
        }, new TouchLayoutActivity$$ExternalSyntheticLambda25(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmDeletePreset$41(ControlPresets.Preset preset, DialogInterface dialogInterface, int i) {
        presetActions(preset);
    }

    private void presetWork(String str, final String str2, final FileTask fileTask, final Runnable runnable) {
        final String string = this.help.getText().toString();
        setBusy(true);
        this.help.setText(str);
        this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda57
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$presetWork$43(fileTask, string, runnable, str2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$presetWork$43(FileTask fileTask, final String str, final Runnable runnable, final String str2) {
        try {
            fileTask.run();
            e = null;
        } catch (IOException e) {
            e = e;
        } catch (RuntimeException e2) {
            e = e2;
        }
        final Exception exc = e;
        runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$presetWork$42(str, exc, runnable, str2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$presetWork$42(String str, Exception exc, Runnable runnable, String str2) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        setBusy(false);
        this.help.setText(str);
        if (exc == null) {
            runnable.run();
            return;
        }
        error(str2 + ": " + exc.getMessage());
    }

    private void openPicker(Intent intent, int i) {
        try {
            startActivityForResult(intent, i);
        } catch (ActivityNotFoundException | SecurityException e) {
            this.pendingExport = null;
            if (i == 3) {
                this.imageTarget = null;
                this.imageTargetMoreClose = false;
                this.imageTargetJoystick = 0;
            }
            error("Could not open the file picker. " + e.getMessage());
        }
    }

    @Override // android.app.Activity
    public void onActivityResult(final int i, int i2, Intent intent) {
        String str;
        super.onActivityResult(i, i2, intent);
        if (i == 1 || i == 2 || i == 3) {
            if (this.preview == null) {
                this.deferredPickerRequest = i;
                this.deferredPickerResult = i2;
                this.deferredPickerData = intent;
                return;
            }
            if (i2 != -1 || intent == null || intent.getData() == null) {
                if (i == 2) {
                    this.pendingExport = null;
                }
                if (i == 3) {
                    this.imageTarget = null;
                    this.imageTargetMoreClose = false;
                    this.imageTargetJoystick = 0;
                    return;
                }
                return;
            }
            final Uri data = intent.getData();
            final String str2 = this.pendingExport;
            final String str3 = this.imageTarget;
            final boolean z = this.imageTargetMoreClose;
            final int i3 = this.imageTargetJoystick;
            if (i == 3) {
                this.imageTarget = null;
                this.imageTargetMoreClose = false;
                this.imageTargetJoystick = 0;
            }
            if (i == 2) {
                this.pendingExport = null;
            }
            final String string = this.help.getText().toString();
            final List<CustomButtons.Entry> list = this.custom;
            setBusy(true);
            TextView textView = this.help;
            if (i == 3) {
                str = "Opening image…";
            } else {
                str = i == 1 ? "Importing controls…" : "Exporting controls…";
            }
            textView.setText(str);
            this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda54
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onActivityResult$51(i, data, string, str3, i3, z, str2, list);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$51(final int i, Uri uri, final String str, final String str2, final int i2, final boolean z, String str3, List list) {
        try {
            if (i == 3) {
                InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(uri);
                try {
                    final CustomButtonImage customButtonImageImportImage = CustomButtonIcons.importImage(inputStreamOpenInputStream);
                    if (inputStreamOpenInputStream != null) {
                        inputStreamOpenInputStream.close();
                    }
                    runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda26
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onActivityResult$44(str, str2, i2, customButtonImageImportImage, z);
                        }
                    });
                    return;
                } catch (Throwable th) {
                    if (inputStreamOpenInputStream != null) {
                        try {
                            inputStreamOpenInputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
            if (i != 2) {
                InputStream inputStreamOpenInputStream2 = getContentResolver().openInputStream(uri);
                try {
                    final TouchLayoutTransfer.Imported imported = TouchLayoutTransfer.read(inputStreamOpenInputStream2, this.screenAspect);
                    if (inputStreamOpenInputStream2 != null) {
                        inputStreamOpenInputStream2.close();
                    }
                    final Loaded loadedPrepare = prepare(imported, list);
                    runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda28
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onActivityResult$49(loadedPrepare, imported, str);
                        }
                    });
                    return;
                } catch (Throwable th3) {
                    if (inputStreamOpenInputStream2 != null) {
                        try {
                            inputStreamOpenInputStream2.close();
                        } catch (Throwable th4) {
                            th3.addSuppressed(th4);
                        }
                    }
                    throw th3;
                }
            }
            if (str3 == null) {
                throw new IOException("The export was interrupted. Tap Export to try again.");
            }
            OutputStream outputStreamOpenOutputStream = getContentResolver().openOutputStream(uri, "wt");
            try {
                if (outputStreamOpenOutputStream == null) {
                    throw new IOException("Could not write the selected file.");
                }
                outputStreamOpenOutputStream.write(str3.getBytes(StandardCharsets.UTF_8));
                outputStreamOpenOutputStream.close();
                runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda27
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onActivityResult$45(str);
                    }
                });
            } catch (Throwable th5) {
                if (outputStreamOpenOutputStream != null) {
                    try {
                        outputStreamOpenOutputStream.close();
                    } catch (Throwable th6) {
                        th5.addSuppressed(th6);
                    }
                }
                throw th5;
            }
        } catch (IOException e) {
            e = e;
            runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda29
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onActivityResult$50(str, i, e);
                }
            });
        } catch (RuntimeException e2) {
            e = e2;
            runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda29
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onActivityResult$50(str, i, e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$44(String str, String str2, int i, CustomButtonImage customButtonImage, boolean z) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        setBusy(false);
        this.help.setText(str);
        TouchLayout.Button buttonFind = this.layout.find(str2);
        if (buttonFind != null && i != 0) {
            if (buttonFind.command.equals("_move")) {
                select(buttonFind);
                changeJoystickImage(i == 2, customButtonImage);
                return;
            }
            return;
        }
        if (buttonFind == null || buttonFind.zone()) {
            return;
        }
        if (z && buttonFind.moreButton()) {
            select(buttonFind);
            changeMoreCloseImage(customButtonImage);
        } else {
            if (z) {
                return;
            }
            changeImage(buttonFind, customButtonImage);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$45(String str) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        setBusy(false);
        this.help.setText(str);
        Toast.makeText(this, "Controls exported", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$49(final Loaded loaded, final TouchLayoutTransfer.Imported imported, final String str) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        final Runnable runnable = new Runnable() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda30
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onActivityResult$46(loaded, imported);
            }
        };
        List<CustomButtons.Entry> listCommandButtons = imported.commandButtons();
        if (listCommandButtons.isEmpty()) {
            runnable.run();
            return;
        }
        StringBuilder sb = new StringBuilder("These buttons run console commands when you tap them. Import only if you trust where the file came from.\n");
        for (CustomButtons.Entry entry : listCommandButtons) {
            sb.append("\n");
            sb.append(entry.label);
            sb.append(":  ");
            sb.append(entry.consoleCommand);
        }
        new AlertDialog.Builder(this).setTitle("Import command buttons?").setMessage(sb).setPositiveButton("Import", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda31
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                runnable.run();
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda32
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                this.f$0.lambda$onActivityResult$48(imported, str, dialogInterface);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$46(Loaded loaded, TouchLayoutTransfer.Imported imported) {
        String str;
        applyLoaded(loaded);
        TextView textView = this.help;
        if (imported.custom == null) {
            str = "Layout imported. Tap Save to apply. Your custom buttons are kept.";
        } else {
            str = "Controls imported. Tap Save to apply the layout and replace your custom buttons.";
        }
        textView.setText(str);
        Toast.makeText(this, "Controls imported — tap Save to apply", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$48(TouchLayoutTransfer.Imported imported, String str, DialogInterface dialogInterface) {
        if (this.layout != imported.layout) {
            setBusy(false);
            this.help.setText(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$50(String str, int i, Exception exc) {
        String str2;
        if (isFinishing() || isDestroyed()) {
            return;
        }
        setBusy(false);
        this.help.setText(str);
        StringBuilder sb = new StringBuilder();
        sb.append("Could not ");
        if (i == 3) {
            str2 = "open image";
        } else {
            str2 = i == 1 ? "import controls" : "export controls";
        }
        sb.append(str2);
        sb.append(": ");
        sb.append(exc.getMessage());
        error(sb.toString());
    }

    private void setBusy(boolean z) {
        this.busy = z;
        enable(this.body, !z);
        applyEnabled();
        this.save.setEnabled((this.busy || this.layout == null) ? false : true);
        this.reset.setEnabled((this.busy || this.layout == null) ? false : true);
        this.presets.setEnabled((this.busy || this.preview == null) ? false : true);
    }

    private static void enable(View view, boolean z) {
        view.setEnabled(z);
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                enable(viewGroup.getChildAt(i), z);
            }
        }
    }

    private void error(String str) {
        new AlertDialog.Builder(this).setTitle("Control layout").setMessage(str).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancel() {
        if (this.busy) {
            return;
        }
        if (this.changed) {
            new AlertDialog.Builder(this).setTitle("Discard layout changes?").setPositiveButton("Discard", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.TouchLayoutActivity$$ExternalSyntheticLambda33
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    this.f$0.lambda$cancel$52(dialogInterface, i);
                }
            }).setNegativeButton("Keep editing", (DialogInterface.OnClickListener) null).show();
        } else {
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$cancel$52(DialogInterface dialogInterface, int i) {
        finish();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        cancel();
    }

    @Override // android.app.Activity
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        if (this.preview != null) {
            bundle.putString("draft", this.layout.cfg(this.profileFile));
            bundle.putString("original", this.original);
            bundle.putString("profileFile", this.profileFile);
            bundle.putBoolean("changed", this.changed);
            try {
                String strSave = ControlDrafts.save(this, this.customStateId, new JSONObject().put("originalCustom", this.originalCustom).put("customDraft", CustomButtons.toJson(this.custom)).put("pendingExport", this.pendingExport).put("imageTarget", this.imageTarget).put("imageTargetMoreClose", this.imageTargetMoreClose).put("imageTargetJoystick", this.imageTargetJoystick).put("images", TouchLayoutImages.json(this.uploadedImages)));
                this.customStateId = strSave;
                bundle.putString("customStateId", strSave);
            } catch (IOException | JSONException e) {
                bundle.putString("draftError", "Could not restore the control editor draft: " + e.getMessage());
            }
            bundle.putBoolean("customChanged", this.customChanged);
            bundle.putBoolean("showHidden", this.showHidden);
            bundle.putBoolean("showZones", this.showZones);
            bundle.putBoolean("moreOpen", this.moreOpen);
            TouchLayout.Button button = this.selected;
            bundle.putString("selected", button == null ? null : button.name);
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        this.worker.shutdownNow();
        if (isFinishing()) {
            ControlDrafts.delete(this, this.customStateId);
        }
        super.onDestroy();
    }

    public final class Preview extends View {
        private float downX;
        private float downY;
        private float dragX;
        private float dragY;
        private int finger;
        private float fingerX;
        private float fingerY;
        private List<TouchLayout.Button> menu;
        private boolean menuOpen;
        private boolean moved;
        private final Paint paint;
        private boolean resizing;
        private final RectF screen;
        private final int slop;

        public Preview() {
            super(TouchLayoutActivity.this);
            this.paint = new Paint(3);
            this.screen = new RectF();
            this.menu = new ArrayList();
            this.finger = -1;
            this.slop = ViewConfiguration.get(TouchLayoutActivity.this).getScaledTouchSlop();
            setContentDescription("Game screen preview. Select a control to edit its color, position and size.");
        }

        private TouchLayout.Button dragged() {
            if (this.finger == -1 || !this.moved) {
                return null;
            }
            return TouchLayoutActivity.this.selected;
        }

        private RectF bounds(TouchLayout.Button button) {
            RectF rectF = this.screen;
            float fWidth = rectF.left + (button.x1 * rectF.width());
            RectF rectF2 = this.screen;
            float fHeight = rectF2.top + (button.y1 * rectF2.height());
            RectF rectF3 = this.screen;
            float fWidth2 = rectF3.left + (button.x2 * rectF3.width());
            RectF rectF4 = this.screen;
            return new RectF(fWidth, fHeight, fWidth2, rectF4.top + (button.y2 * rectF4.height()));
        }

        private void arrangeMenu() {
            this.menu = TouchLayoutActivity.this.layout.arrangeMore(dragged());
            this.menuOpen = TouchLayoutActivity.this.moreOpen && TouchLayoutActivity.this.layout.moreAnchor() != null;
        }

        private boolean showing(TouchLayout.Button button) {
            if (button == TouchLayoutActivity.this.selected) {
                return true;
            }
            if (button.inMore()) {
                return this.menuOpen && this.menu.contains(button);
            }
            if (this.menuOpen && TouchLayoutActivity.this.layout.coveredByMore(button, this.menu)) {
                return false;
            }
            if (stick(button)) {
                return true;
            }
            return (!button.hidden() || TouchLayoutActivity.this.showHidden) && (!button.zone() || TouchLayoutActivity.this.showZones);
        }

        private boolean stick(TouchLayout.Button button) {
            return TouchLayoutActivity.this.joystick && button.command.equals("_move") && !button.hidden();
        }

        private boolean stickOnly(TouchLayout.Button button) {
            return (!stick(button) || button == TouchLayoutActivity.this.selected || TouchLayoutActivity.this.showZones) ? false : true;
        }

        private RectF stickBounds(RectF rectF) {
            float f = rectF.left;
            RectF rectF2 = this.screen;
            float f2 = rectF2.left;
            float f3 = f - f2;
            float f4 = rectF.top;
            float f5 = rectF2.top;
            float[] fArrStickRest = TouchLayout.stickRest(f3, f4 - f5, rectF.right - f2, rectF.bottom - f5, rectF2.width(), this.screen.height());
            RectF rectF3 = this.screen;
            float f6 = rectF3.left + fArrStickRest[0];
            float f7 = rectF3.top + fArrStickRest[1];
            float f8 = fArrStickRest[2];
            return new RectF(f6 - f8, f7 - f8, f6 + f8, f7 + f8);
        }

        private void drawStick(Canvas canvas, TouchLayout.Button button, RectF rectF) {
            RectF rectFStickBounds = stickBounds(rectF);
            float fWidth = (rectFStickBounds.width() / 2.0f) * 0.362f;
            boolean z = (button.flags & 4096) != 0;
            Bitmap bitmap = (Bitmap) TouchLayoutActivity.this.icons.get(TouchLayoutActivity.this.layout.joystickBaseTexture);
            if (bitmap == null) {
                bitmap = (Bitmap) TouchLayoutActivity.this.icons.get(TouchLayoutActivity.JOYSTICK_BASE);
            }
            drawArt(canvas, bitmap, null, -1946157056, rectFStickBounds);
            Bitmap bitmapNeutral = (Bitmap) TouchLayoutActivity.this.icons.get(TouchLayoutActivity.this.layout.joystickKnobTexture);
            if (bitmapNeutral == null) {
                bitmapNeutral = (Bitmap) TouchLayoutActivity.this.icons.get(TouchLayoutActivity.JOYSTICK_KNOB);
            }
            if (z) {
                bitmapNeutral = neutral(bitmapNeutral);
            }
            drawArt(canvas, bitmapNeutral, z ? Integer.valueOf(button.color()) : null, z ? (button.color() & 16777215) | (-1090519040) : -1079312640, new RectF(rectFStickBounds.centerX() - fWidth, rectFStickBounds.centerY() - fWidth, rectFStickBounds.centerX() + fWidth, rectFStickBounds.centerY() + fWidth));
        }

        private void drawArt(Canvas canvas, Bitmap bitmap, Integer num, int i, RectF rectF) {
            this.paint.setStyle(Paint.Style.FILL);
            if (bitmap != null) {
                this.paint.setColor(-1);
                if (num != null) {
                    this.paint.setColorFilter(new PorterDuffColorFilter(num.intValue(), PorterDuff.Mode.MULTIPLY));
                }
                canvas.drawBitmap(bitmap, (Rect) null, rectF, this.paint);
                this.paint.setColorFilter(null);
                return;
            }
            this.paint.setColor(i);
            canvas.drawOval(rectF, this.paint);
        }

        private Bitmap artwork(TouchLayout.Button button) {
            Map map;
            String str;
            if (TouchLayoutActivity.this.icons.containsKey(button.name)) {
                map = TouchLayoutActivity.this.icons;
                str = button.name;
            } else {
                map = TouchLayoutActivity.this.icons;
                str = button.texture;
            }
            Bitmap bitmap = (Bitmap) map.get(str);
            if (this.menuOpen && button.moreButton() && TouchLayoutActivity.this.icons.get(TouchLayoutActivity.this.layout.moreCloseTexture) != null) {
                bitmap = (Bitmap) TouchLayoutActivity.this.icons.get(TouchLayoutActivity.this.layout.moreCloseTexture);
            }
            return (bitmap == null || (button.flags & 4096) == 0) ? bitmap : neutral(bitmap);
        }

        private Bitmap neutral(Bitmap bitmap) {
            if (bitmap == null) {
                return null;
            }
            Bitmap bitmap2 = (Bitmap) TouchLayoutActivity.this.neutralIcons.get(bitmap);
            if (bitmap2 != null) {
                return bitmap2;
            }
            int width = bitmap.getWidth() * bitmap.getHeight();
            int[] iArr = new int[width];
            bitmap.getPixels(iArr, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
            for (int i = 0; i < width; i++) {
                int i2 = iArr[i];
                int iMax = Math.max((i2 >>> 16) & 255, Math.max((i2 >>> 8) & 255, i2 & 255));
                iArr[i] = (i2 & (-16777216)) | (iMax << 16) | (iMax << 8) | iMax;
            }
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(iArr, bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
            TouchLayoutActivity.this.neutralIcons.put(bitmap, bitmapCreateBitmap);
            return bitmapCreateBitmap;
        }

        @Override // android.view.View
        public void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float fDp = TouchLayoutActivity.this.skin.dp(12.0f) * 2.0f;
            float fMin = Math.min(Math.max(1.0f, getWidth() - fDp), Math.max(1.0f, getHeight() - fDp) * TouchLayoutActivity.this.screenAspect);
            float f = fMin / TouchLayoutActivity.this.screenAspect;
            this.screen.set((getWidth() - fMin) / 2.0f, (getHeight() - f) / 2.0f, (getWidth() + fMin) / 2.0f, (getHeight() + f) / 2.0f);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(-15194578);
            canvas.drawRect(this.screen, this.paint);
            this.paint.setStrokeWidth(TouchLayoutActivity.this.skin.dp(1.0f));
            this.paint.setColor(-14536132);
            for (int i = 1; i < 10; i++) {
                RectF rectF = this.screen;
                float f2 = i;
                float fWidth = rectF.left + ((rectF.width() * f2) / 10.0f);
                RectF rectF2 = this.screen;
                float fHeight = rectF2.top + ((rectF2.height() * f2) / 10.0f);
                RectF rectF3 = this.screen;
                canvas.drawLine(fWidth, rectF3.top, fWidth, rectF3.bottom, this.paint);
                RectF rectF4 = this.screen;
                canvas.drawLine(rectF4.left, fHeight, rectF4.right, fHeight, this.paint);
            }
            this.paint.setColor(-10787217);
            float fCenterX = this.screen.centerX();
            float fCenterY = this.screen.centerY();
            canvas.drawLine(fCenterX - TouchLayoutActivity.this.skin.dp(6.0f), fCenterY, fCenterX + TouchLayoutActivity.this.skin.dp(6.0f), fCenterY, this.paint);
            canvas.drawLine(fCenterX, fCenterY - TouchLayoutActivity.this.skin.dp(6.0f), fCenterX, fCenterY + TouchLayoutActivity.this.skin.dp(6.0f), this.paint);
            canvas.save();
            canvas.clipRect(this.screen);
            arrangeMenu();
            int i2 = 0;
            while (true) {
                if (i2 >= 2) {
                    break;
                }
                for (TouchLayout.Button button : TouchLayoutActivity.this.layout.buttons) {
                    if (showing(button)) {
                        if ((i2 == 0) == button.zone()) {
                            RectF rectFBounds = bounds(button);
                            Bitmap bitmapArtwork = artwork(button);
                            Paint paint = this.paint;
                            Paint.Style style = Paint.Style.FILL;
                            paint.setStyle(style);
                            if (bitmapArtwork != null) {
                                this.paint.setColorFilter(new PorterDuffColorFilter(button.color(), PorterDuff.Mode.MULTIPLY));
                                this.paint.setAlpha((int) (button.a * (button.hidden() ? 0.4f : 1.0f)));
                                canvas.drawBitmap(bitmapArtwork, (Rect) null, rectFBounds, this.paint);
                                this.paint.setColorFilter(null);
                                this.paint.setAlpha(255);
                            } else if (stickOnly(button)) {
                                drawStick(canvas, button, rectFBounds);
                            } else {
                                this.paint.setColor(Color.argb(button.zone() ? 32 : 112, button.r, button.g, button.b));
                                canvas.drawRect(rectFBounds, this.paint);
                                if (stick(button)) {
                                    drawStick(canvas, button, rectFBounds);
                                }
                                this.paint.setColor(button.color());
                                this.paint.setStyle(Paint.Style.STROKE);
                                canvas.drawRect(rectFBounds, this.paint);
                                this.paint.setStyle(style);
                                this.paint.setTextSize(TouchLayoutActivity.this.skin.dp(button.zone() ? 13.0f : 10.0f));
                                this.paint.setTypeface(Typeface.DEFAULT_BOLD);
                                this.paint.setTextAlign(Paint.Align.CENTER);
                                canvas.drawText(button.label(), rectFBounds.centerX(), rectFBounds.centerY() - ((this.paint.ascent() + this.paint.descent()) / 2.0f), this.paint);
                            }
                            if (button == TouchLayoutActivity.this.selected) {
                                this.paint.setColor(TouchLayoutActivity.this.skin.accent);
                                this.paint.setStyle(Paint.Style.STROKE);
                                this.paint.setStrokeWidth(TouchLayoutActivity.this.skin.dp(2.0f));
                                canvas.drawRect(rectFBounds, this.paint);
                                this.paint.setStyle(style);
                                canvas.drawRect(rectFBounds.right - TouchLayoutActivity.this.skin.dp(6.0f), rectFBounds.bottom - TouchLayoutActivity.this.skin.dp(6.0f), TouchLayoutActivity.this.skin.dp(6.0f) + rectFBounds.right, rectFBounds.bottom + TouchLayoutActivity.this.skin.dp(6.0f), this.paint);
                                this.paint.setStrokeWidth(TouchLayoutActivity.this.skin.dp(1.0f));
                            }
                        }
                    }
                }
                i2++;
            }
            float[] fArrMoreArea = this.menuOpen ? TouchLayoutActivity.this.layout.moreArea(this.menu) : null;
            if (fArrMoreArea != null) {
                this.paint.setColor(TouchLayoutActivity.this.skin.accent);
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(TouchLayoutActivity.this.skin.dp(1.0f));
                RectF rectF5 = this.screen;
                float fWidth2 = rectF5.left + (fArrMoreArea[0] * rectF5.width());
                RectF rectF6 = this.screen;
                float fHeight2 = rectF6.top + (fArrMoreArea[1] * rectF6.height());
                RectF rectF7 = this.screen;
                float fWidth3 = rectF7.left + (fArrMoreArea[2] * rectF7.width());
                RectF rectF8 = this.screen;
                canvas.drawRect(fWidth2, fHeight2, fWidth3, rectF8.top + (fArrMoreArea[3] * rectF8.height()), this.paint);
                this.paint.setStyle(Paint.Style.FILL);
            }
            TouchLayout.Button buttonMoreAnchor = TouchLayoutActivity.this.layout.moreAnchor();
            if (dragged() != null && !this.resizing && TouchLayoutActivity.this.layout.overMore(TouchLayoutActivity.this.selected, this.fingerX, this.fingerY)) {
                this.paint.setColor((TouchLayoutActivity.this.skin.accent & 16777215) | (-1946157056));
                this.paint.setStyle(Paint.Style.FILL);
                canvas.drawRect(bounds(buttonMoreAnchor), this.paint);
            }
            canvas.restore();
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setColor(TouchLayoutActivity.this.skin.EDGE);
            canvas.drawRect(this.screen, this.paint);
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            if (TouchLayoutActivity.this.busy) {
                return false;
            }
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                this.finger = motionEvent.getPointerId(0);
                float x = motionEvent.getX();
                float y = motionEvent.getY();
                this.moved = false;
                this.resizing = false;
                this.downX = x;
                this.downY = y;
                arrangeMenu();
                if (TouchLayoutActivity.this.selected != null && !TouchLayoutActivity.this.selected.inMore()) {
                    RectF rectFBounds = bounds(TouchLayoutActivity.this.selected);
                    this.resizing = Math.abs(x - rectFBounds.right) < ((float) TouchLayoutActivity.this.skin.dp(14.0f)) && Math.abs(y - rectFBounds.bottom) < ((float) TouchLayoutActivity.this.skin.dp(14.0f));
                }
                TouchLayout.Button button = this.resizing ? TouchLayoutActivity.this.selected : null;
                if (button == null) {
                    int i = 0;
                    while (i < 2 && button == null) {
                        for (int size = TouchLayoutActivity.this.layout.buttons.size() - 1; size >= 0; size--) {
                            TouchLayout.Button button2 = TouchLayoutActivity.this.layout.buttons.get(size);
                            if (button2.zone() == (i == 1) && showing(button2)) {
                                if ((stickOnly(button2) ? stickBounds(bounds(button2)) : bounds(button2)).contains(x, y)) {
                                    button = button2;
                                    break;
                                }
                            }
                        }
                        i++;
                    }
                }
                if (button == null) {
                    this.finger = -1;
                    return false;
                }
                TouchLayoutActivity.this.select(button);
                RectF rectF = this.screen;
                this.dragX = ((x - rectF.left) / rectF.width()) - TouchLayoutActivity.this.selected.x1;
                RectF rectF2 = this.screen;
                this.dragY = ((y - rectF2.top) / rectF2.height()) - TouchLayoutActivity.this.selected.y1;
                return true;
            }
            int iFindPointerIndex = motionEvent.findPointerIndex(this.finger);
            if (actionMasked == 2 && iFindPointerIndex >= 0 && TouchLayoutActivity.this.selected != null) {
                boolean z = this.moved | (Math.hypot((double) (motionEvent.getX(iFindPointerIndex) - this.downX), (double) (motionEvent.getY(iFindPointerIndex) - this.downY)) > ((double) this.slop));
                this.moved = z;
                if (!z) {
                    return true;
                }
                float x2 = motionEvent.getX(iFindPointerIndex);
                RectF rectF3 = this.screen;
                float fWidth = (x2 - rectF3.left) / rectF3.width();
                float y2 = motionEvent.getY(iFindPointerIndex);
                RectF rectF4 = this.screen;
                float fHeight = (y2 - rectF4.top) / rectF4.height();
                this.fingerX = fWidth;
                this.fingerY = fHeight;
                if (this.resizing) {
                    TouchLayoutActivity.this.layout.rect(TouchLayoutActivity.this.selected, TouchLayoutActivity.this.selected.x1, TouchLayoutActivity.this.selected.y1, fWidth - TouchLayoutActivity.this.selected.x1, fHeight - TouchLayoutActivity.this.selected.y1);
                } else {
                    TouchLayoutActivity.this.layout.rect(TouchLayoutActivity.this.selected, fWidth - this.dragX, fHeight - this.dragY, TouchLayoutActivity.this.selected.width(), TouchLayoutActivity.this.selected.height());
                }
                TouchLayoutActivity.this.edited();
                return true;
            }
            if (actionMasked != 1 && actionMasked != 3) {
                return this.finger != -1;
            }
            boolean z2 = this.moved;
            boolean z3 = z2 && !this.resizing && actionMasked == 1;
            boolean z4 = !z2 && actionMasked == 1;
            this.finger = -1;
            this.moved = false;
            if (TouchLayoutActivity.this.selected != null && z4 && TouchLayoutActivity.this.selected.moreButton()) {
                TouchLayoutActivity touchLayoutActivity = TouchLayoutActivity.this;
                touchLayoutActivity.moreOpen = !touchLayoutActivity.moreOpen;
            }
            if (TouchLayoutActivity.this.selected != null && z3) {
                drop();
            }
            invalidate();
            if (actionMasked == 1) {
                performClick();
            }
            return true;
        }

        private void drop() {
            if (TouchLayoutActivity.this.layout.dropMore(TouchLayoutActivity.this.selected, this.fingerX, this.fingerY, TouchLayoutActivity.this.moreOpen)) {
                TouchLayoutActivity.this.rebuildPicker();
            }
            TouchLayoutActivity.this.revealSelected();
            TouchLayoutActivity.this.edited();
        }

        @Override // android.view.View
        public boolean performClick() {
            super.performClick();
            return true;
        }
    }
}
