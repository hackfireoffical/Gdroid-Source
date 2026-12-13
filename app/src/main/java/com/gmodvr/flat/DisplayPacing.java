package com.gmodvr.flat;

/* JADX INFO: loaded from: classes.dex */
final class DisplayPacing {
    static final boolean DEFAULT = true;
    static final String KEY = "display_pacing";

    private DisplayPacing() {
    }

    public static int choose(float[] fArr, int i) {
        int i2 = -1;
        if (fArr == null || fArr.length == 0 || i <= 0) {
            return -1;
        }
        int i3 = 0;
        for (int i4 = 0; i4 < fArr.length; i4++) {
            float f = fArr[i4];
            if (f > fArr[i3]) {
                i3 = i4;
            }
            float f2 = f / i;
            if (f2 >= 0.98f && Math.abs(f2 - Math.round(f2)) < Math.round(f2) * 0.02f && (i2 < 0 || f < fArr[i2])) {
                i2 = i4;
            }
        }
        return i2 >= 0 ? i2 : i3;
    }

    public static boolean pacesExactly(float f, int i) {
        if (i > 0) {
            float f2 = i;
            if (Math.abs(f - f2) < f2 * 0.02f) {
                return DEFAULT;
            }
        }
        return false;
    }

    public static int hintTargetFps(int i, float f) {
        if (f > 0.0f) {
            i = Math.min(i, Math.round(f));
        }
        return Math.max(10, i);
    }
}
