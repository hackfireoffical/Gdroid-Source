package org.libsdl.app;

import android.view.MotionEvent;
import android.view.View;

/* JADX INFO: compiled from: SDLControllerManager.java */
/* JADX INFO: loaded from: classes3.dex */
class SDLGenericMotionListener_API12 implements View.OnGenericMotionListener {
    public boolean inRelativeMode() {
        return false;
    }

    public void onKeyDown(int i, int i2) {
    }

    public void onKeyUp(int i, int i2) {
    }

    public void onWindowFocusChanged(boolean z) {
    }

    public void reclaimRelativeMouseModeIfNeeded() {
    }

    public boolean setRelativeMouseEnabled(boolean z) {
        return false;
    }

    public boolean supportsRelativeMouse() {
        return false;
    }

    /* JADX WARN: Code restructure failed: missing block: B:9:0x0014, code lost:
    
        if (r5 != 16777232) goto L15;
     */
    @Override // android.view.View.OnGenericMotionListener
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean onGenericMotion(View view, MotionEvent motionEvent) {
        int source = motionEvent.getSource();
        if (source != 513 && source != 1025) {
            if (source == 8194) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 7) {
                    SDLActivity.dispatchMouse(0, actionMasked, motionEvent.getX(0), motionEvent.getY(0), false);
                    return true;
                }
                if (actionMasked == 8) {
                    SDLActivity.dispatchMouse(0, actionMasked, motionEvent.getAxisValue(10, 0), motionEvent.getAxisValue(9, 0), false);
                    return true;
                }
            }
            return false;
        }
        return SDLControllerManager.handleJoystickMotionEvent(motionEvent);
    }

    public float getEventX(MotionEvent motionEvent) {
        return motionEvent.getX(0);
    }

    public float getEventY(MotionEvent motionEvent) {
        return motionEvent.getY(0);
    }
}
