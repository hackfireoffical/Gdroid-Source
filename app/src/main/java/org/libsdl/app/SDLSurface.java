package org.libsdl.app;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;

/* JADX INFO: compiled from: SDLActivity.java */
/* JADX INFO: loaded from: classes3.dex */
class SDLSurface extends SurfaceView implements SurfaceHolder.Callback, View.OnKeyListener, View.OnTouchListener, SensorEventListener {
    protected Display mDisplay;
    protected float mHeight;
    public boolean mIsSurfaceReady;
    protected SensorManager mSensorManager;
    protected float mWidth;

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    private float viewWidth() {
        return getWidth() > 0 ? getWidth() : this.mWidth;
    }

    private float viewHeight() {
        return getHeight() > 0 ? getHeight() : this.mHeight;
    }

    public SDLSurface(Context context) {
        super(context);
        getHolder().addCallback(this);
        setFocusable(true);
        setFocusableInTouchMode(true);
        requestFocus();
        setOnKeyListener(this);
        setOnTouchListener(this);
        this.mDisplay = ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
        this.mSensorManager = (SensorManager) context.getSystemService("sensor");
        setOnGenericMotionListener(SDLActivity.getMotionListener());
        this.mWidth = 1.0f;
        this.mHeight = 1.0f;
        this.mIsSurfaceReady = false;
    }

    public void handlePause() {
        enableSensor(1, false);
    }

    public void handleResume() {
        setFocusable(true);
        setFocusableInTouchMode(true);
        requestFocus();
        setOnKeyListener(this);
        setOnTouchListener(this);
        enableSensor(1, true);
    }

    public Surface getNativeSurface() {
        return getHolder().getSurface();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        Log.v("SDL", "surfaceCreated()");
        SDLActivity.onNativeSurfaceCreated();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        Log.v("SDL", "surfaceDestroyed()");
        SDLActivity.mNextNativeState = SDLActivity.NativeState.PAUSED;
        SDLActivity.handleNativeState();
        this.mIsSurfaceReady = false;
        SDLActivity.onNativeSurfaceDestroyed();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
        int width;
        int height;
        Log.v("SDL", "surfaceChanged()");
        if (SDLActivity.mSingleton == null) {
            return;
        }
        synchronized (SDLActivity.getContext()) {
            SDLActivity.getContext().notifyAll();
        }
        boolean zIsInMultiWindowMode = SDLActivity.mSingleton.isInMultiWindowMode();
        int requestedOrientation = SDLActivity.mSingleton.getRequestedOrientation();
        if (SurfaceSizePolicy.isTransient(requestedOrientation, i2, i3, zIsInMultiWindowMode)) {
            Log.v("SDL", "Skip .. Surface is not ready: transient " + i2 + "x" + i3 + ", keeping " + ((int) this.mWidth) + "x" + ((int) this.mHeight));
            this.mIsSurfaceReady = false;
            return;
        }
        this.mWidth = i2;
        this.mHeight = i3;
        try {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            this.mDisplay.getRealMetrics(displayMetrics);
            width = displayMetrics.widthPixels;
            height = displayMetrics.heightPixels;
            if (SurfaceSizePolicy.isTransient(requestedOrientation, width, height, zIsInMultiWindowMode)) {
                width = getWidth();
                height = getHeight();
            }
            if (SurfaceSizePolicy.isTransient(requestedOrientation, width, height, zIsInMultiWindowMode)) {
                width = i2;
                height = i3;
            }
        } catch (Exception unused) {
        }
        Log.v("SDL", "Window size: " + i2 + "x" + i3);
        Log.v("SDL", "Device size: " + width + "x" + height);
        SDLActivity.nativeSetScreenResolution(i2, i3, width, height, this.mDisplay.getRefreshRate());
        SDLActivity.onNativeResize();
        SDLActivity.onNativeSurfaceChanged();
        this.mIsSurfaceReady = true;
        SDLActivity.mNextNativeState = SDLActivity.NativeState.RESUMED;
        SDLActivity.handleNativeState();
    }

    @Override // android.view.View.OnKeyListener
    public boolean onKey(View view, int i, KeyEvent keyEvent) {
        InputDevice device;
        int deviceId = keyEvent.getDeviceId();
        int source = keyEvent.getSource();
        if (source == 0 && (device = InputDevice.getDevice(deviceId)) != null) {
            source = device.getSources();
        }
        if (SDLControllerManager.isDeviceSDLJoystick(deviceId)) {
            if (keyEvent.getAction() == 0) {
                if (SDLControllerManager.onNativePadDown(deviceId, i) == 0) {
                    return true;
                }
            } else if (keyEvent.getAction() == 1 && SDLControllerManager.onNativePadUp(deviceId, i) == 0) {
                return true;
            }
        }
        if ((source & 257) != 0) {
            if (keyEvent.getAction() == 0) {
                if (SDLActivity.isTextInputEvent(keyEvent)) {
                    SDLInputConnection.nativeCommitText(String.valueOf((char) keyEvent.getUnicodeChar()), 1);
                }
                SDLActivity.onNativeKeyDown(i);
                return true;
            }
            if (keyEvent.getAction() == 1) {
                SDLActivity.onNativeKeyUp(i);
                return true;
            }
        }
        if ((source & 8194) == 0) {
            return false;
        }
        if (i != 4 && i != 125) {
            return false;
        }
        int action = keyEvent.getAction();
        return action == 0 || action == 1;
    }

