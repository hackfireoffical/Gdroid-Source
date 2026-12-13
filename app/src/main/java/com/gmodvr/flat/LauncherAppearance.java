package com.gmodvr.flat;

import android.content.SharedPreferences;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
final class LauncherAppearance {
    private static final String ACCENT_KEY = "launcher_accent";
    private static final String PALETTE_KEY = "launcher_palette";
    final Accent accent;
    final Palette palette;

    public enum Palette {
        CHARCOAL("charcoal", "Charcoal", R.style.Palette_Charcoal),
        MIDNIGHT("midnight", "Midnight", R.style.Palette_Midnight),
        FOREST("forest", "Forest", R.style.Palette_Forest),
        PLUM("plum", "Plum", R.style.Palette_Plum),
        OLED("oled", "OLED black", R.style.Palette_Oled);

        final String id;
        final String label;
        final int style;

        Palette(String str, String str2, int i) {
            this.id = str;
            this.label = str2;
            this.style = i;
        }
    }

    public enum Accent {
        GAME("game", "Game default", 0),
        BLUE("blue", "Blue", R.style.Accent_GarrysMod),
        CYAN("cyan", "Cyan", R.style.Accent_Portal),
        ORANGE("orange", "Orange", R.style.Accent_HalfLife),
        MINT("mint", "Mint", R.style.Accent_Mint),
        VIOLET("violet", "Violet", R.style.Accent_Violet),
        ROSE("rose", "Rose", R.style.Accent_Rose);

        final String id;
        final String label;
        final int style;

        Accent(String str, String str2, int i) {
            this.id = str;
            this.label = str2;
            this.style = i;
        }
    }

    private LauncherAppearance(Palette palette, Accent accent) {
        this.palette = palette;
        this.accent = accent;
    }

    public static LauncherAppearance read(SharedPreferences sharedPreferences) {
        Palette palette = Palette.CHARCOAL;
        Accent accent = Accent.GAME;
        String string = sharedPreferences.getString(PALETTE_KEY, "");
        String string2 = sharedPreferences.getString(ACCENT_KEY, "");
        for (Palette palette2 : Palette.values()) {
            if (palette2.id.equals(string)) {
                palette = palette2;
            }
        }
        for (Accent accent2 : Accent.values()) {
            if (accent2.id.equals(string2)) {
                accent = accent2;
            }
        }
        return new LauncherAppearance(palette, accent);
    }

    public static final class Editor {
        private final Spinner accent;
        private final Spinner palette;
        private final FrameLayout preview;
        private final Skin skin;
        final LinearLayout view;

        /* JADX INFO: Access modifiers changed from: private */
        public static /* synthetic */ void lambda$refreshPreview$2() {
        }

