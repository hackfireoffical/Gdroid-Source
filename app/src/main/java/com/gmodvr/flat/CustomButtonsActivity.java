package com.gmodvr.flat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.bouncycastle.jcajce.util.AnnotatedPrivateKey;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class CustomButtonsActivity extends Activity {
    private static final int PICK_IMAGE = 1;
    private Supplier<JSONObject> captureEditor;
    private AlertDialog editorDialog;
    private String editorStateId;
    private CustomButtonIcons icons;
    private boolean imageLoading;
    private Consumer<CustomButtonImage> imagePicked;
    private LinearLayout list;
    private String loadError;
    private Runnable refreshEditor;
    private Skin skin;
    private TextView status;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private List<CustomButtons.Entry> entries = new ArrayList();

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.icons = new CustomButtonIcons(this);
        Skin skinOf = Skin.of(this, getIntent().getStringExtra("franchise"));
        this.skin = skinOf;
        LinearLayout linearLayoutScreen = skinOf.screen("Custom buttons", "On-screen buttons that press a keyboard key or mouse button, for addons that do something on a key (G, F, R, Z, mouse 3, ...) or on two keys together (E + R, Shift + E, ...), or that run console commands (noclip, kill, +attack, ...). Only the buttons you add here appear in game; they hide with the other buttons while the spawn or context menu is open.");
        Skin skin = this.skin;
        LinearLayout linearLayoutPanel = skin.panel(skin.accent);
        TextView textViewText = this.skin.text("", 14.0f, -1643795);
        this.status = textViewText;
        linearLayoutPanel.addView(textViewText);
        Skin skin2 = this.skin;
        StringBuilder sb = new StringBuilder();
        sb.append(inGame() ? "Changes apply when you return to the game. " : "Changes apply the next time the game starts. ");
        sb.append("New buttons start near the top middle of the screen and continue below it. If they get crowded, change their color, position and size in the launcher's Control layout editor, or move and resize them in game with the gear button.");
        linearLayoutPanel.addView(skin2.text(sb.toString(), 12.5f, -7497309), this.skin.below(6.0f));
        linearLayoutPanel.addView(this.skin.primary("Add a button", new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$0();
            }
        }), this.skin.below(12.0f));
        linearLayoutScreen.addView(linearLayoutPanel, this.skin.below(20.0f));
        LinearLayout linearLayout = new LinearLayout(this);
        this.list = linearLayout;
        linearLayout.setOrientation(1);
        linearLayoutScreen.addView(this.list);
        try {
            this.entries = CustomButtons.load(CustomButtons.file(this));
        } catch (IOException e) {
            this.loadError = e.getMessage();
        }
        render();
        String string = bundle == null ? null : bundle.getString("editorStateId");
        this.editorStateId = string;
        if (string != null) {
            try {
                JSONObject jSONObjectLoad = ControlDrafts.load(this, string);
                final int iOptInt = jSONObjectLoad.optInt("existingId", -1);
                CustomButtons.Entry entryOrElse = this.entries.stream().filter(new Predicate() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda1
                    @Override // java.util.function.Predicate
                    public final boolean test(Object obj) {
                        return CustomButtonsActivity.lambda$onCreate$1(iOptInt, (CustomButtons.Entry) obj);
                    }
                }).findFirst().orElse(null);
                if (iOptInt != -1 && entryOrElse == null) {
                    throw new IOException("The button being edited was removed.");
                }
                edit(entryOrElse, jSONObjectLoad);
                return;
            } catch (IOException e2) {
                e = e2;
                imageError("Could not restore the button draft: " + e.getMessage());
                return;
            } catch (IllegalArgumentException e3) {
                e = e3;
                imageError("Could not restore the button draft: " + e.getMessage());
                return;
            }
        }
        if (bundle == null && getIntent().getBooleanExtra("add_button", false)) {
            lambda$render$2(null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0() {
        lambda$render$2(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$onCreate$1(int i, CustomButtons.Entry entry) {
        return entry.id == i;
    }

    private boolean inGame() {
        return getIntent().getBooleanExtra("in_game", false);
    }

    private void render() {
        String string;
        String str;
        String str2;
        this.list.removeAllViews();
        int size = this.entries.size();
        TextView textView = this.status;
        if (this.loadError != null) {
            string = this.loadError + " Adding a button replaces it.";
        } else if (size == 0) {
            string = "No custom buttons. The game shows only the standard controls.";
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(size);
            sb.append(" custom button");
            sb.append(size == 1 ? "." : "s.");
            string = sb.toString();
        }
        textView.setText(string);
        this.status.setTextColor(this.loadError != null ? -1548209 : -1643795);
        if (size == 0) {
            return;
        }
        this.list.addView(this.skin.section("Your buttons"), this.skin.below(28.0f));
        for (final CustomButtons.Entry entry : this.entries) {
            ImageView imageView = new ImageView(this);
            imageView.setImageBitmap(this.icons.bitmap(entry));
            imageView.setLayoutParams(new LinearLayout.LayoutParams(this.skin.dp(44.0f), this.skin.dp(44.0f)));
            if (entry.isCommand()) {
                String str3 = !CustomButtons.holdsCommands(entry.consoleCommand) ? "Runs on tap" : entry.effectiveMode().title;
                str2 = (entry.consoleCommand.length() > 60 ? entry.consoleCommand.substring(0, 59) + "…" : entry.consoleCommand) + " · " + str3 + " · " + entry.artworkTitle();
                str = "Command";
            } else {
                CustomButtonKeys.Key key = CustomButtonKeys.get(entry.key);
                CustomButtonKeys.Key key2 = CustomButtonKeys.get(entry.with);
                String str4 = entry.hasWheel() ? "Step per tap" : entry.mode.title;
                str = key2 == null ? key.title : key2.title + " + " + key.title;
                str2 = entry.keySpec() + " · " + str4 + " · " + entry.artworkTitle();
            }
            LinearLayout linearLayoutRow = this.skin.row(entry.label + "  ·  " + str, str2, imageView, new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$render$2(entry);
                }
            });
            linearLayoutRow.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda3
                @Override // android.view.View.OnLongClickListener
                public final boolean onLongClick(View view) {
                    return this.f$0.lambda$render$3(entry, view);
                }
            });
            this.list.addView(linearLayoutRow);
        }
        this.list.addView(this.skin.text("Tap a button to change it, long-press to remove it.", 12.5f, -10787217), this.skin.below(10.0f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$render$3(CustomButtons.Entry entry, View view) {
        confirmRemove(entry);
        return true;
    }

    private boolean persist(List<CustomButtons.Entry> list) {
        try {
            CustomButtons.save(CustomButtons.file(this), list);
            this.entries = list;
            this.loadError = null;
            render();
            return true;
        } catch (IOException e) {
            new AlertDialog.Builder(this).setTitle("Custom buttons").setMessage("Could not save: " + e.getMessage()).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
            return false;
        }
    }

    private void confirmRemove(final CustomButtons.Entry entry) {
        new AlertDialog.Builder(this).setTitle("Remove the " + entry.label + " button?").setMessage(inGame() ? "It disappears when you return to the game." : "It disappears from the game at the next start.").setPositiveButton("Remove", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda17
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$confirmRemove$4(entry, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmRemove$4(CustomButtons.Entry entry, DialogInterface dialogInterface, int i) {
        remove(entry);
    }

    private void remove(final CustomButtons.Entry entry) {
        ArrayList arrayList = new ArrayList(this.entries);
        arrayList.removeIf(new Predicate() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda19
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return CustomButtonsActivity.lambda$remove$5(entry, (CustomButtons.Entry) obj);
            }
        });
        persist(arrayList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$remove$5(CustomButtons.Entry entry, CustomButtons.Entry entry2) {
        return entry2.id == entry.id;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: edit, reason: merged with bridge method [inline-methods] */
    public void lambda$render$2(CustomButtons.Entry entry) {
        edit(entry, null);
    }

    private void edit(final CustomButtons.Entry entry, JSONObject jSONObject) {
        CharSequence charSequenceOptString;
        String str;
        final List<CustomButtonKeys.Key> listAll = CustomButtonKeys.all();
        final boolean[] zArr = new boolean[1];
        zArr[0] = entry != null && entry.isCommand();
        String str2 = (entry == null || entry.isCommand()) ? "KEY_G" : entry.key;
        final int[] iArr = {Math.max(0, CustomButtonKeys.indexOf(str2))};
        final int[] iArr2 = new int[1];
        iArr2[0] = (entry == null || (str = entry.with) == null) ? 0 : Math.max(0, CustomButtonKeys.indexOf(str)) + 1;
        final CustomButtons.Shape[] shapeArr = new CustomButtons.Shape[1];
        shapeArr[0] = entry != null ? entry.shape : CustomButtons.Shape.CIRCLE;
        CustomButtons.Mode[] modeArr = new CustomButtons.Mode[1];
        modeArr[0] = entry != null ? entry.mode : CustomButtons.Mode.HOLD;
        final CustomButtonImage[] customButtonImageArr = new CustomButtonImage[1];
        customButtonImageArr[0] = entry == null ? null : entry.image;
        if (jSONObject != null) {
            zArr[0] = jSONObject.optBoolean("command");
            iArr[0] = Math.max(0, CustomButtonKeys.indexOf(jSONObject.optString("key", str2)));
            iArr2[0] = jSONObject.has("with") ? CustomButtonKeys.indexOf(jSONObject.optString("with")) + 1 : 0;
            shapeArr[0] = CustomButtons.Shape.of(jSONObject.optString("shape"));
            modeArr[0] = CustomButtons.Mode.of(jSONObject.optString("mode"));
            customButtonImageArr[0] = jSONObject.has("image") ? CustomButtonImage.decode(jSONObject.optString("image")) : null;
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(this.skin.dp(24.0f), this.skin.dp(8.0f), this.skin.dp(24.0f), this.skin.dp(4.0f));
        final ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(this.skin.dp(76.0f), this.skin.dp(76.0f));
        layoutParams.gravity = 1;
        linearLayout.addView(imageView, layoutParams);
        final Button buttonSecondary = this.skin.secondary("Choose image…", new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.pickImage();
            }
        });
        linearLayout.addView(buttonSecondary, this.skin.below(8.0f));
        final Button buttonSecondary2 = this.skin.secondary("Use preset artwork", new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$edit$6(customButtonImageArr);
            }
        });
        linearLayout.addView(buttonSecondary2, this.skin.below(4.0f));
        linearLayout.addView(this.skin.text("Use your own PNG, JPG or WebP image. The image replaces the shape and lettering; its proportions and transparent areas are kept. The label below still names the button.", 12.5f, -10787217), this.skin.below(6.0f));
        linearLayout.addView(this.skin.label("Button presses", -7497309), this.skin.below(12.0f));
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout.addView(linearLayout2, this.skin.below(6.0f));
        final LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout.addView(linearLayout3);
        linearLayout3.addView(this.skin.label("Key", -7497309), this.skin.below(14.0f));
        ArrayList arrayList = new ArrayList();
        Iterator<CustomButtonKeys.Key> it = listAll.iterator();
        while (it.hasNext()) {
            Iterator<CustomButtonKeys.Key> it2 = it;
            CustomButtonKeys.Key next = it.next();
            arrayList.add(next.group + ": " + next);
            customButtonImageArr = customButtonImageArr;
            it = it2;
            modeArr = modeArr;
        }
        final CustomButtonImage[] customButtonImageArr2 = customButtonImageArr;
        final CustomButtons.Mode[] modeArr2 = modeArr;
        Spinner spinner = this.skin.spinner(arrayList);
        spinner.setSelection(iArr[0]);
        linearLayout3.addView(spinner, this.skin.below(6.0f));
        linearLayout3.addView(this.skin.label("Together with (held first)", -7497309), this.skin.below(14.0f));
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add("Nothing: just this key");
        Iterator<CustomButtonKeys.Key> it3 = listAll.iterator();
        while (it3.hasNext()) {
            CustomButtonKeys.Key next2 = it3.next();
            arrayList2.add(next2.group + ": " + next2);
            it3 = it3;
            spinner = spinner;
        }
        Spinner spinner2 = spinner;
        Spinner spinner3 = this.skin.spinner(arrayList2);
        spinner3.setSelection(iArr2[0]);
        linearLayout3.addView(spinner3, this.skin.below(6.0f));
        final LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout.addView(linearLayout4);
        linearLayout4.addView(this.skin.label("Console command", -7497309), this.skin.below(14.0f));
        final EditText editTextInput = this.skin.input("noclip", 524289);
        editTextInput.setSingleLine(true);
        editTextInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(255)});
        if (entry != null && entry.isCommand()) {
            editTextInput.setText(entry.consoleCommand);
        }
        if (jSONObject != null) {
            editTextInput.setText(jSONObject.optString("consoleCommand"));
        }
        linearLayout4.addView(editTextInput, this.skin.below(6.0f));
        linearLayout4.addView(this.skin.text("What you would type in the console. Several commands: separate them with ; (\"+duck; +attack\"). Commands starting with + (+attack, +duck, +speed) are held while you hold the button. Examples: noclip · kill · say hello · impulse 100 · +attack", 12.5f, -10787217), this.skin.below(6.0f));
        linearLayout.addView(this.skin.label("Label · 1 to 4 characters", -7497309), this.skin.below(14.0f));
        final EditText editTextInput2 = this.skin.input(listAll.get(iArr[0]).label, 4097);
        editTextInput2.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        final Supplier supplier = new Supplier() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda7
            @Override // java.util.function.Supplier
            public final Object get() {
                return CustomButtonsActivity.lambda$edit$7(iArr2, listAll);
            }
        };
        final Supplier supplier2 = new Supplier() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda8
            @Override // java.util.function.Supplier
            public final Object get() {
                return CustomButtonsActivity.lambda$edit$8(zArr, editTextInput, listAll, iArr, supplier);
            }
        };
        if (jSONObject != null) {
            charSequenceOptString = jSONObject.optString(AnnotatedPrivateKey.LABEL);
        } else {
            charSequenceOptString = entry != null ? entry.label : (CharSequence) supplier2.get();
        }
        editTextInput2.setText(charSequenceOptString);
        editTextInput2.setHint((CharSequence) supplier2.get());
        linearLayout.addView(editTextInput2, this.skin.below(6.0f));
        final String[] strArr = {(String) supplier2.get()};
        final Runnable runnable = new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                CustomButtonsActivity.lambda$edit$9(editTextInput2, supplier2, strArr);
            }
        };
        final TextView textViewLabel = this.skin.label("Shape", -7497309);
        linearLayout.addView(textViewLabel, this.skin.below(14.0f));
        final LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout.addView(linearLayout5, this.skin.below(6.0f));
        final TextView textViewLabel2 = this.skin.label("Behaviour", -7497309);
        linearLayout.addView(textViewLabel2, this.skin.below(14.0f));
        final LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout.addView(linearLayout6, this.skin.below(6.0f));
        final TextView textViewText = this.skin.text("", 12.5f, -10787217);
        linearLayout.addView(textViewText, this.skin.below(6.0f));
        Runnable runnable2 = new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$edit$15(linearLayout2, zArr, runnable, runnableArr, linearLayout3, linearLayout4, editTextInput, editTextInput2, modeArr2, listAll, iArr, supplier, imageView, customButtonImageArr2, shapeArr, buttonSecondary, buttonSecondary2, textViewLabel, linearLayout5, linearLayout6, textViewLabel2, textViewText);
            }
        };
        final Runnable[] runnableArr = {runnable2};
        this.refreshEditor = runnable2;
        this.imagePicked = new Consumer() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda11
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                CustomButtonsActivity.lambda$edit$16(customButtonImageArr2, runnableArr, (CustomButtonImage) obj);
            }
        };
        this.captureEditor = new Supplier() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda12
            @Override // java.util.function.Supplier
            public final Object get() {
                return CustomButtonsActivity.lambda$edit$17(entry, zArr, listAll, iArr, supplier, editTextInput, editTextInput2, shapeArr, modeArr2, customButtonImageArr2);
            }
        };
        spinner2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.gmodvr.flat.CustomButtonsActivity.1
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
                int[] iArr3 = iArr;
                if (i == iArr3[0]) {
                    return;
                }
                iArr3[0] = i;
                runnable.run();
                runnableArr[0].run();
            }
        });
        spinner3.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.gmodvr.flat.CustomButtonsActivity.2
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
                int[] iArr3 = iArr2;
                if (i == iArr3[0]) {
                    return;
                }
                iArr3[0] = i;
                runnable.run();
                runnableArr[0].run();
            }
        });
        editTextInput.addTextChangedListener(new TextWatcher() { // from class: com.gmodvr.flat.CustomButtonsActivity.3
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                runnable.run();
                runnableArr[0].run();
            }
        });
        editTextInput2.addTextChangedListener(new TextWatcher() { // from class: com.gmodvr.flat.CustomButtonsActivity.4
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                runnableArr[0].run();
            }
        });
        runnableArr[0].run();
        ScrollView scrollViewScroller = Skin.scroller(this);
        scrollViewScroller.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        AlertDialog.Builder negativeButton = new AlertDialog.Builder(this).setTitle(entry == null ? "Add a button" : "Change button").setView(scrollViewScroller).setPositiveButton("Save", (DialogInterface.OnClickListener) null).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null);
        if (entry != null) {
            negativeButton.setNeutralButton("Remove", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda13
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    this.f$0.lambda$edit$18(entry, dialogInterface, i);
                }
            });
        }
        final AlertDialog alertDialogCreate = negativeButton.create();
        this.editorDialog = alertDialogCreate;
        alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda14
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                this.f$0.lambda$edit$19(dialogInterface);
            }
        });
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                this.f$0.lambda$edit$21(alertDialogCreate, entry, zArr, editTextInput, editTextInput2, modeArr2, shapeArr, listAll, iArr, supplier, customButtonImageArr2, dialogInterface);
            }
        });
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$edit$6(CustomButtonImage[] customButtonImageArr) {
        customButtonImageArr[0] = null;
        this.refreshEditor.run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ String lambda$edit$7(int[] iArr, List list) {
        int i = iArr[0];
        if (i == 0) {
            return null;
        }
        return ((CustomButtonKeys.Key) list.get(i - 1)).name;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ String lambda$edit$8(boolean[] zArr, EditText editText, List list, int[] iArr, Supplier supplier) {
        if (zArr[0]) {
            return CustomButtons.defaultCommandLabel(editText.getText().toString());
        }
        return CustomButtons.defaultLabel(((CustomButtonKeys.Key) list.get(iArr[0])).name, (String) supplier.get());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$edit$9(EditText editText, Supplier supplier, String[] strArr) {
        String strTrim = editText.getText().toString().trim();
        String str = (String) supplier.get();
        if (strTrim.isEmpty() || strTrim.equals(strArr[0])) {
            editText.setText(str);
        }
        editText.setHint(str);
        strArr[0] = str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public /* synthetic */ void lambda$edit$15(LinearLayout linearLayout, final boolean[] zArr, final Runnable runnable, final Runnable[] runnableArr, LinearLayout linearLayout2, LinearLayout linearLayout3, EditText editText, EditText editText2, final CustomButtons.Mode[] modeArr, List list, int[] iArr, Supplier supplier, ImageView imageView, CustomButtonImage[] customButtonImageArr, final CustomButtons.Shape[] shapeArr, Button button, Button button2, TextView textView, LinearLayout linearLayout4, LinearLayout linearLayout5, TextView textView2, TextView textView3) {
        String str;
        String strNormalizeCommandLabel;
        String string;
        Bitmap bitmap;
        String str2;
        linearLayout.removeAllViews();
        char c = 0;
        addSegment(linearLayout, "Key", !zArr[0], new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda20
            @Override // java.lang.Runnable
            public final void run() {
                CustomButtonsActivity.lambda$edit$10(zArr, runnable, runnableArr);
            }
        });
        addSegment(linearLayout, "Command", zArr[0], new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda21
            @Override // java.lang.Runnable
            public final void run() {
                CustomButtonsActivity.lambda$edit$11(zArr, runnable, runnableArr);
            }
        });
        linearLayout2.setVisibility(zArr[0] ? 8 : 0);
        linearLayout3.setVisibility(zArr[0] ? 0 : 8);
        ArrayList<CustomButtons.Mode> arrayList = new ArrayList();
        if (zArr[0]) {
            String string2 = editText.getText().toString();
            strNormalizeCommandLabel = CustomButtons.normalizeCommandLabel(editText2.getText().toString(), string2);
            boolean zHoldsCommands = CustomButtons.holdsCommands(string2);
            boolean zCanToggle = CustomButtons.canToggle(string2);
            if (zHoldsCommands) {
                arrayList.add(CustomButtons.Mode.HOLD);
            }
            if (zCanToggle) {
                arrayList.add(CustomButtons.Mode.TOGGLE);
            }
            boolean zAllMatch = CustomButtons.commandParts(string2).stream().allMatch(new Predicate() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda22
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return CustomButtonsActivity.lambda$edit$12((String) obj);
                }
            });
            if (!zHoldsCommands) {
                string = "Runs the command each time you tap the button.";
            } else if (modeArr[0] == CustomButtons.Mode.TOGGLE && zCanToggle) {
                string = "Tap to hold the + commands, tap again to let go.";
            } else {
                StringBuilder sb = new StringBuilder();
                if (zAllMatch) {
                    str2 = "Held while you hold the button.";
                } else {
                    str2 = "The + commands are held while you hold the button; the others run once when you press it.";
                }
                sb.append(str2);
                sb.append(zCanToggle ? "" : " Toggle needs + commands only, without anything after them (+duck; +attack).");
                string = sb.toString();
            }
        } else {
            CustomButtonKeys.Key key = (CustomButtonKeys.Key) list.get(iArr[0]);
            CustomButtonKeys.Key key2 = CustomButtonKeys.get((String) supplier.get());
            boolean z = key.isWheel() || (key2 != null && key2.isWheel());
            String strNormalizeLabel = CustomButtons.normalizeLabel(editText2.getText().toString(), key.name, (String) supplier.get());
            if (!z) {
                arrayList.addAll(Arrays.asList(CustomButtons.Mode.values()));
            }
            String str3 = key2 == null ? "The key is" : "Both keys are";
            if (z) {
                str = "Wheel: one step per tap, repeating while held.";
            } else if (modeArr[0] == CustomButtons.Mode.HOLD) {
                str = str3 + " down while you hold the button.";
            } else {
                str = "Tap to press, tap again to release.";
            }
            strNormalizeCommandLabel = strNormalizeLabel;
            string = str;
        }
        CustomButtonImage customButtonImage = customButtonImageArr[0];
        if (customButtonImage == null) {
            CustomButtonIcons customButtonIcons = this.icons;
            CustomButtons.Shape shape = shapeArr[0];
            if (strNormalizeCommandLabel == null) {
                strNormalizeCommandLabel = "?";
            }
            bitmap = customButtonIcons.bitmap(shape, strNormalizeCommandLabel);
        } else {
            bitmap = CustomButtonIcons.bitmap(customButtonImage);
        }
        imageView.setImageBitmap(bitmap);
        button.setText(this.imageLoading ? "Opening image…" : customButtonImageArr[0] == null ? "Choose image…" : "Replace image…");
        button.setEnabled(!this.imageLoading);
        button2.setEnabled(!this.imageLoading);
        button2.setVisibility(customButtonImageArr[0] == null ? 8 : 0);
        textView.setVisibility(customButtonImageArr[0] == null ? 0 : 8);
        linearLayout4.setVisibility(customButtonImageArr[0] == null ? 0 : 8);
        AlertDialog alertDialog = this.editorDialog;
        if (alertDialog != null && alertDialog.getButton(-1) != null) {
            this.editorDialog.getButton(-1).setEnabled(!this.imageLoading);
        }
        linearLayout4.removeAllViews();
        CustomButtons.Shape[] shapeArrValues = CustomButtons.Shape.values();
        int length = shapeArrValues.length;
        int i = 0;
        while (i < length) {
            final CustomButtons.Shape shape2 = shapeArrValues[i];
            addSegment(linearLayout4, shape2.title, shape2 == shapeArr[c] ? 1 : c, new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda23
                @Override // java.lang.Runnable
                public final void run() {
                    CustomButtonsActivity.lambda$edit$13(shapeArr, shape2, runnableArr);
                }
            });
            i++;
            c = 0;
        }
        linearLayout5.removeAllViews();
        boolean z2 = arrayList.size() > 1;
        linearLayout5.setVisibility(z2 ? 0 : 8);
        textView2.setVisibility((z2 || zArr[0]) ? 0 : 8);
        if (z2) {
            for (final CustomButtons.Mode mode : arrayList) {
                addSegment(linearLayout5, mode.title, mode == modeArr[0], new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda24
                    @Override // java.lang.Runnable
                    public final void run() {
                        CustomButtonsActivity.lambda$edit$14(modeArr, mode, runnableArr);
                    }
                });
            }
        }
        textView3.setText(string);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$edit$10(boolean[] zArr, Runnable runnable, Runnable[] runnableArr) {
        zArr[0] = false;
        runnable.run();
        runnableArr[0].run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$edit$11(boolean[] zArr, Runnable runnable, Runnable[] runnableArr) {
        zArr[0] = true;
        runnable.run();
        runnableArr[0].run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$edit$12(String str) {
        return str.startsWith("+");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$edit$13(CustomButtons.Shape[] shapeArr, CustomButtons.Shape shape, Runnable[] runnableArr) {
        shapeArr[0] = shape;
        runnableArr[0].run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$edit$14(CustomButtons.Mode[] modeArr, CustomButtons.Mode mode, Runnable[] runnableArr) {
        modeArr[0] = mode;
        runnableArr[0].run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$edit$16(CustomButtonImage[] customButtonImageArr, Runnable[] runnableArr, CustomButtonImage customButtonImage) {
        customButtonImageArr[0] = customButtonImage;
        runnableArr[0].run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ JSONObject lambda$edit$17(CustomButtons.Entry entry, boolean[] zArr, List list, int[] iArr, Supplier supplier, EditText editText, EditText editText2, CustomButtons.Shape[] shapeArr, CustomButtons.Mode[] modeArr, CustomButtonImage[] customButtonImageArr) {
        try {
            JSONObject jSONObjectPut = new JSONObject().put("existingId", entry == null ? -1 : entry.id).put("command", zArr[0]).put("key", ((CustomButtonKeys.Key) list.get(iArr[0])).name).put("with", supplier.get()).put("consoleCommand", editText.getText().toString()).put(AnnotatedPrivateKey.LABEL, editText2.getText().toString()).put("shape", shapeArr[0].id).put("mode", modeArr[0].id);
            CustomButtonImage customButtonImage = customButtonImageArr[0];
            return jSONObjectPut.put("image", customButtonImage == null ? null : customButtonImage.encoded);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$edit$18(CustomButtons.Entry entry, DialogInterface dialogInterface, int i) {
        confirmRemove(entry);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$edit$19(DialogInterface dialogInterface) {
        this.imagePicked = null;
        this.captureEditor = null;
        this.refreshEditor = null;
        this.editorDialog = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$edit$21(final AlertDialog alertDialog, final CustomButtons.Entry entry, final boolean[] zArr, final EditText editText, final EditText editText2, final CustomButtons.Mode[] modeArr, final CustomButtons.Shape[] shapeArr, final List list, final int[] iArr, final Supplier supplier, final CustomButtonImage[] customButtonImageArr, DialogInterface dialogInterface) {
        alertDialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda15
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$edit$20(entry, zArr, editText, editText2, modeArr, shapeArr, list, iArr, supplier, customButtonImageArr, alertDialog, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$edit$20(CustomButtons.Entry entry, boolean[] zArr, EditText editText, EditText editText2, CustomButtons.Mode[] modeArr, CustomButtons.Shape[] shapeArr, List list, int[] iArr, Supplier supplier, CustomButtonImage[] customButtonImageArr, AlertDialog alertDialog, View view) {
        CustomButtons.Entry entry2;
        if (this.imageLoading) {
            return;
        }
        int iNextId = entry == null ? CustomButtons.nextId(this.entries) : entry.id;
        int iNextSlot = entry == null ? CustomButtons.nextSlot(this.entries) : entry.slot;
        if (zArr[0]) {
            String strTrim = editText.getText().toString().trim();
            String strCommandError = CustomButtons.commandError(strTrim);
            if (strCommandError != null) {
                editText.setError(strCommandError);
                return;
            }
            String strNormalizeCommandLabel = CustomButtons.normalizeCommandLabel(editText2.getText().toString(), strTrim);
            if (strNormalizeCommandLabel == null) {
                editText2.setError("1 to 4 characters");
                return;
            }
            CustomButtons.Mode mode = modeArr[0];
            CustomButtons.Mode mode2 = CustomButtons.Mode.TOGGLE;
            try {
                entry2 = CustomButtons.validate(CustomButtons.Entry.ofCommand(iNextId, iNextSlot, strTrim, strNormalizeCommandLabel, shapeArr[0], (mode == mode2 && CustomButtons.canToggle(strTrim)) ? mode2 : CustomButtons.Mode.HOLD));
            } catch (IllegalArgumentException e) {
                editText.setError(e.getMessage());
                return;
            }
        } else {
            CustomButtonKeys.Key key = (CustomButtonKeys.Key) list.get(iArr[0]);
            String str = (String) supplier.get();
            if (key.name.equals(str)) {
                new AlertDialog.Builder(this).setTitle("Custom buttons").setMessage("Pick two different keys, or Nothing.").setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
                return;
            }
            String strNormalizeLabel = CustomButtons.normalizeLabel(editText2.getText().toString(), key.name, str);
            if (strNormalizeLabel == null) {
                editText2.setError("1 to 4 characters");
                return;
            }
            entry2 = new CustomButtons.Entry(iNextId, iNextSlot, key.name, str, strNormalizeLabel, shapeArr[0], modeArr[0]);
        }
        CustomButtons.Entry entryWithImage = entry2.withImage(customButtonImageArr[0]);
        ArrayList arrayList = new ArrayList(this.entries);
        if (entry == null) {
            arrayList.add(entryWithImage);
        } else {
            for (int i = 0; i < arrayList.size(); i++) {
                if (arrayList.get(i).id == entry.id) {
                    arrayList.set(i, entryWithImage);
                }
            }
        }
        if (persist(arrayList)) {
            alertDialog.dismiss();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickImage() {
        if (this.imageLoading || this.imagePicked == null) {
            return;
        }
        try {
            startActivityForResult(new Intent("android.intent.action.OPEN_DOCUMENT").setType("image/*").addCategory("android.intent.category.OPENABLE"), 1);
        } catch (ActivityNotFoundException | SecurityException e) {
            imageError("Could not open the image picker: " + e.getMessage());
        }
    }

    @Override // android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i != 1 || i2 != -1 || intent == null || intent.getData() == null || this.imagePicked == null) {
            return;
        }
        final Uri data = intent.getData();
        final Consumer<CustomButtonImage> consumer = this.imagePicked;
        this.imageLoading = true;
        this.refreshEditor.run();
        this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onActivityResult$23(data, consumer);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$23(Uri uri, final Consumer consumer) {
        final CustomButtonImage customButtonImageImportImage;
        CustomButtonImage customButtonImage = null;
        message = null;
        final String message = null;
        customButtonImage = null;
        try {
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(uri);
            try {
                customButtonImageImportImage = CustomButtonIcons.importImage(inputStreamOpenInputStream);
                if (inputStreamOpenInputStream != null) {
                    try {
                        inputStreamOpenInputStream.close();
                    } catch (IOException | RuntimeException e) {
                        e = e;
                        customButtonImage = customButtonImageImportImage;
                        customButtonImageImportImage = customButtonImage;
                        message = e.getMessage();
                    }
                }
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
        } catch (IOException e2) {
            e = e2;
        } catch (RuntimeException e3) {
            e = e3;
        }
        runOnUiThread(new Runnable() { // from class: com.gmodvr.flat.CustomButtonsActivity$$ExternalSyntheticLambda18
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onActivityResult$22(consumer, customButtonImageImportImage, message);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$22(Consumer consumer, CustomButtonImage customButtonImage, String str) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        this.imageLoading = false;
        if (consumer != this.imagePicked) {
            Runnable runnable = this.refreshEditor;
            if (runnable != null) {
                runnable.run();
                return;
            }
            return;
        }
        if (customButtonImage != null) {
            consumer.accept(customButtonImage);
            return;
        }
        this.refreshEditor.run();
        imageError("Could not use this image: " + str);
    }

    private void imageError(String str) {
        new AlertDialog.Builder(this).setTitle("Custom button image").setMessage(str).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
    }

    @Override // android.app.Activity
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        Supplier<JSONObject> supplier = this.captureEditor;
        if (supplier == null) {
            return;
        }
        try {
            String strSave = ControlDrafts.save(this, this.editorStateId, supplier.get());
            this.editorStateId = strSave;
            bundle.putString("editorStateId", strSave);
        } catch (IOException e) {
            imageError("Could not keep the button draft: " + e.getMessage());
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        this.worker.shutdownNow();
        if (isFinishing()) {
            ControlDrafts.delete(this, this.editorStateId);
        }
        super.onDestroy();
    }

    private void addSegment(LinearLayout linearLayout, String str, boolean z, Runnable runnable) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, this.skin.dp(38.0f), 1.0f);
        if (linearLayout.getChildCount() > 0) {
            layoutParams.leftMargin = this.skin.dp(6.0f);
        }
        linearLayout.addView(this.skin.segment(str, z, runnable), layoutParams);
    }
}
