package com.gmodvr.flat;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

/* JADX INFO: loaded from: classes.dex */
final class UpdatePrompt {
    private final Activity activity;
    private FrameLayout container;
    private String franchise;
    private UpdateManager.Phase shownPhase;
    private String shownTag;
    private Skin skin;

    public UpdatePrompt(Activity activity) {
        this.activity = activity;
    }

    public View view(Skin skin, String str) {
        this.skin = skin;
        this.franchise = str;
        FrameLayout frameLayout = new FrameLayout(this.activity);
        this.container = frameLayout;
        frameLayout.setClipToPadding(false);
        this.shownTag = null;
        this.shownPhase = null;
        refresh();
        return this.container;
    }

    public void refresh() {
        if (this.container == null) {
            return;
        }
        UpdateManager updateManager = UpdateManager.get(this.activity);
        UpdateManager.Snapshot snapshot = updateManager.snapshot();
        if (!updateManager.prompts()) {
            this.container.removeAllViews();
            this.shownTag = null;
            this.shownPhase = null;
            return;
        }
        if (snapshot.candidate.tag.equals(this.shownTag) && snapshot.phase == this.shownPhase) {
            return;
        }
        boolean z = this.shownTag == null;
        this.shownTag = snapshot.candidate.tag;
        this.shownPhase = snapshot.phase;
        this.container.removeAllViews();
        View viewCard = card(snapshot);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(Math.min(this.skin.dp(460.0f), this.activity.getResources().getDisplayMetrics().widthPixels - this.skin.dp(32.0f)), -2, 81);
        layoutParams.bottomMargin = this.skin.dp(16.0f);
        this.container.addView(viewCard, layoutParams);
        if (z) {
            viewCard.setAlpha(0.0f);
            viewCard.setTranslationY(this.skin.dp(24.0f));
            viewCard.animate().alpha(1.0f).translationY(0.0f).setDuration(220L).start();
        }
    }

    private View card(UpdateManager.Snapshot snapshot) {
        boolean z = snapshot.phase == UpdateManager.Phase.READY;
        Skin skin = this.skin;
        LinearLayout linearLayoutPanel = skin.panel(skin.accent);
        linearLayoutPanel.setElevation(this.skin.dp(12.0f));
        linearLayoutPanel.setClickable(true);
        linearLayoutPanel.setAccessibilityLiveRegion(1);
        linearLayoutPanel.addView(this.skin.label(this.activity.getString(R.string.updates_prompt_title), this.skin.accent));
        linearLayoutPanel.addView(this.skin.text(this.activity.getString(z ? R.string.updates_prompt_ready : R.string.updates_prompt_message, snapshot.candidate.tag, BuildConfig.VERSION_NAME), 14.0f, -1643795), this.skin.below(4.0f));
        LinearLayout linearLayout = new LinearLayout(this.activity);
        linearLayout.addView(this.skin.secondary(this.activity.getString(R.string.updates_prompt_later), new Runnable() { // from class: com.gmodvr.flat.UpdatePrompt$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$card$0();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = this.skin.dp(8.0f);
        linearLayout.addView(this.skin.secondary(this.activity.getString(z ? R.string.updates_prompt_install : R.string.updates_prompt_update), new Runnable() { // from class: com.gmodvr.flat.UpdatePrompt$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$card$1();
            }
        }), layoutParams);
        linearLayoutPanel.addView(linearLayout, this.skin.below(10.0f));
        return linearLayoutPanel;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$card$0() {
        UpdateManager.get(this.activity).later();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$card$1() {
        this.activity.startActivity(new Intent(this.activity, (Class<?>) UpdateSettingsActivity.class).putExtra("franchise", this.franchise).putExtra("start", true));
    }
}