        public Editor(Skin skin, SharedPreferences sharedPreferences) {
            this.skin = skin;
            LauncherAppearance launcherAppearance = LauncherAppearance.read(sharedPreferences);
            LinearLayout linearLayout = new LinearLayout(skin.activity);
            this.view = linearLayout;
            linearLayout.setOrientation(1);
            final LinearLayout linearLayout2 = new LinearLayout(skin.activity);
            linearLayout2.setOrientation(1);
            linearLayout2.setVisibility(8);
            final TextView textViewTag = skin.tag("Show", -7497309);
            linearLayout.addView(skin.row("Launcher appearance", "Palette and accent color", textViewTag, new Runnable() { // from class: com.gmodvr.flat.LauncherAppearance$Editor$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    LauncherAppearance.Editor.lambda$new$0(linearLayout2, textViewTag);
                }
            }));
            linearLayout.addView(linearLayout2);
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            for (Palette palette : Palette.values()) {
                arrayList.add(palette.label);
            }
            for (Accent accent : Accent.values()) {
                arrayList2.add(accent.label);
            }
            linearLayout2.addView(skin.label("Palette", -7497309), skin.below(12.0f));
            Spinner spinner = skin.spinner(arrayList);
            this.palette = spinner;
            spinner.setContentDescription("Launcher palette");
            spinner.setSelection(launcherAppearance.palette.ordinal());
            linearLayout2.addView(spinner, skin.below(4.0f));
            linearLayout2.addView(skin.label("Accent color", -7497309), skin.below(12.0f));
            Spinner spinner2 = skin.spinner(arrayList2);
            this.accent = spinner2;
            spinner2.setContentDescription("Launcher accent color");
            spinner2.setSelection(launcherAppearance.accent.ordinal());
            linearLayout2.addView(spinner2, skin.below(4.0f));
            linearLayout2.addView(skin.label("Live preview", -7497309), skin.below(16.0f));
            FrameLayout frameLayout = new FrameLayout(skin.activity);
            this.preview = frameLayout;
            frameLayout.setImportantForAccessibility(4);
            linearLayout2.addView(frameLayout, skin.below(4.0f));
            linearLayout2.addView(skin.link("Reset appearance", new Runnable() { // from class: com.gmodvr.flat.LauncherAppearance$Editor$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$new$1();
                }
            }), skin.below(8.0f));
            AdapterView.OnItemSelectedListener onItemSelectedListener = new AdapterView.OnItemSelectedListener() { // from class: com.gmodvr.flat.LauncherAppearance.Editor.1
                @Override // android.widget.AdapterView.OnItemSelectedListener
                public void onNothingSelected(AdapterView<?> adapterView) {
                }

                @Override // android.widget.AdapterView.OnItemSelectedListener
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
                    Editor.this.refreshPreview();
                }
            };
            spinner.setOnItemSelectedListener(onItemSelectedListener);
            spinner2.setOnItemSelectedListener(onItemSelectedListener);
            refreshPreview();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static /* synthetic */ void lambda$new$0(LinearLayout linearLayout, TextView textView) {
            boolean z = linearLayout.getVisibility() != 0;
            linearLayout.setVisibility(z ? 0 : 8);
            textView.setText(z ? "Hide" : "Show");
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$new$1() {
            this.palette.setSelection(Palette.CHARCOAL.ordinal());
            this.accent.setSelection(Accent.GAME.ordinal());
            refreshPreview();
        }

        private LauncherAppearance selection() {
            return new LauncherAppearance(Palette.values()[this.palette.getSelectedItemPosition()], Accent.values()[this.accent.getSelectedItemPosition()]);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void refreshPreview() {
            Skin skinPreview = this.skin.preview(selection());
            LinearLayout linearLayout = new LinearLayout(this.skin.activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(this.skin.dp(14.0f), this.skin.dp(14.0f), this.skin.dp(14.0f), this.skin.dp(14.0f));
            linearLayout.setBackgroundColor(skinPreview.BG);
            linearLayout.addView(skinPreview.heading(this.skin.activity.getString(R.string.app_name), 22.0f));
            LinearLayout linearLayoutPanel = skinPreview.panel(skinPreview.accent);
            linearLayoutPanel.addView(skinPreview.label("Ready to play", skinPreview.accent));
            linearLayoutPanel.addView(skinPreview.text("Your launcher, your colors.", 13.0f, -1643795), skinPreview.below(4.0f));
            linearLayout.addView(linearLayoutPanel, skinPreview.below(10.0f));
            Button buttonPrimary = skinPreview.primary("Play", new Runnable() { // from class: com.gmodvr.flat.LauncherAppearance$Editor$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    LauncherAppearance.Editor.lambda$refreshPreview$2();
                }
            });
            buttonPrimary.setClickable(false);
            buttonPrimary.setFocusable(false);
            linearLayout.addView(buttonPrimary, skinPreview.below(10.0f));
            this.preview.removeAllViews();
            this.preview.addView(linearLayout);
        }

        public void save(SharedPreferences.Editor editor) {
            LauncherAppearance launcherAppearanceSelection = selection();
            editor.putString(LauncherAppearance.PALETTE_KEY, launcherAppearanceSelection.palette.id).putString(LauncherAppearance.ACCENT_KEY, launcherAppearanceSelection.accent.id);
        }
    }
}
