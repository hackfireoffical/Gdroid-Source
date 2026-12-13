package com.gmodvr.flat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.ColorDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ToggleButton;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public final class ProfileActivity extends Activity {
    private static final int PICK_DEFAULT = 2;
    private static final int PICK_OWN = 1;
    private String message;
    private boolean messageError;
    private boolean refreshing;
    private ScrollView scroll;
    private Skin skin;
    private boolean started;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.skin = Skin.of(this, getIntent().getStringExtra("franchise"));
        this.started = bundle != null;
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        render();
        if (this.started) {
            return;
        }
        this.started = true;
        if (!SteamProfileSync.dueAutomatically(this, PlayerProfile.compute(this)) || SteamDownloadService.active()) {
            return;
        }
        refreshFromSteam(true);
    }

    @Override // android.app.Activity
    public void onDestroy() {
        this.ui.removeCallbacksAndMessages(null);
        this.worker.shutdown();
        super.onDestroy();
    }

    private void render() {
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        ScrollView scrollView = this.scroll;
        final int scrollY = scrollView == null ? 0 : scrollView.getScrollY();
        LinearLayout linearLayoutScreen = this.skin.screen("Profile", "How you appear in Garry's Mod. With a saved Steam sign-in, your name, ID, country and avatar come from your Steam account; you can override them here. Everything also works without Steam. Changes apply the next time the game starts.");
        this.scroll = (ScrollView) linearLayoutScreen.getParent();
        final PlayerProfile.Snapshot snapshotCompute = PlayerProfile.compute(this);
        if (this.message != null) {
            Skin skin = this.skin;
            LinearLayout linearLayoutPanel = skin.panel(this.messageError ? -1548209 : skin.accent);
            TextView textViewText = this.skin.text(this.message, 14.0f, -1643795);
            textViewText.setAccessibilityLiveRegion(1);
            linearLayoutPanel.addView(textViewText);
            linearLayoutScreen.addView(linearLayoutPanel, this.skin.below(20.0f));
        }
        linearLayoutScreen.addView(this.skin.section("Steam"), this.skin.below(24.0f));
        if (snapshotCompute.linked) {
            Skin skin2 = this.skin;
            if (snapshotCompute.steamName != null) {
                str5 = "Signed in as " + snapshotCompute.steamName;
            } else {
                str5 = "Signed in";
            }
            linearLayoutScreen.addView(skin2.row("Steam account", str5, null, null));
            if (snapshotCompute.steamFetched == 0) {
                str6 = "Name, country and avatar not loaded yet.";
            } else {
                str6 = "Last updated " + ((Object) DateUtils.getRelativeTimeSpanString(snapshotCompute.steamFetched, System.currentTimeMillis(), 60000L)) + ".";
            }
            Skin skin3 = this.skin;
            boolean z = this.refreshing;
            if (z) {
                str6 = "Updating…";
            }
            linearLayoutScreen.addView(skin3.row("Refresh from Steam", str6, null, z ? null : new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$render$0();
                }
            }));
        } else {
            linearLayoutScreen.addView(this.skin.row("Sign in to Steam", "Optional. With a saved Steam sign-in, your Steam name, ID, country and avatar are used automatically.", null, new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$render$1();
                }
            }));
        }
        linearLayoutScreen.addView(this.skin.section("Identity"), this.skin.below(28.0f));
        if ("custom".equals(snapshotCompute.nameSource)) {
            str = "Custom";
        } else {
            str = "steam".equals(snapshotCompute.nameSource) ? "Steam" : "Default";
        }
        Skin skin4 = this.skin;
        linearLayoutScreen.addView(skin4.row("Name", snapshotCompute.name, skin4.tag(str, -7497309), new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$render$2(snapshotCompute);
            }
        }));
        linearLayoutScreen.addView(this.skin.row("SteamID", Long.toUnsignedString(snapshotCompute.steamId64), this.skin.tag(snapshotCompute.linked ? "Steam" : "Local", -7497309), null));
        Skin skin5 = this.skin;
        if (snapshotCompute.linked) {
            str2 = "Your Steam account's ID, from your saved sign-in.";
        } else {
            str2 = "A local ID made on this device. It is used only for your own player in singleplayer and on servers you host; Steam servers always see your real Steam account.";
        }
        linearLayoutScreen.addView(skin5.text(str2, 12.5f, -7497309), this.skin.below(8.0f));
        if (!snapshotCompute.linked) {
            linearLayoutScreen.addView(this.skin.secondary("New local ID", new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.newLocalId();
                }
            }), this.skin.below(10.0f));
        }
        linearLayoutScreen.addView(this.skin.row("Language", snapshotCompute.language.isEmpty() ? "Keep in-game language" : SteamLanguages.name(snapshotCompute.language), null, new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda12
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$render$3(snapshotCompute);
            }
        }), this.skin.below(12.0f));
        StringBuilder sb = new StringBuilder();
        sb.append(snapshotCompute.country);
        if ("custom".equals(snapshotCompute.countrySource)) {
            str3 = "";
        } else if ("steam".equals(snapshotCompute.countrySource)) {
            str3 = " (automatic: Steam account)";
        } else {
            str3 = "device".equals(snapshotCompute.countrySource) ? " (automatic: device region)" : " (automatic)";
        }
        sb.append(str3);
        linearLayoutScreen.addView(this.skin.row("Country", sb.toString(), null, new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$render$4(snapshotCompute);
            }
        }));
        linearLayoutScreen.addView(this.skin.section("Avatar"), this.skin.below(28.0f));
        final ToggleButton toggleButton = this.skin.toggle(snapshotCompute.avatarEnabled);
        toggleButton.setContentDescription("Enable account avatar");
        toggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda14
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                this.f$0.lambda$render$5(compoundButton, z2);
            }
        });
        linearLayoutScreen.addView(this.skin.row("Enable account avatar", "Show your avatar to other players and on the scoreboard.", toggleButton, new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda15
            @Override // java.lang.Runnable
            public final void run() {
                ProfileActivity.lambda$render$6(toggleButton);
            }
        }));
        if ("custom".equals(snapshotCompute.avatarSource)) {
            str4 = "Your picture.";
        } else if ("steam".equals(snapshotCompute.avatarSource)) {
            str4 = "Your Steam avatar.";
        } else if (snapshotCompute.linked) {
            str4 = snapshotCompute.steamFetched == 0 ? "Refresh from Steam to load your Steam avatar." : "Your Steam account has no avatar.";
        } else {
            str4 = "No avatar. Choose a picture from this device.";
        }
        LinearLayout linearLayoutAvatar = avatar("Your avatar", str4, snapshotCompute.avatarPath, "None");
        linearLayoutAvatar.addView(this.skin.secondary("Choose image…", new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$render$7();
            }
        }), this.skin.below(8.0f));
        if ("custom".equals(snapshotCompute.avatarSource)) {
            linearLayoutAvatar.addView(this.skin.secondary(snapshotCompute.linked ? "Use Steam avatar" : "Remove", new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda17
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$render$8();
                }
            }), this.skin.below(8.0f));
        }
        linearLayoutScreen.addView((View) linearLayoutAvatar.getParent(), this.skin.below(16.0f));
        String str7 = snapshotCompute.defaultAvatarPath;
        LinearLayout linearLayoutAvatar2 = avatar("Default avatar (for others)", str7 == null ? "Built-in." : "Your picture.", str7, "Built-in");
        linearLayoutAvatar2.addView(this.skin.secondary("Choose image…", new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$render$9();
            }
        }), this.skin.below(8.0f));
        if (snapshotCompute.defaultAvatarPath != null) {
            linearLayoutAvatar2.addView(this.skin.secondary("Use built-in", new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$render$10();
                }
            }), this.skin.below(8.0f));
        }
        linearLayoutScreen.addView((View) linearLayoutAvatar2.getParent(), this.skin.below(20.0f));
        linearLayoutScreen.addView(this.skin.text("The default avatar is shown for players whose own avatar isn't available: bots, and players on servers you host or on your LAN.", 12.5f, -7497309), this.skin.below(8.0f));
        this.scroll.post(new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$render$11(scrollY);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$render$0() {
        refreshFromSteam(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$render$1() {
        startActivity(new Intent(this, (Class<?>) SteamDownloadActivity.class).putExtra("franchise", getIntent().getStringExtra("franchise")));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$render$5(CompoundButton compoundButton, boolean z) {
        PlayerProfile.prefs(this).edit().putBoolean("avatar_enabled", z).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$render$6(ToggleButton toggleButton) {
        toggleButton.setChecked(!toggleButton.isChecked());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$render$7() {
        pick(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$render$8() {
        remove(PlayerProfile.customAvatar(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$render$9() {
        pick(2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$render$10() {
        remove(PlayerProfile.defaultAvatar(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$render$11(int i) {
        this.scroll.scrollTo(0, i);
    }

    private LinearLayout avatar(String str, String str2, String str3, String str4) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(48);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackground(new ColorDrawable(this.skin.SURFACE));
        Bitmap bitmapDecodeFile = str3 == null ? null : BitmapFactory.decodeFile(str3);
        if (bitmapDecodeFile != null) {
            ImageView imageView = new ImageView(this);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setImageBitmap(bitmapDecodeFile);
            imageView.setContentDescription(str);
            frameLayout.addView(imageView, new FrameLayout.LayoutParams(-1, -1));
        } else {
            TextView textViewLabel = this.skin.label(str4, -10787217);
            textViewLabel.setGravity(17);
            frameLayout.addView(textViewLabel, new FrameLayout.LayoutParams(-1, -1));
        }
        linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(this.skin.dp(96.0f), this.skin.dp(96.0f)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(this.skin.text(str, 15.0f, -1643795));
        TextView textViewText = this.skin.text(str2, 12.5f, -7497309);
        textViewText.setPadding(0, this.skin.dp(2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = this.skin.dp(16.0f);
        linearLayout.addView(linearLayout2, layoutParams);
        return linearLayout2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: show, reason: merged with bridge method [inline-methods] */
    public void lambda$onActivityResult$21(String str, boolean z) {
        this.message = str;
        this.messageError = z;
        if (isDestroyed()) {
            return;
        }
        render();
    }

    private View inset(View view) {
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setPadding(this.skin.dp(24.0f), this.skin.dp(8.0f), this.skin.dp(24.0f), 0);
        frameLayout.addView(view);
        return frameLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: editName, reason: merged with bridge method [inline-methods] */
    public void lambda$render$2(PlayerProfile.Snapshot snapshot) {
        String str;
        final SharedPreferences sharedPreferences = getSharedPreferences("settings", 0);
        Skin skin = this.skin;
        String str2 = snapshot.steamName;
        if (str2 == null) {
            str2 = "unnamed";
        }
        final EditText editTextInput = skin.input(str2, 524289);
        editTextInput.setContentDescription("Player name");
        editTextInput.setText(sharedPreferences.getString("gmod_player_name", snapshot.name));
        editTextInput.setSelectAllOnFocus(true);
        if (snapshot.linked) {
            if (snapshot.steamName != null) {
                str = "Your Steam name is “" + snapshot.steamName + "”. Save a different name to use it in Garry's Mod instead.";
            } else {
                str = "Refresh from Steam to use your Steam name, or set a name here.";
            }
        } else {
            str = "The name other players see in multiplayer.";
        }
        AlertDialog.Builder negativeButton = new AlertDialog.Builder(this).setTitle("Name").setMessage(str).setView(inset(editTextInput)).setPositiveButton("Save", (DialogInterface.OnClickListener) null).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null);
        if (snapshot.linked) {
            negativeButton.setNeutralButton("Use Steam name", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    this.f$0.lambda$editName$12(sharedPreferences, dialogInterface, i);
                }
            });
        } else {
            negativeButton.setNeutralButton("Use default", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    this.f$0.lambda$editName$13(sharedPreferences, dialogInterface, i);
                }
            });
        }
        final AlertDialog alertDialogCreate = negativeButton.create();
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                this.f$0.lambda$editName$15(alertDialogCreate, sharedPreferences, editTextInput, dialogInterface);
            }
        });
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$editName$12(SharedPreferences sharedPreferences, DialogInterface dialogInterface, int i) {
        sharedPreferences.edit().remove("gmod_player_name").apply();
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$editName$13(SharedPreferences sharedPreferences, DialogInterface dialogInterface, int i) {
        sharedPreferences.edit().putString("gmod_player_name", "unnamed").apply();
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$editName$15(final AlertDialog alertDialog, final SharedPreferences sharedPreferences, final EditText editText, DialogInterface dialogInterface) {
        alertDialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda24
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$editName$14(sharedPreferences, editText, alertDialog, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$editName$14(SharedPreferences sharedPreferences, EditText editText, AlertDialog alertDialog, View view) {
        try {
            sharedPreferences.edit().putString("gmod_player_name", PlayerName.validate(editText.getText().toString())).apply();
            alertDialog.dismiss();
            render();
        } catch (IllegalArgumentException e) {
            editText.setError(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: editCountry, reason: merged with bridge method [inline-methods] */
    public void lambda$render$4(PlayerProfile.Snapshot snapshot) {
        final SharedPreferences sharedPreferencesPrefs = PlayerProfile.prefs(this);
        final EditText editTextInput = this.skin.input(snapshot.country, 528385);
        editTextInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2), new InputFilter.AllCaps()});
        editTextInput.setContentDescription("Country code");
        editTextInput.setText(sharedPreferencesPrefs.getString("country", ""));
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setTitle("Country").setMessage("Two-letter country code, such as US, DE or BR. Automatic uses your Steam account's country, else this device's region.").setView(inset(editTextInput)).setPositiveButton("Save", (DialogInterface.OnClickListener) null).setNeutralButton("Automatic", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda18
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$editCountry$16(sharedPreferencesPrefs, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).create();
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda19
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                this.f$0.lambda$editCountry$18(alertDialogCreate, editTextInput, sharedPreferencesPrefs, dialogInterface);
            }
        });
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$editCountry$16(SharedPreferences sharedPreferences, DialogInterface dialogInterface, int i) {
        sharedPreferences.edit().remove("country").apply();
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$editCountry$18(final AlertDialog alertDialog, final EditText editText, final SharedPreferences sharedPreferences, DialogInterface dialogInterface) {
        alertDialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda25
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$editCountry$17(editText, sharedPreferences, alertDialog, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$editCountry$17(EditText editText, SharedPreferences sharedPreferences, AlertDialog alertDialog, View view) {
        try {
            String strTrim = editText.getText().toString().trim();
            if (strTrim.isEmpty()) {
                sharedPreferences.edit().remove("country").apply();
            } else {
                sharedPreferences.edit().putString("country", PlayerProfile.country(strTrim)).apply();
            }
            alertDialog.dismiss();
            render();
        } catch (IllegalArgumentException e) {
            editText.setError(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: chooseLanguage, reason: merged with bridge method [inline-methods] */
    public void lambda$render$3(PlayerProfile.Snapshot snapshot) {
        final String[] strArrGmodKeys = SteamLanguages.gmodKeys();
        final String[] strArr = new String[strArrGmodKeys.length + 1];
        int i = 0;
        strArr[0] = "Keep in-game language";
        while (i < strArrGmodKeys.length) {
            int i2 = i + 1;
            strArr[i2] = SteamLanguages.name(strArrGmodKeys[i]);
            i = i2;
        }
        new AlertDialog.Builder(this).setTitle("Language").setSingleChoiceItems(strArr, Arrays.asList(strArrGmodKeys).indexOf(snapshot.language) + 1, new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda23
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                this.f$0.lambda$chooseLanguage$19(strArrGmodKeys, strArr, dialogInterface, i3);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$chooseLanguage$19(String[] strArr, String[] strArr2, DialogInterface dialogInterface, int i) {
        String str;
        PlayerProfile.prefs(this).edit().putString("language", i == 0 ? "" : strArr[i - 1]).apply();
        dialogInterface.dismiss();
        if (i == 0) {
            str = "Garry's Mod keeps the language set in its own menu.";
        } else {
            str = "Garry's Mod starts in " + strArr2[i] + " next time. You can still change it in the game's menu.";
        }
        lambda$onActivityResult$21(str, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void newLocalId() {
        new AlertDialog.Builder(this).setTitle("Get a new local ID?").setMessage("Addons that save data per player (money, ranks, props, saved progress) will see you as a new player on your own games and servers. Your old local ID can't be restored.").setPositiveButton("New ID", new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda21
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$newLocalId$20(dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$newLocalId$20(DialogInterface dialogInterface, int i) {
        PlayerProfile.localSteamId(this, true);
        lambda$onActivityResult$21("New local ID made. It applies the next time the game starts.", false);
    }

    private void pick(int i) {
        try {
            startActivityForResult(new Intent("android.intent.action.OPEN_DOCUMENT").addCategory("android.intent.category.OPENABLE").setType("image/*"), i);
        } catch (ActivityNotFoundException | SecurityException unused) {
            lambda$onActivityResult$21("No picture picker is available on this device.", true);
        }
    }

    private void remove(File file) {
        try {
            Files.deleteIfExists(file.toPath());
            lambda$onActivityResult$21(null, false);
        } catch (IOException unused) {
            lambda$onActivityResult$21("Could not remove the picture.", true);
        }
    }

    @Override // android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if ((i == 1 || i == 2) && i2 == -1 && intent != null && intent.getData() != null) {
            final Uri data = intent.getData();
            final File fileCustomAvatar = i == 1 ? PlayerProfile.customAvatar(this) : PlayerProfile.defaultAvatar(this);
            this.message = "Saving picture…";
            this.messageError = false;
            this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onActivityResult$22(data, fileCustomAvatar);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$22(Uri uri, File file) {
        final String message = "Could not read that picture.";
        final boolean z = true;
        try {
            PlayerProfile.savePng(PlayerProfile.squareAvatar(decodePicked(uri)), file);
            message = "Picture saved. It applies the next time the game starts.";
            z = false;
        } catch (IOException e) {
            if (e.getMessage() != null) {
                message = e.getMessage();
            }
        } catch (OutOfMemoryError | RuntimeException unused) {
        }
        this.ui.post(new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onActivityResult$21(message, z);
            }
        });
    }

    private Bitmap decodePicked(Uri uri) throws IOException {
        int i;
        ContentResolver contentResolver = getContentResolver();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        InputStream inputStreamOpenInputStream = contentResolver.openInputStream(uri);
        try {
            BitmapFactory.decodeStream(inputStreamOpenInputStream, null, options);
            if (inputStreamOpenInputStream != null) {
                inputStreamOpenInputStream.close();
            }
            int i2 = options.outWidth;
            if (i2 <= 0 || (i = options.outHeight) <= 0) {
                throw new IOException("That file is not a picture this device can read.");
            }
            int iMin = Math.min(i2, i);
            int iMax = Math.max(options.outWidth, options.outHeight);
            int i3 = 1;
            while (true) {
                int i4 = i3 * 2;
                if (iMin / i4 < 184 && iMax / i3 <= 4096) {
                    break;
                }
                i3 = i4;
            }
            BitmapFactory.Options options2 = new BitmapFactory.Options();
            options2.inSampleSize = i3;
            options2.inPreferredConfig = Bitmap.Config.ARGB_8888;
            InputStream inputStreamOpenInputStream2 = contentResolver.openInputStream(uri);
            try {
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpenInputStream2, null, options2);
                if (inputStreamOpenInputStream2 != null) {
                    inputStreamOpenInputStream2.close();
                }
                if (bitmapDecodeStream == null) {
                    throw new IOException("That file is not a picture this device can read.");
                }
                int i5 = 0;
                try {
                    InputStream inputStreamOpenInputStream3 = contentResolver.openInputStream(uri);
                    if (inputStreamOpenInputStream3 != null) {
                        try {
                            int attributeInt = new ExifInterface(inputStreamOpenInputStream3).getAttributeInt("Orientation", 1);
                            if (attributeInt == 6) {
                                i5 = 90;
                            } else if (attributeInt == 3) {
                                i5 = 180;
                            } else if (attributeInt == 8) {
                                i5 = 270;
                            }
                        } catch (Throwable th) {
                            try {
                                inputStreamOpenInputStream3.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                            throw th;
                        }
                    }
                    if (inputStreamOpenInputStream3 != null) {
                        inputStreamOpenInputStream3.close();
                    }
                } catch (IOException | RuntimeException unused) {
                }
                if (i5 == 0) {
                    return bitmapDecodeStream;
                }
                Matrix matrix = new Matrix();
                matrix.postRotate(i5);
                return Bitmap.createBitmap(bitmapDecodeStream, 0, 0, bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight(), matrix, true);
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
        } catch (Throwable th5) {
            if (inputStreamOpenInputStream != null) {
                try {
                    inputStreamOpenInputStream.close();
                } catch (Throwable th6) {
                    th5.addSuppressed(th6);
                }
            }
            throw th5;
        }
    }

    private void refreshFromSteam(final boolean z) {
        if (this.refreshing || SteamProfileSync.running()) {
            return;
        }
        this.refreshing = true;
        lambda$onActivityResult$21("Updating from Steam…", false);
        final Context applicationContext = getApplicationContext();
        this.worker.execute(new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda20
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$refreshFromSteam$24(applicationContext, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$refreshFromSteam$24(Context context, boolean z) {
        final String string;
        final boolean z2;
        try {
            SteamProfileSync.refresh(context);
            string = !z ? "Updated from Steam." : null;
            z2 = false;
        } catch (Exception e) {
            StringBuilder sb = new StringBuilder();
            sb.append((!(e instanceof IOException) || e.getMessage() == null) ? "Could not reach Steam." : e.getMessage());
            sb.append(" Your saved profile is unchanged.");
            string = sb.toString();
            z2 = true;
        }
        this.ui.post(new Runnable() { // from class: com.gmodvr.flat.ProfileActivity$$ExternalSyntheticLambda22
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$refreshFromSteam$23(string, z2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$refreshFromSteam$23(String str, boolean z) {
        this.refreshing = false;
        lambda$onActivityResult$21(str, z);
    }
}
