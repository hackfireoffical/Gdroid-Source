package org.bouncycastle.pqc.crypto.bike;

import in.dragonbra.javasteam.types.SteamID;
import org.bouncycastle.crypto.Xof;
import org.bouncycastle.util.Pack;

/* JADX INFO: loaded from: classes3.dex */
class BIKEUtils {
    public static int CHECK_BIT(byte[] bArr, int i) {
        return (bArr[i / 8] >>> (i % 8)) & 1;
    }

    public static void SET_BIT(byte[] bArr, int i) {
        int i2 = i / 8;
        bArr[i2] = (byte) (((long) bArr[i2]) | (1 << (i % 8)));
    }

    public static void fromBitArrayToByteArray(byte[] bArr, byte[] bArr2, int i, int i2) {
        long j = i2;
        int i3 = 0;
        int i4 = 0;
        while (i3 < j) {
            int i5 = i3 + 8;
            if (i5 >= i2) {
                int i6 = i + i3;
                int i7 = bArr2[i6];
                for (int i8 = (i2 - i3) - 1; i8 >= 1; i8--) {
                    i7 |= bArr2[i6 + i8] << i8;
                }
                bArr[i4] = (byte) i7;
            } else {
                int i9 = i3 + i;
                int i10 = bArr2[i9];
                for (int i11 = 7; i11 >= 1; i11--) {
                    i10 |= bArr2[i9 + i11] << i11;
                }
                bArr[i4] = (byte) i10;
            }
            i4++;
            i3 = i5;
        }
    }

    public static void generateRandomByteArray(byte[] bArr, int i, int i2, Xof xof) {
        byte[] bArr2 = new byte[4];
        for (int i3 = i2 - 1; i3 >= 0; i3--) {
            xof.doOutput(bArr2, 0, 4);
            int iLittleEndianToInt = ((int) (((((long) Pack.littleEndianToInt(bArr2, 0)) & SteamID.ACCOUNT_ID_MASK) * ((long) (i - i3))) >> 32)) + i3;
            if (CHECK_BIT(bArr, iLittleEndianToInt) != 0) {
                iLittleEndianToInt = i3;
            }
            SET_BIT(bArr, iLittleEndianToInt);
        }
    }

    public static int getHammingWeight(byte[] bArr) {
        int i = 0;
        for (byte b : bArr) {
            i += b;
        }
        return i;
    }
}
