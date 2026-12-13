package org.libsdl.app;

import android.os.Build;
import android.view.MotionEvent;
import android.view.View;

/* JADX INFO: compiled from: SDLControllerManager.java */
/* JADX INFO: loaded from: classes3.dex */
class SDLGenericMotionListener_API26 extends SDLGenericMotionListener_API24 {
    private final PointerCapturePolicy mCapture = new PointerCapturePolicy(new PointerCapturePolicy.Capture() { // from class: org.libsdl.app.SDLGenericMotionListener_API26$$ExternalSyntheticLambda0
        @Override // org.libsdl.app.PointerCapturePolicy.Capture
        public final void setEnabled(boolean z) {
            SDLGenericMotionListener_API26.lambda$new$0(z);
        }
    });
    private volatile boolean mRelativeModeEnabled;

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$new$0(boolean z) {
        if (z) {
            SDLActivity.getContentView().requestPointerCapture();
        } else {
            SDLActivity.getContentView().releasePointerCapture();
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:13:0x0025, code lost:
    
        if (r8 != 16777232) goto L26;
     */
    @Override // org.libsdl.app.SDLGenericMotionListener_API24, org.libsdl.app.SDLGenericMotionListener_API12, android.view.View.OnGenericMotionListener
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean onGenericMotion(View view, MotionEvent motionEvent) {
        int source = motionEvent.getSource();
        if (source != 513 && source != 1025) {
            if (source == 8194 || source == 12290) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 7) {
                    SDLActivity.dispatchMouse(0, actionMasked, motionEvent.getX(0), motionEvent.getY(0), false);
                    return true;
                }
                if (actionMasked == 8) {
                    SDLActivity.dispatchMouse(0, actionMasked, motionEvent.getAxisValue(10, 0), motionEvent.getAxisValue(9, 0), false);
                    return true;
                }
            } else if (source == 131076) {
                int actionMasked2 = motionEvent.getActionMasked();
                if (actionMasked2 == 7) {
                    SDLActivity.dispatchMouse(0, actionMasked2, motionEvent.getX(0), motionEvent.getY(0), true);
                    return true;
                }
                if (actionMasked2 == 8) {
                    SDLActivity.dispatchMouse(0, actionMasked2, motionEvent.getAxisValue(10, 0), motionEvent.getAxisValue(9, 0), false);
                    return true;
                }
            }
            return false;
        }
        return SDLControllerManager.handleJoystickMotionEvent(motionEvent);
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API24, org.libsdl.app.SDLGenericMotionListener_API12
    public boolean supportsRelativeMouse() {
        return !SDLActivity.isDeXMode() || Build.VERSION.SDK_INT >= 27;
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API24, org.libsdl.app.SDLGenericMotionListener_API12
    public boolean inRelativeMode() {
        return this.mRelativeModeEnabled;
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API24, org.libsdl.app.SDLGenericMotionListener_API12
    public boolean setRelativeMouseEnabled(boolean z) {
        if (SDLActivity.isDeXMode() && Build.VERSION.SDK_INT < 27) {
            return false;
        }
        this.mRelativeModeEnabled = z;
        SDLActivity.mSingleton.runOnUiThread(new Runnable() { // from class: org.libsdl.app.SDLGenericMotionListener_API26$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setRelativeMouseEnabled$1();
            }
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setRelativeMouseEnabled$1() {
        this.mCapture.request(this.mRelativeModeEnabled);
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API12
    public void reclaimRelativeMouseModeIfNeeded() {
        if (!this.mRelativeModeEnabled || SDLActivity.isDeXMode()) {
            return;
        }
        this.mCapture.request(true);
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API12
    public void onKeyDown(int i, int i2) {
        this.mCapture.keyDown(i, i2);
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API12
    public void onKeyUp(int i, int i2) {
        this.mCapture.keyUp(i, i2);
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API12
    public void onWindowFocusChanged(boolean z) {
        this.mCapture.focusChanged(z);
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API24, org.libsdl.app.SDLGenericMotionListener_API12
    public float getEventX(MotionEvent motionEvent) {
        return motionEvent.getX(0);
    }

    @Override // org.libsdl.app.SDLGenericMotionListener_API24, org.libsdl.app.SDLGenericMotionListener_API12
    public float getEventY(MotionEvent motionEvent) {
        return motionEvent.getY(0);
    }
}
