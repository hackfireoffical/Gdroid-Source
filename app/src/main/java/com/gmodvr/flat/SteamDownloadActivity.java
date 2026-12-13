package com.gmodvr.flat;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.protobuf.DescriptorProtos;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public final class SteamDownloadActivity extends Activity {
    static final String LIST = "workshop_list";
    static final String LIST_DISABLED = "workshop_list_disabled";
    static final String LIST_TITLE = "workshop_list_title";
    private LinearLayout access;
    private TextView accountStatus;
    private TextView authPrompt;
    private TextView bytes;
    private EditText code;
    private Button collection;
    private LinearLayout controls;
    private Button discard;
    private String error;
    private LinearLayout finishedBlock;
    private LinearLayout finishedRows;
    private String franchise;
    private Button gameDownload;
    private Spinner games;
    private LinearLayout guard;
    private Spinner languages;
    private String notice;
    private int noticeRevision;
    private EditText password;
    private Button pause;
    private ProgressBar progress;
    private CheckBox remember;
    private Button resume;
    private Button sendCode;
    private Button signIn;
    private TextView signout;
    private Skin skin;
    private TextView status;
    private LinearLayout transfer;
    private EditText username;
    private LinearLayout waitingBlock;
    private LinearLayout waitingRows;
    private EditText workshop;
    private Button workshopDownload;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private String reviewOpened = "";
    private int listsRevision = -1;
    private final List<GameContentProfile> profiles = new ArrayList();
    private final Runnable refresh = new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity.1
        @Override // java.lang.Runnable
        public void run() {
            SteamDownloadActivity.this.render();
            SteamDownloadActivity.this.ui.postDelayed(this, 500L);
        }
    };

    public interface ListEdit {
        void apply(WorkshopRequests workshopRequests) throws Exception;
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.profiles.addAll(GameContentProfile.all());
        String stringExtra = getIntent().getStringExtra("franchise");
        this.franchise = stringExtra;
        Skin skinOf = Skin.of(this, stringExtra);
        this.skin = skinOf;
        LinearLayout linearLayoutScreen = skinOf.screen("Steam downloads", "Download your owned Source games directly from Steam to this device.");
        LinearLayout linearLayoutPanel = this.skin.panel(-1548209);
        this.access = linearLayoutPanel;
        linearLayoutPanel.addView(this.skin.label("Storage access needed", -1548209));
        this.access.addView(this.skin.text("Downloads are written to shared storage, which needs all-files access.", 14.0f, -1643795), this.skin.below(4.0f));
        this.access.addView(this.skin.secondary("Grant storage access", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$0();
            }
        }), this.skin.below(12.0f));
        linearLayoutScreen.addView(this.access, this.skin.below(20.0f));
        Skin skin = this.skin;
        this.transfer = skin.panel(skin.accent);
        TextView textViewText = this.skin.text("", 14.0f, -1643795);
        this.status = textViewText;
        this.transfer.addView(textViewText);
        TextView textViewLabel = this.skin.label("", -7497309);
        this.bytes = textViewLabel;
        this.transfer.addView(textViewLabel, this.skin.below(6.0f));
        ProgressBar progressBarProgress = this.skin.progress();
        this.progress = progressBarProgress;
        progressBarProgress.setMax(DescriptorProtos.Edition.EDITION_2023_VALUE);
        LinearLayout.LayoutParams layoutParamsBelow = this.skin.below(10.0f);
        layoutParamsBelow.height = this.skin.dp(3.0f);
        this.transfer.addView(this.progress, layoutParamsBelow);
        this.controls = new LinearLayout(this);
        this.pause = this.skin.secondary("Pause", new SteamDownloadActivity$$ExternalSyntheticLambda11());
        this.resume = this.skin.secondary("Resume", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda12
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.resume();
            }
        });
        Button buttonSecondary = this.skin.secondary("Discard", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.discard();
            }
        });
        this.discard = buttonSecondary;
        Button[] buttonArr = {this.pause, this.resume, buttonSecondary};
        for (int i = 0; i < 3; i++) {
            Button button = buttonArr[i];
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            if (this.controls.getChildCount() > 0) {
                layoutParams.leftMargin = this.skin.dp(8.0f);
            }
            this.controls.addView(button, layoutParams);
        }
        this.transfer.addView(this.controls, this.skin.below(14.0f));
        Button buttonSecondary2 = this.skin.secondary("Workshop collection: review and progress", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda14
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.openCollection();
            }
        });
        this.collection = buttonSecondary2;
        this.transfer.addView(buttonSecondary2, this.skin.below(10.0f));
        linearLayoutScreen.addView(this.transfer, this.skin.below(20.0f));
        LinearLayout linearLayout = new LinearLayout(this);
        this.waitingBlock = linearLayout;
        linearLayout.setOrientation(1);
        this.waitingBlock.addView(this.skin.section("Up next"));
        LinearLayout linearLayout2 = new LinearLayout(this);
        this.waitingRows = linearLayout2;
        linearLayout2.setOrientation(1);
        this.waitingBlock.addView(this.waitingRows, this.skin.below(4.0f));
        this.waitingBlock.addView(this.skin.link("Remove all waiting downloads", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda15
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$2();
            }
        }), this.skin.below(2.0f));
        linearLayoutScreen.addView(this.waitingBlock, this.skin.below(20.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.finishedBlock = linearLayout3;
        linearLayout3.setOrientation(1);
        this.finishedBlock.addView(this.skin.section("Finished"));
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.finishedRows = linearLayout4;
        linearLayout4.setOrientation(1);
        this.finishedBlock.addView(this.finishedRows, this.skin.below(4.0f));
        this.finishedBlock.addView(this.skin.link("Clear finished", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$4();
            }
        }), this.skin.below(2.0f));
        linearLayoutScreen.addView(this.finishedBlock, this.skin.below(20.0f));
        Skin skin2 = this.skin;
        LinearLayout linearLayoutPanel2 = skin2.panel(skin2.accent);
        this.guard = linearLayoutPanel2;
        Skin skin3 = this.skin;
        linearLayoutPanel2.addView(skin3.label("Steam Guard", skin3.accent));
        TextView textViewText2 = this.skin.text("", 14.0f, -1643795);
        this.authPrompt = textViewText2;
        this.guard.addView(textViewText2, this.skin.below(4.0f));
        LinearLayout linearLayout5 = new LinearLayout(this);
        EditText editTextInput = this.skin.input("Code", 4097);
        this.code = editTextInput;
        editTextInput.setSaveEnabled(false);
        linearLayout5.addView(this.code, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button buttonPrimary = this.skin.primary("Submit", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$5();
            }
        });
        this.sendCode = buttonPrimary;
        buttonPrimary.setMinHeight(this.skin.dp(44.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.leftMargin = this.skin.dp(8.0f);
        linearLayout5.addView(this.sendCode, layoutParams2);
        this.guard.addView(linearLayout5, this.skin.below(12.0f));
        linearLayoutScreen.addView(this.guard, this.skin.below(12.0f));
        linearLayoutScreen.addView(this.skin.section("Account"), this.skin.below(28.0f));
        SteamCredentialStore steamCredentialStore = new SteamCredentialStore(this);
        EditText editTextField = field(linearLayoutScreen, "Account name", "", 145);
        this.username = editTextField;
        editTextField.setText(steamCredentialStore.username());
        this.password = field(linearLayoutScreen, "Password", "", 129);
        CheckBox checkBoxCheck = this.skin.check("Remember Steam sign-in on this device");
        this.remember = checkBoxCheck;
        checkBoxCheck.setChecked(!steamCredentialStore.username().isEmpty());
        linearLayoutScreen.addView(this.remember, this.skin.below(10.0f));
        linearLayoutScreen.addView(this.skin.text("Save a Steam sign-in here to join servers. Entering account details alone does not sign you in.", 12.5f, -7497309), this.skin.below(8.0f));
        Button buttonPrimary2 = this.skin.primary("Sign in for multiplayer", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda18
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.signIn();
            }
        });
        this.signIn = buttonPrimary2;
        linearLayoutScreen.addView(buttonPrimary2, this.skin.below(12.0f));
        TextView textViewText3 = this.skin.text("", 13.0f, -7497309);
        this.accountStatus = textViewText3;
        linearLayoutScreen.addView(textViewText3, this.skin.below(8.0f));
        this.signout = this.skin.link("Forget saved account", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda19
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$6();
            }
        });
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.leftMargin = -this.skin.dp(8.0f);
        linearLayoutScreen.addView(this.signout, layoutParams3);
        linearLayoutScreen.addView(this.skin.section("Game"), this.skin.below(24.0f));
        linearLayoutScreen.addView(this.skin.label("Title", -7497309), this.skin.below(14.0f));
        ArrayList arrayList = new ArrayList();
        Iterator<GameContentProfile> it = this.profiles.iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().displayName);
        }
        Spinner spinner = this.skin.spinner(arrayList);
        this.games = spinner;
        linearLayoutScreen.addView(spinner, this.skin.below(6.0f));
        String stringExtra2 = getIntent().getStringExtra("profile");
        if (stringExtra2 == null) {
            stringExtra2 = SteamDownloadService.prefs(this).getString("profile", GameContentProfile.DEFAULT.id);
        }
        for (int i2 = 0; i2 < this.profiles.size(); i2++) {
            if (this.profiles.get(i2).id.equals(stringExtra2)) {
                this.games.setSelection(i2);
            }
        }
        linearLayoutScreen.addView(this.skin.label("Language", -7497309), this.skin.below(14.0f));
        Spinner spinner2 = this.skin.spinner(SteamLanguages.downloadNames());
        this.languages = spinner2;
        linearLayoutScreen.addView(spinner2, this.skin.below(6.0f));
        String string = SteamDownloadService.prefs(this).getString("language", "english");
        for (int i3 = 0; i3 < 14; i3++) {
            if (SteamLanguages.KEYS[i3].equals(string)) {
                this.languages.setSelection(i3);
            }
        }
        Button buttonPrimary3 = this.skin.primary("Download selected game", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.startGame();
            }
        });
        this.gameDownload = buttonPrimary3;
        linearLayoutScreen.addView(buttonPrimary3, this.skin.below(18.0f));
        linearLayoutScreen.addView(this.skin.section("Steam Workshop"), this.skin.below(32.0f));
        CheckBox checkBoxCheck2 = this.skin.check("Keep add-ons packed");
        checkBoxCheck2.setChecked(SteamDownloadService.packedAddons(this));
        checkBoxCheck2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda6
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$onCreate$7(compoundButton, z);
            }
        });
        linearLayoutScreen.addView(checkBoxCheck2, this.skin.below(12.0f));
        linearLayoutScreen.addView(this.skin.text("Use archives for new Garry's Mod Workshop installs and server downloads. Turn off to unpack files instead. Add-ons of 2 GiB or more use unpacking. Existing installs keep their current format.", 12.5f, -7497309), this.skin.below(6.0f));
        CheckBox checkBoxCheck3 = this.skin.check("Choose required items before downloading");
        checkBoxCheck3.setChecked(SteamDownloadService.askRequired(this));
        checkBoxCheck3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda7
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$onCreate$8(compoundButton, z);
            }
        });
        linearLayoutScreen.addView(checkBoxCheck3, this.skin.below(12.0f));
        linearLayoutScreen.addView(this.skin.text("When a Garry's Mod Workshop addon needs other addons (its Required items), list the missing ones first so you can untick any you don't want. Off: they download with it. Server joins and in-game downloads still get every required item.", 12.5f, -7497309), this.skin.below(6.0f));
        linearLayoutScreen.addView(this.skin.secondary("Browse Garry's Mod Workshop", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$9();
            }
        }), this.skin.below(12.0f));
        EditText editTextField2 = field(linearLayoutScreen, "Item or collection", "ID or URL", 145);
        this.workshop = editTextField2;
        editTextField2.setText(bundle == null ? SteamDownloadService.prefs(this).getString("workshop", "") : bundle.getString("workshop", ""));
        linearLayoutScreen.addView(this.skin.text("Browse the Workshop above, or paste an item or collection URL or ID. Garry's Mod items install into garrysmod/addons and need no Steam account (leave the account empty); other games' items go into custom/. A collection is listed first, so you can see its size and choose what to download. While a download runs, new ones wait under Up next and start in turn.", 12.5f, -7497309), this.skin.below(8.0f));
        Button buttonSecondary3 = this.skin.secondary("Download workshop mod", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.requestWorkshop();
            }
        });
        this.workshopDownload = buttonSecondary3;
        linearLayoutScreen.addView(buttonSecondary3, this.skin.below(12.0f));
        linearLayoutScreen.addView(this.skin.rule(), this.skin.hairline(32.0f));
        linearLayoutScreen.addView(this.skin.row("Open mod manager", null, null, new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreate$10();
            }
        }));
        if (bundle == null) {
            acceptWorkshopItem(getIntent());
        }
        if (bundle == null) {
            acceptWorkshopList(getIntent());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0() {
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

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$2() {
        editLists(new ListEdit() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda20
            @Override // com.gmodvr.flat.SteamDownloadActivity.ListEdit
            public final void apply(WorkshopRequests workshopRequests) throws IOException {
                workshopRequests.clearWaiting();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$4() {
        editLists(new ListEdit() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda3
            @Override // com.gmodvr.flat.SteamDownloadActivity.ListEdit
            public final void apply(WorkshopRequests workshopRequests) throws IOException {
                workshopRequests.clearFinished();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$5() {
        SteamDownloadService.submitCode(this.code.getText().toString());
        this.code.setText("");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$6() {
        new SteamCredentialStore(this).clear();
        SteamDownloadService.clearSignInMessage();
        this.username.setText("");
        this.password.setText("");
        this.remember.setChecked(false);
        this.error = "Saved Steam account removed.";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$7(CompoundButton compoundButton, boolean z) {
        if (z == SteamDownloadService.packedAddons(this) || SteamDownloadService.setPackedAddons(this, z)) {
            return;
        }
        Toast.makeText(this, "Could not save add-on setting", 1).show();
        compoundButton.setChecked(SteamDownloadService.packedAddons(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$8(CompoundButton compoundButton, boolean z) {
        if (z == SteamDownloadService.askRequired(this) || SteamDownloadService.setAskRequired(this, z)) {
            return;
        }
        Toast.makeText(this, "Could not save required items setting", 1).show();
        compoundButton.setChecked(SteamDownloadService.askRequired(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$9() {
        startActivity(new Intent(this, (Class<?>) WorkshopBrowserActivity.class).putExtra("franchise", this.franchise).putExtra("from_downloads", true).putExtra("workshop_page", WorkshopLinks.itemPage(this.workshop.getText().toString())));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$10() {
        startActivity(new Intent(this, (Class<?>) ModManagerActivity.class).putExtra("franchise", this.franchise));
    }

    private void acceptWorkshopList(Intent intent) {
        String stringExtra = intent.getStringExtra(LIST);
        if (stringExtra == null) {
            return;
        }
        this.error = null;
        try {
            List<Long> listWorkshopIds = SteamFiles.workshopIds(stringExtra);
            String stringExtra2 = intent.getStringExtra(LIST_DISABLED);
            this.notice = queuedText(SteamDownloadService.startList(this, listWorkshopIds, intent.getStringExtra(LIST_TITLE), (stringExtra2 == null || stringExtra2.isEmpty()) ? Collections.emptySet() : new HashSet(SteamFiles.workshopIds(stringExtra2)), SteamDownloadService.savedOrAnonymous(this)));
            askForNotifications();
        } catch (Exception e) {
            this.error = "Could not download the missing addons: " + e.getMessage();
        }
        render();
    }

    private void acceptWorkshopItem(Intent intent) {
        String stringExtra = intent.getStringExtra("workshop_item");
        if (stringExtra == null) {
            return;
        }
        try {
            this.workshop.setText(Long.toUnsignedString(SteamFiles.workshopId(stringExtra)));
            requestWorkshop();
        } catch (IllegalArgumentException unused) {
            this.error = "Invalid Workshop item ID";
            render();
        }
        this.transfer.post(new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$acceptWorkshopItem$11();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$acceptWorkshopItem$11() {
        this.transfer.requestRectangleOnScreen(new Rect(0, 0, this.transfer.getWidth(), this.transfer.getHeight()), false);
    }

    @Override // android.app.Activity
    public void onSaveInstanceState(Bundle bundle) {
        bundle.putString("workshop", this.workshop.getText().toString());
        super.onSaveInstanceState(bundle);
    }

    private EditText field(LinearLayout linearLayout, String str, String str2, int i) {
        linearLayout.addView(this.skin.label(str, -7497309), this.skin.below(14.0f));
        EditText editTextInput = this.skin.input(str2, i);
        editTextInput.setSaveEnabled(false);
        linearLayout.addView(editTextInput, this.skin.below(6.0f));
        return editTextInput;
    }

    private SteamDownloadService.Credentials typedLogin() {
        return new SteamDownloadService.Credentials(this.username.getText().toString().trim(), this.password.getText().toString(), this.remember.isChecked());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startGame() {
        this.error = null;
        this.notice = null;
        try {
            SteamDownloadService.start(this, this.profiles.get(this.games.getSelectedItemPosition()).id, "", SteamLanguages.KEYS[this.languages.getSelectedItemPosition()], typedLogin(), false);
            this.password.setText("");
            askForNotifications();
        } catch (Exception e) {
            this.error = e.getMessage();
        }
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestWorkshop() {
        this.error = null;
        this.notice = null;
        try {
            int iRequest = SteamDownloadService.request(this, this.profiles.get(this.games.getSelectedItemPosition()).id, this.workshop.getText().toString().trim(), SteamLanguages.KEYS[this.languages.getSelectedItemPosition()], "", Collections.emptyList(), typedLogin());
            if (iRequest == 0) {
                this.password.setText("");
            }
            this.notice = queuedText(iRequest);
            askForNotifications();
        } catch (Exception e) {
            this.error = e.getMessage();
        }
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resume() {
        this.error = null;
        this.notice = null;
        try {
            SteamDownloadService.resume(this, typedLogin());
            this.password.setText("");
            askForNotifications();
        } catch (Exception e) {
            this.error = e.getMessage();
        }
        render();
    }

    private String queuedText(int i) {
        String str;
        if (i == 0) {
            return null;
        }
        this.noticeRevision = SteamDownloadService.requests(this).revision();
        if (i == -1) {
            return "That download is already running or waiting.";
        }
        if (!SteamDownloadService.active()) {
            str = "It starts after the unfinished download above: resume it, or discard it to skip it.";
        } else if (i == 1) {
            str = "It starts when the current download ends.";
        } else {
            str = "It is number " + i + " in line.";
        }
        return "Added to Up next. " + str;
    }

    private void askForNotifications() {
        if (Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0) {
            return;
        }
        requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9);
    }

    private void editLists(ListEdit listEdit) {
        this.error = null;
        try {
            listEdit.apply(SteamDownloadService.requests(this));
        } catch (Exception e) {
            this.error = e.getMessage();
        }
        render();
    }

    private void renderLists() {
        WorkshopRequests workshopRequestsRequests = SteamDownloadService.requests(this);
        int iRevision = workshopRequestsRequests.revision();
        if (iRevision == this.listsRevision) {
            return;
        }
        this.listsRevision = iRevision;
        List<WorkshopRequests.Request> listWaiting = workshopRequestsRequests.waiting();
        this.waitingRows.removeAllViews();
        int i = 0;
        while (i < listWaiting.size()) {
            final WorkshopRequests.Request request = listWaiting.get(i);
            GameContentProfile gameContentProfileForId = GameContentProfile.forId(request.profile);
            StringBuilder sb = new StringBuilder();
            i++;
            sb.append(i);
            sb.append(". ");
            sb.append(request.title.isEmpty() ? "" : "Workshop " + request.workshop.replace(",", ", ") + " · ");
            sb.append(gameContentProfileForId == null ? request.profile : gameContentProfileForId.displayName);
            this.waitingRows.addView(this.skin.row(request.name(), sb.toString(), this.skin.trash("Remove " + request.name(), new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$renderLists$13(request);
                }
            }), null));
        }
        this.waitingBlock.setVisibility(listWaiting.isEmpty() ? 8 : 0);
        List<WorkshopRequests.Finished> listFinished = workshopRequestsRequests.finished();
        this.finishedRows.removeAllViews();
        for (final WorkshopRequests.Finished finished : listFinished) {
            LinearLayout linearLayoutRow = this.skin.row(finished.title, finished.message, finished.retry.isEmpty() ? null : this.skin.link("Retry failed", new Runnable() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda22
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$renderLists$14(finished);
                }
            }), null);
            this.finishedRows.addView(linearLayoutRow);
            if (!finished.ok) {
                View childAt = linearLayoutRow.getChildAt(0);
                if (childAt instanceof LinearLayout) {
                    View childAt2 = ((LinearLayout) childAt).getChildAt(1);
                    if (childAt2 instanceof TextView) {
                        ((TextView) childAt2).setTextColor(-1548209);
                    }
                }
            }
        }
        this.finishedBlock.setVisibility(listFinished.isEmpty() ? 8 : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$renderLists$12(WorkshopRequests.Request request, WorkshopRequests workshopRequests) throws Exception {
        workshopRequests.remove(request.key);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renderLists$13(final WorkshopRequests.Request request) {
        editLists(new ListEdit() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda1
            @Override // com.gmodvr.flat.SteamDownloadActivity.ListEdit
            public final void apply(WorkshopRequests workshopRequests) throws Exception {
                SteamDownloadActivity.lambda$renderLists$12(request, workshopRequests);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: retryFinished, reason: merged with bridge method [inline-methods] */
    public void lambda$renderLists$14(WorkshopRequests.Finished finished) {
        this.error = null;
        this.notice = null;
        try {
            WorkshopRequests.Request requestRetryRequest = finished.retryRequest();
            int iRequest = SteamDownloadService.request(this, requestRetryRequest.profile, requestRetryRequest.workshop, requestRetryRequest.language, requestRetryRequest.title, disabledIds(requestRetryRequest.disabled), SteamDownloadService.savedOrAnonymous(this));
            SteamDownloadService.requests(this).removeFinished(finished.key);
            this.notice = queuedText(iRequest);
            askForNotifications();
        } catch (Exception e) {
            this.error = e.getMessage();
        }
        render();
    }

    private static List<Long> disabledIds(String str) {
        return str.isEmpty() ? Collections.emptyList() : SteamFiles.workshopIds(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void signIn() {
        this.error = null;
        try {
            SteamDownloadService.signIn(this, new SteamDownloadService.Credentials(this.username.getText().toString().trim(), this.password.getText().toString(), this.remember.isChecked()));
            this.password.setText("");
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9);
            }
        } catch (Exception e) {
            this.error = e.getMessage();
        }
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openCollection() {
        startActivity(new Intent(this, (Class<?>) WorkshopQueueActivity.class).putExtra("franchise", this.franchise));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void discard() {
        this.error = null;
        SteamDownloadService.discard(this, new Consumer() { // from class: com.gmodvr.flat.SteamDownloadActivity$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$discard$15((String) obj);
            }
        });
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$discard$15(String str) {
        this.error = str;
        if (isDestroyed()) {
            return;
        }
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void render() {
        int i;
        boolean zActive = SteamDownloadService.active();
        boolean zDiscarding = SteamDownloadService.discarding();
        boolean z = zActive || zDiscarding;
        boolean zActivationPending = SteamDownloadService.activationPending(this);
        boolean zIsEmpty = SteamDownloadService.prefs(this).getString("token", "").isEmpty();
        String string = SteamDownloadService.prefs(this).getString("state", "idle");
        boolean z2 = (zIsEmpty || string.equals("complete")) ? false : true;
        int size = SteamDownloadService.requests(this).size();
        this.gameDownload.setEnabled((z || zActivationPending) ? false : true);
        this.signIn.setEnabled(!z);
        this.workshopDownload.setEnabled((zDiscarding || SteamDownloadService.signingIn()) ? false : true);
        this.workshopDownload.setText((z || z2 || zActivationPending || size > 0) ? "Add workshop mod to Up next" : "Download workshop mod");
        this.resume.setEnabled(!z && (z2 || size > 0));
        this.resume.setText((z2 || size == 0) ? "Resume" : "Start next");
        this.discard.setEnabled(!z && z2);
        this.pause.setEnabled(SteamDownloadService.canPause());
        this.pause.setText(SteamDownloadService.signingIn() ? "Cancel sign-in" : "Pause");
        this.signout.setEnabled(!z);
        this.games.setEnabled(!zDiscarding);
        this.languages.setEnabled(!z);
        this.username.setEnabled(!z);
        this.password.setEnabled(!z);
        this.workshop.setEnabled(!zDiscarding);
        this.remember.setEnabled(!z);
        String strSignInMessage = SteamDownloadService.signInMessage();
        TextView textView = this.accountStatus;
        if (strSignInMessage.isEmpty()) {
            strSignInMessage = new SteamCredentialStore(this).hasSavedSession() ? "Steam sign-in saved on this device." : "No Steam sign-in is saved on this device.";
        }
        textView.setText(strSignInMessage);
        String strChallenge = SteamDownloadService.challenge();
        this.authPrompt.setText(strChallenge);
        this.guard.setVisibility(strChallenge.isEmpty() ? 8 : 0);
        this.access.setVisibility((!Storage.usesSharedContent(this) || LocalFolder.hasAccess(this)) ? 8 : 0);
        if (this.notice != null && SteamDownloadService.requests(this).revision() != this.noticeRevision) {
            this.notice = null;
        }
        String strStatus = this.error;
        if (strStatus == null) {
            strStatus = zDiscarding ? "Removing unfinished download…" : SteamDownloadService.status(this);
        }
        TextView textView2 = this.status;
        if (this.error == null && this.notice != null) {
            strStatus = strStatus + "\n\n" + this.notice;
        }
        textView2.setText(strStatus);
        LinearLayout linearLayout = this.transfer;
        if (this.error != null) {
            i = -1548209;
        } else if (z) {
            i = this.skin.accent;
        } else {
            i = string.equals("complete") ? -7943825 : -10787217;
        }
        Skin.mark(linearLayout, i);
        long jCompleted = SteamDownloadService.completed(this);
        long j = SteamDownloadService.total(this);
        this.progress.setIndeterminate(zActive && j == 0);
        this.progress.setProgress(j == 0 ? 0 : (int) Math.min(1000.0d, (jCompleted * 1000.0d) / j));
        this.progress.setVisibility((zActive || j > 0) ? 0 : 8);
        this.bytes.setText(r4 == 0 ? "" : String.format(Locale.ROOT, "%.2f / %.2f GiB verified", Double.valueOf(jCompleted / 1.073741824E9d), Double.valueOf(j / 1.073741824E9d)));
        this.bytes.setVisibility(r4 == 0 ? 8 : 0);
        this.controls.setVisibility((this.pause.isEnabled() || this.resume.isEnabled() || this.discard.isEnabled()) ? 0 : 8);
        renderLists();
        this.collection.setVisibility((SteamDownloadService.hasQueue(this) || SteamDownloadService.awaitingSelection()) ? 0 : 8);
        String string2 = SteamDownloadService.prefs(this).getString("token", "");
        if (!SteamDownloadService.awaitingSelection() || string2.equals(this.reviewOpened)) {
            return;
        }
        this.reviewOpened = string2;
        openCollection();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        this.ui.post(this.refresh);
    }

    @Override // android.app.Activity
    public void onPause() {
        this.ui.removeCallbacks(this.refresh);
        super.onPause();
    }

    @Override // android.app.Activity
    public void onDestroy() {
        this.password.setText("");
        this.code.setText("");
        this.ui.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
