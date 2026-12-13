package com.gmodvr.flat;

/* JADX INFO: loaded from: classes.dex */
final class WindowBuffer {
    private WindowBuffer() {
    }

    public static int[] fixedSize(int i, int i2, int i3, int i4) {
        if (i <= 0 || i2 <= 0 || i3 <= 0 || i4 <= 0) {
            return null;
        }
        int iMax = Math.max(i, i2);
        int iMin = Math.min(i, i2);
        int iMax2 = Math.max(i3, i4);
        int iMin2 = Math.min(i3, i4);
        if (iMax < iMax2 || iMin < iMin2) {
            return new int[]{iMax, iMin};
        }
        return null;
    }
}
