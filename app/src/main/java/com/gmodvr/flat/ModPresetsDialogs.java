package com.gmodvr.flat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: loaded from: classes.dex */
final class ModPresetsDialogs {
    private static final int MATCH = -1;
    private static final long RESPONSE_LIMIT = 4194304;
    private static final int WRAP = -2;
    private final Activity activity;
    private boolean closed;
    private final Host host;
    private OkHttpClient http;
    private final Skin skin;
    private static final Object FILE_LOCK = new Object();
    private static final String[] ACTION_LABELS = {"Do nothing", "Set disabled", "Set enabled"};
    private static final String[] ACTION_VALUES = {"", "disable", "enable"};
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService background = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda19
        @Override // java.util.concurrent.ThreadFactory
        public final Thread newThread(Runnable runnable) {
            return ModPresetsDialogs.lambda$new$0(runnable);
        }
    });

    public interface Done<T> {
        void run(T t, Exception exc);
    }

    public interface Edit {
        List<AddonPresets.Preset> apply(List<AddonPresets.Preset> list);
    }

    public interface Host {
        void apply(String str, AddonPresets.Changes changes, Runnable runnable);

        File common();

        void downloadList(AddonPresets.Download download);

        void downloadWorkshop(String str);

        List<AddonPresets.Entry> entries();

        boolean idle();

        void status(String str);

        File userGame();
    }

    public interface Work<T> {
        T run() throws Exception;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Thread lambda$new$0(Runnable runnable) {
        Thread thread = new Thread(runnable, "addon-presets");
        thread.setDaemon(true);
        return thread;
    }

    public ModPresetsDialogs(Activity activity, Skin skin, Host host) {
        this.activity = activity;
        this.skin = skin;
        this.host = host;
    }

    public void close() {
        this.closed = true;
        this.background.shutdownNow();
    }

    private boolean gone() {
        return this.closed || this.activity.isFinishing() || this.activity.isDestroyed();
    }

    private <T> void later(final Work<T> work, final Done<T> done) {
        if (this.closed) {
            return;
        }
        this.background.execute(new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda25
            @Override // java.lang.Runnable
            public final void run() throws Exception {
                this.f$0.lambda$later$2(work, done);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$later$2(Work work, final Done done) throws Exception {
        final Object objRun = null;
        try {
            objRun = work.run();
            e = null;
        } catch (Exception e) {
            e = e;
        }
        this.ui.post(new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda24
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$later$1(done, objRun, e);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$later$1(Done done, Object obj, Exception exc) {
        if (gone()) {
            return;
        }
        done.run(obj, exc);
    }

    public void open() {
        if (this.host.idle()) {
            final File fileUserGame = this.host.userGame();
            final File fileCommon = this.host.common();
            later(new Work() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda10
                @Override // com.gmodvr.flat.ModPresetsDialogs.Work
                public final Object run() {
                    return AddonPresets.read(fileUserGame, fileCommon);
                }
            }, new Done() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda11
                @Override // com.gmodvr.flat.ModPresetsDialogs.Done
                public final void run(Object obj, Exception exc) {
                    this.f$0.lambda$open$4((AddonPresets.Stored) obj, exc);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$open$4(AddonPresets.Stored stored, Exception exc) {
        if (exc != null) {
            message("Addon presets", "Could not read settings/addonpresets.txt: " + exc.getMessage());
            return;
        }
        showList(stored);
    }

    private void showList(final AddonPresets.Stored stored) {
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.addView(this.skin.text("A preset remembers which addons are on and which are off, and switches them back in one go. These are the same presets as the in-game Addons menu's, and the same file as PC Garry's Mod uses (garrysmod/settings/addonpresets.txt). Presets list Workshop addons: an addon copied in by hand without a Workshop ID in its name is left as it is.", 13.0f, -7497309));
        if (stored.unreadable) {
            linearLayoutColumn.addView(this.skin.text("settings/addonpresets.txt could not be read. Saving a preset replaces it; the old file is kept as addonpresets.txt.bad.", 13.0f, -1548209), this.skin.below(8.0f));
        }
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        LinearLayout linearLayout = new LinearLayout(this.activity);
        linearLayout.addView(this.skin.secondary("Create preset", new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda28
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showList$5(alertDialogArr, stored);
            }
        }), new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        layoutParams.leftMargin = this.skin.dp(10.0f);
        linearLayout.addView(this.skin.secondary("Import preset", new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda29
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showList$6(alertDialogArr, stored);
            }
        }), layoutParams);
        linearLayoutColumn.addView(linearLayout, this.skin.below(12.0f));
        LinearLayout linearLayout2 = new LinearLayout(this.activity);
        linearLayout2.setOrientation(1);
        Map<String, Boolean> mapInstalled = AddonPresets.installed(this.host.entries());
        final ArrayList arrayList = new ArrayList();
        final ArrayList arrayList2 = new ArrayList();
        for (final AddonPresets.Preset preset : stored.presets) {
            int size = AddonPresets.missing(mapInstalled, preset).size();
            StringBuilder sb = new StringBuilder();
            sb.append(preset.enabled.size());
            sb.append(" enabled · ");
            sb.append(preset.disabled.size());
            sb.append(" disabled");
            sb.append(size > 0 ? " · " + size + " not installed" : "");
            LinearLayout linearLayoutRow = this.skin.row(preset.name, sb.toString(), null, new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda30
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$showList$7(alertDialogArr, stored, preset);
                }
            });
            arrayList.add(linearLayoutRow);
            arrayList2.add(preset.name.toLowerCase(Locale.ROOT));
            linearLayout2.addView(linearLayoutRow);
        }
        if (stored.presets.isEmpty()) {
            linearLayout2.addView(this.skin.text("No presets yet. Create one from the addons you have on now, or import a Workshop collection or a preset copied from another device.", 14.0f, -7497309), this.skin.below(4.0f));
        }
        if (stored.presets.size() > 6) {
            final EditText editTextInput = this.skin.input("Filter…", 524289);
            editTextInput.addTextChangedListener(new Watcher(new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda31
                @Override // java.lang.Runnable
                public final void run() {
                    ModPresetsDialogs.lambda$showList$8(editTextInput, arrayList, arrayList2);
                }
            }));
            linearLayoutColumn.addView(editTextInput, this.skin.below(12.0f));
        }
        linearLayoutColumn.addView(linearLayout2, this.skin.below(8.0f));
        alertDialogArr[0] = new AlertDialog.Builder(this.activity).setTitle("Addon presets").setView(scroll(linearLayoutColumn)).setNegativeButton("Close", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showList$5(AlertDialog[] alertDialogArr, AddonPresets.Stored stored) {
        alertDialogArr[0].dismiss();
        showCreate(stored);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showList$6(AlertDialog[] alertDialogArr, AddonPresets.Stored stored) {
        alertDialogArr[0].dismiss();
        lambda$showImport$29(stored, "", "");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showList$7(AlertDialog[] alertDialogArr, AddonPresets.Stored stored, AddonPresets.Preset preset) {
        alertDialogArr[0].dismiss();
        showLoad(stored, preset);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$showList$8(EditText editText, List list, List list2) {
        String lowerCase = editText.getText().toString().toLowerCase(Locale.ROOT);
        for (int i = 0; i < list.size(); i++) {
            ((View) list.get(i)).setVisibility(((String) list2.get(i)).contains(lowerCase) ? 0 : 8);
        }
    }

    private void showLoad(final AddonPresets.Stored stored, final AddonPresets.Preset preset) {
        final CheckBox checkBoxCheck;
        Set<String> setMissing = AddonPresets.missing(this.host.entries(), preset);
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.addView(this.skin.text("Enabled: " + preset.enabled.size() + "     Disabled: " + preset.disabled.size(), 14.0f, -1643795));
        if (setMissing.isEmpty()) {
            checkBoxCheck = null;
        } else {
            Skin skin = this.skin;
            StringBuilder sb = new StringBuilder();
            sb.append(setMissing.size());
            sb.append(setMissing.size() == 1 ? " addon in this preset is" : " addons in this preset are");
            sb.append(" not installed. Unless they are downloaded, loading skips them.");
            linearLayoutColumn.addView(skin.text(sb.toString(), 13.0f, -7497309), this.skin.below(8.0f));
            checkBoxCheck = this.skin.check("Install addons that are no longer installed (" + setMissing.size() + ")");
            linearLayoutColumn.addView(checkBoxCheck, this.skin.below(4.0f));
        }
        final RadioGroup radioGroupActionChoice = actionChoice(linearLayoutColumn, preset.newAction);
        final TextView textViewText = this.skin.text("", 13.0f, -1643795);
        linearLayoutColumn.addView(textViewText, this.skin.below(10.0f));
        final Runnable runnable = new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showLoad$9(textViewText, preset, radioGroupActionChoice);
            }
        };
        radioGroupActionChoice.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda4
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public final void onCheckedChanged(RadioGroup radioGroup, int i) {
                runnable.run();
            }
        });
        runnable.run();
        LinearLayout linearLayout = new LinearLayout(this.activity);
        linearLayout.addView(this.skin.link("Copy to clipboard", new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showLoad$11(preset);
            }
        }));
        TextView textViewLink = this.skin.link("Delete", new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showLoad$12(alertDialogArr, stored, preset);
            }
        });
        textViewLink.setTextColor(-1548209);
        linearLayout.addView(textViewLink);
        linearLayoutColumn.addView(linearLayout, this.skin.below(8.0f));
        final AlertDialog[] alertDialogArr = {new AlertDialog.Builder(this.activity).setTitle(preset.name).setView(scroll(linearLayoutColumn)).setPositiveButton("Load preset", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$showLoad$13(preset, radioGroupActionChoice, checkBoxCheck, dialogInterface, i);
            }
        }).setNegativeButton("Back", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda8
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$showLoad$14(stored, dialogInterface, i);
            }
        }).show()};
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showLoad$9(TextView textView, AddonPresets.Preset preset, RadioGroup radioGroup) {
        textView.setText(describe(AddonPresets.changes(this.host.entries(), preset, chosen(radioGroup))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showLoad$12(AlertDialog[] alertDialogArr, AddonPresets.Stored stored, AddonPresets.Preset preset) {
        alertDialogArr[0].dismiss();
        confirmDelete(stored, preset);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showLoad$13(AddonPresets.Preset preset, RadioGroup radioGroup, CheckBox checkBox, DialogInterface dialogInterface, int i) {
        load(preset, chosen(radioGroup), checkBox != null && checkBox.isChecked());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showLoad$14(AddonPresets.Stored stored, DialogInterface dialogInterface, int i) {
        showList(stored);
    }

    private static String describe(AddonPresets.Changes changes) {
        if (changes.count() == 0 && changes.blocked.isEmpty()) {
            return "Every addon is already as this preset wants it.";
        }
        StringBuilder sb = new StringBuilder("Loading switches ");
        if (changes.enable.size() > 0) {
            sb.append(changes.enable.size());
            sb.append(" on");
        }
        if (changes.enable.size() > 0 && changes.disable.size() > 0) {
            sb.append(" and ");
        }
        if (changes.disable.size() > 0) {
            sb.append(changes.disable.size());
            sb.append(" off");
        }
        if (changes.count() == 0) {
            sb.setLength(0);
        }
        if (!changes.blocked.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(". ");
            }
            sb.append(changes.blocked.size());
            sb.append(changes.blocked.size() == 1 ? " addon is" : " addons are");
            sb.append(" in both addons and addons_disabled and cannot be switched until one copy is removed");
        }
        sb.append('.');
        return sb.toString();
    }

    private void load(AddonPresets.Preset preset, String str, boolean z) {
        String str2;
        if (!this.host.idle()) {
            this.host.status("Wait for the current operation to finish, then load the preset again.");
            return;
        }
        AddonPresets.Changes changes = AddonPresets.changes(this.host.entries(), preset, str);
        Runnable runnable = null;
        final AddonPresets.Download download = z ? AddonPresets.download(this.host.entries(), preset) : null;
        if (download != null && !download.ids.isEmpty()) {
            runnable = new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda23
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$load$15(download);
                }
            };
        }
        if (changes.count() == 0) {
            this.host.status("Preset “" + preset.name + "”: nothing to change.");
            if (runnable != null) {
                runnable.run();
                return;
            }
            return;
        }
        StringBuilder sb = new StringBuilder();
        String str3 = "";
        if (changes.enable.isEmpty()) {
            str2 = "";
        } else {
            str2 = changes.enable.size() + " on";
        }
        sb.append(str2);
        sb.append((changes.enable.isEmpty() || changes.disable.isEmpty()) ? "" : ", ");
        if (!changes.disable.isEmpty()) {
            str3 = changes.disable.size() + " off";
        }
        sb.append(str3);
        String string = sb.toString();
        this.host.apply("Loading preset “" + preset.name + "” (" + string + ")", changes, runnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$load$15(AddonPresets.Download download) {
        this.host.downloadList(download);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: copy, reason: merged with bridge method [inline-methods] */
    public void lambda$showLoad$11(AddonPresets.Preset preset) {
        ClipboardManager clipboardManager = (ClipboardManager) this.activity.getSystemService(ClipboardManager.class);
        if (clipboardManager == null) {
            return;
        }
        clipboardManager.setPrimaryClip(ClipData.newPlainText("Addon preset", AddonPresets.serialize(preset)));
        Toast.makeText(this.activity, "Copied “" + preset.name + "”. Paste it into Import preset here or in Garry's Mod on a PC.", 1).show();
    }

    private void confirmDelete(final AddonPresets.Stored stored, final AddonPresets.Preset preset) {
        new AlertDialog.Builder(this.activity).setTitle("Delete preset “" + preset.name + "”?").setMessage("Are you sure you want to delete the preset? Your addons stay as they are.").setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda21
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmDelete$17(preset, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda22
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmDelete$18(stored, preset, dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ List lambda$confirmDelete$16(AddonPresets.Preset preset, List list) {
        return AddonPresets.remove(list, preset.key);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmDelete$17(final AddonPresets.Preset preset, DialogInterface dialogInterface, int i) {
        change(new Edit() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda18
            @Override // com.gmodvr.flat.ModPresetsDialogs.Edit
            public final List apply(List list) {
                return ModPresetsDialogs.lambda$confirmDelete$16(preset, list);
            }
        }, "Deleted preset “" + preset.name + "”.", true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmDelete$18(AddonPresets.Stored stored, AddonPresets.Preset preset, DialogInterface dialogInterface, int i) {
        showLoad(stored, preset);
    }

    private void showCreate(final AddonPresets.Stored stored) {
        Iterator<Boolean> it = AddonPresets.installed(this.host.entries()).values().iterator();
        int i = 0;
        int i2 = 0;
        while (it.hasNext()) {
            if (it.next().booleanValue()) {
                i++;
            } else {
                i2++;
            }
        }
        LinearLayout linearLayoutColumn = column();
        final EditText editTextInput = this.skin.input("Preset name", 16385);
        linearLayoutColumn.addView(editTextInput);
        final CheckBox checkBoxCheck = this.skin.check("Save currently enabled addons (" + i + ")");
        checkBoxCheck.setChecked(true);
        linearLayoutColumn.addView(checkBoxCheck, this.skin.below(10.0f));
        final CheckBox checkBoxCheck2 = this.skin.check("Save currently disabled addons (" + i2 + ")");
        checkBoxCheck2.setChecked(true);
        linearLayoutColumn.addView(checkBoxCheck2);
        final RadioGroup radioGroupActionChoice = actionChoice(linearLayoutColumn, "disable");
        final AlertDialog alertDialogShow = new AlertDialog.Builder(this.activity).setTitle("Create preset").setView(scroll(linearLayoutColumn)).setPositiveButton("Create preset", (DialogInterface.OnClickListener) null).setNegativeButton("Back", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda12
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                this.f$0.lambda$showCreate$19(stored, dialogInterface, i3);
            }
        }).show();
        final Button button = alertDialogShow.getButton(-1);
        Runnable runnable = new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                ModPresetsDialogs.lambda$showCreate$20(button, editTextInput);
            }
        };
        editTextInput.addTextChangedListener(new Watcher(runnable));
        runnable.run();
        button.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$showCreate$21(editTextInput, checkBoxCheck, checkBoxCheck2, radioGroupActionChoice, alertDialogShow, stored, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showCreate$19(AddonPresets.Stored stored, DialogInterface dialogInterface, int i) {
        showList(stored);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$showCreate$20(Button button, EditText editText) {
        button.setEnabled(!editText.getText().toString().trim().isEmpty());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showCreate$21(EditText editText, CheckBox checkBox, CheckBox checkBox2, RadioGroup radioGroup, AlertDialog alertDialog, AddonPresets.Stored stored, View view) {
        String strTrim = editText.getText().toString().trim();
        if (strTrim.isEmpty()) {
            return;
        }
        AddonPresets.Preset presetCreate = AddonPresets.create(this.host.entries(), strTrim, checkBox.isChecked(), checkBox2.isChecked(), chosen(radioGroup));
        alertDialog.dismiss();
        save(stored, presetCreate, "Saved preset “" + strTrim + "”: " + presetCreate.enabled.size() + " enabled, " + presetCreate.disabled.size() + " disabled.", null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ List lambda$save$22(AddonPresets.Preset preset, List list) {
        return AddonPresets.upsert(list, preset);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$save$23(final AddonPresets.Preset preset, String str, Runnable runnable) {
        change(new Edit() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda26
            @Override // com.gmodvr.flat.ModPresetsDialogs.Edit
            public final List apply(List list) {
                return ModPresetsDialogs.lambda$save$22(preset, list);
            }
        }, str, false, runnable);
    }

    private void save(AddonPresets.Stored stored, final AddonPresets.Preset preset, final String str, final Runnable runnable) {
        final Runnable runnable2 = new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$save$23(preset, str, runnable);
            }
        };
        if (stored.find(preset.key) == null) {
            runnable2.run();
            return;
        }
        new AlertDialog.Builder(this.activity).setTitle("Replace preset “" + preset.name + "”?").setMessage("A preset with this name already exists. Replace it?").setPositiveButton("Replace", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                runnable2.run();
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    private void change(Edit edit, String str, boolean z) {
        change(edit, str, z, null);
    }

    private void change(final Edit edit, final String str, final boolean z, final Runnable runnable) {
        final File fileUserGame = this.host.userGame();
        final File fileCommon = this.host.common();
        if (fileUserGame == null || fileCommon == null) {
            return;
        }
        later(new Work() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda34
            @Override // com.gmodvr.flat.ModPresetsDialogs.Work
            public final Object run() {
                return ModPresetsDialogs.lambda$change$25(fileUserGame, fileCommon, edit);
            }
        }, new Done() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda35
            @Override // com.gmodvr.flat.ModPresetsDialogs.Done
            public final void run(Object obj, Exception exc) {
                this.f$0.lambda$change$26(str, runnable, z, (AddonPresets.Stored) obj, exc);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ AddonPresets.Stored lambda$change$25(File file, File file2, Edit edit) throws Exception {
        AddonPresets.Stored stored;
        synchronized (FILE_LOCK) {
            AddonPresets.Stored stored2 = AddonPresets.read(file, file2);
            AddonPresets.write(file, edit.apply(new ArrayList(stored2.presets)), stored2);
            stored = AddonPresets.read(file, file2);
        }
        return stored;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$change$26(String str, Runnable runnable, boolean z, AddonPresets.Stored stored, Exception exc) {
        if (exc != null) {
            message("Addon presets", "Could not save the addon presets: " + exc.getMessage());
            return;
        }
        this.host.status(str);
        if (runnable != null) {
            runnable.run();
        } else if (z) {
            showList(stored);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: showImport, reason: merged with bridge method [inline-methods] */
    public void lambda$showImport$29(final AddonPresets.Stored stored, String str, String str2) {
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.addView(this.skin.text("Paste a Steam Workshop collection link (or its ID), or a preset copied with Copy to clipboard here or in Garry's Mod on a PC.", 13.0f, -7497309));
        final EditText editTextInput = this.skin.input("URL to a workshop collection or copied preset", 655361);
        editTextInput.setSingleLine(false);
        editTextInput.setMaxLines(4);
        editTextInput.setText(str);
        linearLayoutColumn.addView(editTextInput, this.skin.below(10.0f));
        final EditText editTextInput2 = this.skin.input("Preset name", 16385);
        editTextInput2.setText(str2);
        linearLayoutColumn.addView(editTextInput2, this.skin.below(10.0f));
        final RadioGroup radioGroupActionChoice = actionChoice(linearLayoutColumn, "disable");
        final AlertDialog alertDialogShow = new AlertDialog.Builder(this.activity).setTitle("Import preset").setView(scroll(linearLayoutColumn)).setPositiveButton("Import preset", (DialogInterface.OnClickListener) null).setNegativeButton("Back", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda15
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$showImport$27(stored, dialogInterface, i);
            }
        }).show();
        final Button button = alertDialogShow.getButton(-1);
        Runnable runnable = new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                ModPresetsDialogs.lambda$showImport$28(button, editTextInput, editTextInput2);
            }
        };
        editTextInput.addTextChangedListener(new Watcher(runnable));
        editTextInput2.addTextChangedListener(new Watcher(runnable));
        runnable.run();
        button.setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$showImport$30(editTextInput, editTextInput2, radioGroupActionChoice, alertDialogShow, stored, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showImport$27(AddonPresets.Stored stored, DialogInterface dialogInterface, int i) {
        showList(stored);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$showImport$28(Button button, EditText editText, EditText editText2) {
        button.setEnabled((editText.getText().toString().trim().isEmpty() || editText2.getText().toString().trim().isEmpty()) ? false : true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showImport$30(EditText editText, EditText editText2, RadioGroup radioGroup, AlertDialog alertDialog, final AddonPresets.Stored stored, View view) {
        final String strTrim = editText.getText().toString().trim();
        final String strTrim2 = editText2.getText().toString().trim();
        if (strTrim.isEmpty() || strTrim2.isEmpty()) {
            return;
        }
        String strChosen = chosen(radioGroup);
        alertDialog.dismiss();
        Runnable runnable = new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda27
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showImport$29(stored, strTrim, strTrim2);
            }
        };
        if (!AddonPresets.isWorkshopSource(strTrim)) {
            AddonPresets.Preset presetImportText = AddonPresets.importText(strTrim, strTrim2, strChosen);
            if (presetImportText == null) {
                failed("Could not import preset! Make sure the format is correct!", runnable);
                return;
            }
            save(stored, presetImportText, "Imported preset “" + strTrim2 + "”: " + presetImportText.enabled.size() + " enabled, " + presetImportText.disabled.size() + " disabled.", null);
            return;
        }
        String strWorkshopSourceId = AddonPresets.workshopSourceId(strTrim);
        if (strWorkshopSourceId == null) {
            failed("Could not import preset! Make sure the format is correct!", runnable);
        } else {
            importCollection(stored, strWorkshopSourceId, strTrim2, strChosen, runnable);
        }
    }

    private void importCollection(final AddonPresets.Stored stored, final String str, final String str2, final String str3, final Runnable runnable) {
        final AlertDialog alertDialogShow = new AlertDialog.Builder(this.activity).setTitle("Import preset").setMessage("Reading Workshop collection " + str + "…").setCancelable(false).show();
        later(new Work() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda32
            @Override // com.gmodvr.flat.ModPresetsDialogs.Work
            public final Object run() {
                return this.f$0.lambda$importCollection$31(str);
            }
        }, new Done() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda33
            @Override // com.gmodvr.flat.ModPresetsDialogs.Done
            public final void run(Object obj, Exception exc) {
                this.f$0.lambda$importCollection$33(alertDialogShow, str, runnable, str2, str3, stored, (List) obj, exc);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ List lambda$importCollection$31(String str) throws Exception {
        return AddonPresets.collectionChildren(fetchCollection(str));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$importCollection$33(AlertDialog alertDialog, final String str, Runnable runnable, final String str2, String str3, AddonPresets.Stored stored, List list, Exception exc) {
        alertDialog.dismiss();
        if (exc != null) {
            failed("Could not read Workshop collection " + str + " from Steam (" + exc.getMessage() + ").", runnable);
            return;
        }
        final AddonPresets.Preset presetImportCollection = AddonPresets.importCollection(list, str2, str3);
        if (presetImportCollection == null) {
            failed("Could not import preset! Steam Workshop collection has no items?", runnable);
            return;
        }
        final int size = AddonPresets.missing(this.host.entries(), presetImportCollection).size();
        save(stored, presetImportCollection, "Imported preset “" + str2 + "” from collection " + str + ": " + presetImportCollection.enabled.size() + " addons.", size == 0 ? null : new Runnable() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda20
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$importCollection$32(str, str2, presetImportCollection, size);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$importCollection$32(String str, String str2, AddonPresets.Preset preset, int i) {
        offerDownload(str, str2, preset.enabled.size(), i);
    }

    private void offerDownload(final String str, String str2, int i, int i2) {
        AlertDialog.Builder title = new AlertDialog.Builder(this.activity).setTitle("Download the collection?");
        StringBuilder sb = new StringBuilder();
        sb.append("“");
        sb.append(str2);
        sb.append("” lists ");
        sb.append(i);
        sb.append(" addons and ");
        sb.append(i2);
        sb.append(i2 == 1 ? " is" : " are");
        sb.append(" not installed. Loading the preset skips addons that are not installed. Download collection ");
        sb.append(str);
        sb.append(" now? Its review screen picks the missing ones.");
        title.setMessage(sb.toString()).setPositiveButton("Download", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda9
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                this.f$0.lambda$offerDownload$34(str, dialogInterface, i3);
            }
        }).setNegativeButton("Not now", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$offerDownload$34(String str, DialogInterface dialogInterface, int i) {
        this.host.downloadWorkshop(str);
    }

    /* JADX WARN: Code duplicated, block: B:41:0x00a4 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private String fetchCollection(String str) throws IOException {
        Response responseExecutePreview = AddonIcons.executePreview(client().newCall(new Request.Builder().url("https://api.steampowered.com/ISteamRemoteStorage/GetCollectionDetails/v1/").post(RequestBody.create(AddonPresets.collectionRequest(str), MediaType.get("application/x-www-form-urlencoded"))).build()));
        try {
            ResponseBody responseBodyBody = responseExecutePreview.body();
            if (!responseExecutePreview.isSuccessful() || responseBodyBody == null) {
                throw new IOException("HTTP " + responseExecutePreview.code());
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
                        String str2 = new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
                        responseExecutePreview.close();
                        return str2;
                    }
                    if (responseExecutePreview != null) {
                        try {
                            responseExecutePreview.close();
                        } catch (Throwable th) {
                            th.addSuppressed(th);
                        }
                    }
                    throw th;
                } while (byteArrayOutputStream.size() <= RESPONSE_LIMIT);
                throw new IOException("answer too large");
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

    private synchronized OkHttpClient client() {
        try {
            if (this.http == null) {
                OkHttpClient.Builder builder = new OkHttpClient.Builder();
                TimeUnit timeUnit = TimeUnit.SECONDS;
                this.http = builder.connectTimeout(10L, timeUnit).readTimeout(20L, timeUnit).callTimeout(30L, timeUnit).build();
            }
        } catch (Throwable th) {
            throw th;
        }
        return this.http;
    }

    private void failed(String str, final Runnable runnable) {
        new AlertDialog.Builder(this.activity).setTitle("Import preset").setMessage(str).setPositiveButton("Edit", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ModPresetsDialogs$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                runnable.run();
            }
        }).setNegativeButton("Close", (DialogInterface.OnClickListener) null).show();
    }

    private RadioGroup actionChoice(LinearLayout linearLayout, String str) {
        linearLayout.addView(this.skin.label("What to do with addons not in the preset?", -7497309), this.skin.below(14.0f));
        RadioGroup radioGroup = new RadioGroup(this.activity);
        int i = 0;
        while (true) {
            String[] strArr = ACTION_VALUES;
            if (i >= strArr.length) {
                break;
            }
            RadioButton radioButtonRadio = this.skin.radio(ACTION_LABELS[i]);
            radioButtonRadio.setTag(strArr[i]);
            radioGroup.addView(radioButtonRadio);
            if (strArr[i].equals(str == null ? "" : str)) {
                radioGroup.check(radioButtonRadio.getId());
            }
            i++;
        }
        if (radioGroup.getCheckedRadioButtonId() == -1) {
            radioGroup.check(radioGroup.getChildAt(0).getId());
        }
        linearLayout.addView(radioGroup, this.skin.below(4.0f));
        return radioGroup;
    }

    private static String chosen(RadioGroup radioGroup) {
        View viewFindViewById = radioGroup.findViewById(radioGroup.getCheckedRadioButtonId());
        return viewFindViewById == null ? "" : (String) viewFindViewById.getTag();
    }

    private LinearLayout column() {
        LinearLayout linearLayout = new LinearLayout(this.activity);
        linearLayout.setOrientation(1);
        return linearLayout;
    }

    private View scroll(View view) {
        ScrollView scrollViewScroller = Skin.scroller(this.activity);
        FrameLayout frameLayout = new FrameLayout(this.activity);
        frameLayout.setPadding(this.skin.dp(24.0f), this.skin.dp(8.0f), this.skin.dp(24.0f), this.skin.dp(8.0f));
        frameLayout.addView(view, new FrameLayout.LayoutParams(-1, WRAP));
        scrollViewScroller.addView(frameLayout, new FrameLayout.LayoutParams(-1, WRAP));
        return scrollViewScroller;
    }

    private void message(String str, String str2) {
        new AlertDialog.Builder(this.activity).setTitle(str).setMessage(str2).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
    }

    public static final class Watcher implements TextWatcher {
        private final Runnable changed;

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        public Watcher(Runnable runnable) {
            this.changed = runnable;
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
            this.changed.run();
        }
    }
}