    /* JADX WARN: Code duplicated, block: B:38:0x0099  */
    /* JADX WARN: Code duplicated, block: B:41:0x00bd  */
    /* JADX WARN: Code duplicated, block: B:42:0x00bf  */
    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        int iIntValue;
        float pressure;
        float f;
        int deviceId = motionEvent.getDeviceId();
        int pointerCount = motionEvent.getPointerCount();
        int actionMasked = motionEvent.getActionMasked();
        if (deviceId < 0) {
            deviceId--;
        }
        int actionIndex = 0;
        if (motionEvent.getSource() == 8194 || motionEvent.getSource() == 12290) {
            try {
                Object objInvoke = motionEvent.getClass().getMethod("getButtonState", new Class[0]).invoke(motionEvent, new Object[0]);
                iIntValue = objInvoke != null ? ((Integer) objInvoke).intValue() : 1;
            } catch (Exception unused) {
            }
            SDLGenericMotionListener_API12 motionListener = SDLActivity.getMotionListener();
            SDLActivity.dispatchMouse(iIntValue, actionMasked, motionListener.getEventX(motionEvent), motionListener.getEventY(motionEvent), motionListener.inRelativeMode());
        } else if (actionMasked == 0 || actionMasked == 1) {
            if (actionIndex == -1) {
                actionIndex = motionEvent.getActionIndex();
            }
            int pointerId = motionEvent.getPointerId(actionIndex);
            float x = motionEvent.getX(actionIndex) / viewWidth();
            float y = motionEvent.getY(actionIndex) / viewHeight();
            pressure = motionEvent.getPressure(actionIndex);
            if (pressure > 1.0f) {
                f = 1.0f;
            } else {
                f = pressure;
            }
            SDLActivity.onNativeTouch(deviceId, pointerId, actionMasked, x, y, f);
        } else if (actionMasked == 2) {
            for (int i = 0; i < pointerCount; i++) {
                int pointerId2 = motionEvent.getPointerId(i);
                float x2 = motionEvent.getX(i) / viewWidth();
                float y2 = motionEvent.getY(i) / viewHeight();
                float pressure2 = motionEvent.getPressure(i);
                SDLActivity.onNativeTouch(deviceId, pointerId2, actionMasked, x2, y2, pressure2 > 1.0f ? 1.0f : pressure2);
            }
        } else if (actionMasked == 3) {
            for (int i2 = 0; i2 < pointerCount; i2++) {
                int pointerId3 = motionEvent.getPointerId(i2);
                float x3 = motionEvent.getX(i2) / viewWidth();
                float y3 = motionEvent.getY(i2) / viewHeight();
                float pressure3 = motionEvent.getPressure(i2);
                SDLActivity.onNativeTouch(deviceId, pointerId3, 1, x3, y3, pressure3 > 1.0f ? 1.0f : pressure3);
            }
        } else if (actionMasked == 5 || actionMasked == 6) {
            actionIndex = -1;
            if (actionIndex == -1) {
                actionIndex = motionEvent.getActionIndex();
            }
            int pointerId4 = motionEvent.getPointerId(actionIndex);
            float x4 = motionEvent.getX(actionIndex) / viewWidth();
            float y4 = motionEvent.getY(actionIndex) / viewHeight();
            pressure = motionEvent.getPressure(actionIndex);
            if (pressure > 1.0f) {
                f = 1.0f;
            } else {
                f = pressure;
            }
            SDLActivity.onNativeTouch(deviceId, pointerId4, actionMasked, x4, y4, f);
        }
        return true;
    }

    public void enableSensor(int i, boolean z) {
        if (z) {
            SensorManager sensorManager = this.mSensorManager;
            sensorManager.registerListener(this, sensorManager.getDefaultSensor(i), 1, (Handler) null);
        } else {
            SensorManager sensorManager2 = this.mSensorManager;
            sensorManager2.unregisterListener(this, sensorManager2.getDefaultSensor(i));
        }
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent sensorEvent) {
        float f;
        float f2;
        int i = 1;
        if (sensorEvent.sensor.getType() == 1) {
            int rotation = this.mDisplay.getRotation();
            if (rotation == 1) {
                float[] fArr = sensorEvent.values;
                float f3 = -fArr[1];
                f = fArr[0];
                f2 = f3;
            } else if (rotation == 2) {
                float[] fArr2 = sensorEvent.values;
                f2 = -fArr2[0];
                f = -fArr2[1];
                i = 4;
            } else if (rotation == 3) {
                float[] fArr3 = sensorEvent.values;
                float f4 = fArr3[1];
                f = -fArr3[0];
                f2 = f4;
                i = 2;
            } else {
                float[] fArr4 = sensorEvent.values;
                f2 = fArr4[0];
                f = fArr4[1];
                i = 3;
            }
            if (i != SDLActivity.mCurrentOrientation) {
                SDLActivity.mCurrentOrientation = i;
                SDLActivity.onNativeOrientationChanged(i);
            }
            SDLActivity.onNativeAccel((-f2) / 9.80665f, f / 9.80665f, sensorEvent.values[2] / 9.80665f);
        }
    }

    @Override // android.view.View
    public boolean onCapturedPointerEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 2 || actionMasked == 7) {
            SDLActivity.dispatchMouse(0, actionMasked, motionEvent.getX(0), motionEvent.getY(0), true);
            return true;
        }
        if (actionMasked == 8) {
            SDLActivity.dispatchMouse(0, actionMasked, motionEvent.getAxisValue(10, 0), motionEvent.getAxisValue(9, 0), false);
            return true;
        }
        if (actionMasked != 11 && actionMasked != 12) {
            return false;
        }
        SDLActivity.dispatchMouse(motionEvent.getButtonState(), actionMasked == 11 ? 0 : 1, motionEvent.getX(0), motionEvent.getY(0), true);
        return true;
    }
}
