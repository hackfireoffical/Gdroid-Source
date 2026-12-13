package org.libsdl.app;

import in.dragonbra.javasteam.types.SteamID;
import java.util.HashSet;
import java.util.Set;

/* JADX INFO: loaded from: classes3.dex */
final class PointerCapturePolicy {
    private boolean applied;
    private final Capture capture;
    private boolean requested;
    private final Set<Long> held = new HashSet();
    private boolean focused = true;

    public interface Capture {
        void setEnabled(boolean z);
    }

    private static long keyId(int i, int i2) {
        return (((long) i2) & SteamID.ACCOUNT_ID_MASK) | (((long) i) << 32);
    }

    public PointerCapturePolicy(Capture capture) {
        this.capture = capture;
    }

    public void request(boolean z) {
        this.requested = z;
        apply();
    }

    public void keyDown(int i, int i2) {
        this.held.add(Long.valueOf(keyId(i, i2)));
    }

    public void keyUp(int i, int i2) {
        this.held.remove(Long.valueOf(keyId(i, i2)));
        apply();
    }

    public void focusChanged(boolean z) {
        this.focused = z;
        if (!z) {
            this.held.clear();
            this.applied = false;
        } else {
            apply();
        }
    }

    private void apply() {
        boolean z;
        if (this.focused && this.held.isEmpty() && (z = this.requested) != this.applied) {
            this.applied = z;
            this.capture.setEnabled(z);
        }
    }
}
