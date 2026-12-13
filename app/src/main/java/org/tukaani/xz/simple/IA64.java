package org.tukaani.xz.simple;

import in.dragonbra.javasteam.types.SteamID;

/* JADX INFO: loaded from: classes3.dex */
public final class IA64 implements SimpleFilter {
    private static final int[] BRANCH_TABLE = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 6, 6, 0, 0, 7, 7, 4, 4, 0, 0, 4, 4, 0, 0};
    private final boolean isEncoder;
    private int pos;

    public IA64(boolean z, int i) {
        this.isEncoder = z;
        this.pos = i;
    }

    @Override // org.tukaani.xz.simple.SimpleFilter
    public int code(byte[] bArr, int i, int i2) {
        int i3;
        char c;
        int i4;
        char c2 = 16;
        int i5 = (i + i2) - 16;
        int i6 = i;
        while (i6 <= i5) {
            int i7 = BRANCH_TABLE[bArr[i6] & 31];
            int i8 = 5;
            int i9 = 0;
            while (i9 < 3) {
                if (((i7 >>> i9) & 1) == 0) {
                    c = c2;
                    i3 = i6;
                } else {
                    int i10 = i8 >>> 3;
                    int i11 = i8 & 7;
                    long j = 0;
                    int i12 = 0;
                    while (i12 < 6) {
                        j |= (((long) bArr[(i6 + i10) + i12]) & 255) << (i12 * 8);
                        i12++;
                        i6 = i6;
                    }
                    i3 = i6;
                    long j2 = j >>> i11;
                    if (((j2 >>> 37) & 15) == 5 && ((j2 >>> 9) & 7) == 0) {
                        int i13 = (((((int) (j2 >>> 36)) & 1) << 20) | ((int) ((j2 >>> 13) & SteamID.ACCOUNT_INSTANCE_MASK))) << 4;
                        if (this.isEncoder) {
                            i4 = i13 + ((this.pos + i3) - i);
                        } else {
                            i4 = i13 - ((this.pos + i3) - i);
                        }
                        long j3 = i4 >>> 4;
                        c = 16;
                        long j4 = ((((j2 & (-77309403137L)) | ((j3 & SteamID.ACCOUNT_INSTANCE_MASK) << 13)) | ((j3 & 1048576) << 16)) << i11) | (((long) ((1 << i11) - 1)) & j);
                        for (int i14 = 0; i14 < 6; i14++) {
                            bArr[i3 + i10 + i14] = (byte) (j4 >>> (i14 * 8));
                        }
                    } else {
                        c = 16;
                    }
                }
                i9++;
                i8 += 41;
                c2 = c;
                i6 = i3;
            }
            i6 += 16;
        }
        int i15 = i6 - i;
        this.pos += i15;
        return i15;
    }
}
