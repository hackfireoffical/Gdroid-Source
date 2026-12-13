package com.gmodvr.flat;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.bouncycastle.crypto.hpke.HPKE;

/* JADX INFO: loaded from: classes.dex */
final class VtfPreview {
    final int height;
    final int[] pixels;
    final int width;

    private static int rgb565(int i) {
        int i2 = (i >> 11) & 31;
        int i3 = (i >> 5) & 63;
        int i4 = i & 31;
        return (i4 >> 2) | (((i2 >> 2) | (i2 << 3)) << 16) | (((i3 >> 4) | (i3 << 2)) << 8) | (i4 << 3);
    }

    private VtfPreview(int i, int i2) {
        this.width = i;
        this.height = i2;
        this.pixels = new int[i * i2];
    }

    public static VtfPreview decode(byte[] bArr) throws IOException {
        int iImageBytes;
        boolean z;
        int i;
        int i2;
        int i3;
        int i4;
        VtfPreview vtfPreview;
        int i5;
        byte[] bArr2 = bArr;
        if (bArr2.length >= 64 && bArr2[0] == 86) {
            int i6 = 1;
            if (bArr2[1] == 84 && bArr2[2] == 70 && bArr2[3] == 0) {
                ByteBuffer byteBufferOrder = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
                int i7 = byteBufferOrder.getInt(4);
                int i8 = 8;
                int i9 = byteBufferOrder.getInt(8);
                int i10 = byteBufferOrder.getInt(12);
                int i11 = byteBufferOrder.getShort(16) & HPKE.aead_EXPORT_ONLY;
                int i12 = byteBufferOrder.getShort(18) & HPKE.aead_EXPORT_ONLY;
                int i13 = byteBufferOrder.getShort(24) & HPKE.aead_EXPORT_ONLY;
                int i14 = byteBufferOrder.getInt(52);
                byte b = 255;
                int i15 = bArr2[56] & 255;
                char c = 7;
                if (i7 != 7 || i9 < 1 || i9 > 5 || i10 < 64 || i10 > bArr2.length || i11 < 1 || i12 < 1 || i11 > 1024 || i12 > 1024 || i13 != 1 || i15 < 1 || i15 > 11) {
                    throw new IOException("Unsupported VTF preview.");
                }
                if (i9 < 3 || i10 < 80) {
                    iImageBytes = i10;
                    z = false;
                } else {
                    int i16 = byteBufferOrder.getInt(68);
                    if (i16 < 0 || i16 > (i10 - 80) / 8) {
                        throw new IOException("Invalid VTF resources.");
                    }
                    iImageBytes = i10;
                    z = false;
                    for (int i17 = 0; i17 < i16; i17++) {
                        int i18 = i17 * 8;
                        if ((byteBufferOrder.getInt(i18 + 80) & 16777215) == 48) {
                            iImageBytes = byteBufferOrder.getInt(i18 + 84);
                            z = true;
                        }
                    }
                }
                if (!z) {
                    int i19 = bArr2[61] & 255;
                    int i20 = bArr2[62] & 255;
                    if (i19 > 0 && i20 > 0) {
                        iImageBytes += imageBytes(i19, i20, byteBufferOrder.getInt(57));
                    }
                }
                int iImageBytes2 = iImageBytes;
                for (int i21 = i15 - 1; i21 > 0; i21--) {
                    iImageBytes2 += imageBytes(Math.max(1, i11 >> i21), Math.max(1, i12 >> i21), i14);
                }
                int iImageBytes3 = imageBytes(i11, i12, i14);
                if (iImageBytes2 < i10 || iImageBytes2 > bArr2.length - iImageBytes3) {
                    throw new IOException("Truncated VTF preview.");
                }
                VtfPreview vtfPreview2 = new VtfPreview(i11, i12);
                if (i14 != 0 && i14 != 12) {
                    int i22 = 0;
                    while (i22 < i12) {
                        int i23 = 0;
                        while (i23 < i11) {
                            int[] iArr = new int[i8];
                            long j = 0;
                            if (i14 == 15) {
                                iArr[0] = bArr2[iImageBytes2] & b;
                                iArr[i6] = bArr2[iImageBytes2 + 1] & b;
                                int i24 = 0;
                                while (i24 < 6) {
                                    j |= ((long) (bArr2[(iImageBytes2 + 2) + i24] & b)) << (i24 * 8);
                                    i24++;
                                    iImageBytes2 = iImageBytes2;
                                    b = 255;
                                }
                                i = iImageBytes2;
                                char c2 = 0;
                                if (iArr[0] > iArr[i6]) {
                                    int i25 = i6;
                                    while (i25 <= 6) {
                                        int i26 = i25 + 1;
                                        iArr[i26] = (((7 - i25) * iArr[c2]) + (i25 * iArr[i6])) / 7;
                                        i25 = i26;
                                        c2 = 0;
                                    }
                                } else {
                                    int i27 = i6;
                                    while (i27 <= 4) {
                                        int i28 = i27 + 1;
                                        iArr[i28] = (((5 - i27) * iArr[0]) + (i27 * iArr[i6])) / 5;
                                        i27 = i28;
                                    }
                                    iArr[6] = 0;
                                    iArr[c] = 255;
                                }
                                i2 = i + 8;
                            } else {
                                i = iImageBytes2;
                                i2 = i;
                            }
                            int i29 = byteBufferOrder.getShort(i2) & HPKE.aead_EXPORT_ONLY;
                            int i30 = byteBufferOrder.getShort(i2 + 2) & HPKE.aead_EXPORT_ONLY;
                            int[] iArr2 = new int[4];
                            iArr2[0] = rgb565(i29);
                            int iRgb565 = rgb565(i30);
                            iArr2[i6] = iRgb565;
                            iArr2[2] = 0;
                            iArr2[3] = 0;
                            if (i29 > i30 || i14 == 15) {
                                iArr2[2] = mix(iArr2[0], iRgb565, 2, 1, 3);
                                iArr2[3] = mix(iArr2[0], iArr2[1], 1, 2, 3);
                            } else {
                                iArr2[2] = mix(iArr2[0], iRgb565, 1, 1, 2);
                            }
                            int i31 = byteBufferOrder.getInt(i2 + 4);
                            int i32 = 0;
                            while (true) {
                                if (i32 >= 4) {
                                    break;
                                }
                                int i33 = 0;
                                for (int i34 = 4; i33 < i34; i34 = 4) {
                                    int i35 = (i32 * 4) + i33;
                                    int i36 = (i31 >>> (i35 * 2)) & 3;
                                    if (i14 == 15) {
                                        i3 = i31;
                                        i4 = iArr[((int) (j >>> (i35 * 3))) & 7];
                                    } else {
                                        i3 = i31;
                                        i4 = (i29 > i30 || i36 != 3) ? 255 : 0;
                                    }
                                    if (i23 + i33 >= i11 || (i5 = i22 + i32) >= i12) {
                                        vtfPreview = vtfPreview2;
                                    } else {
                                        vtfPreview = vtfPreview2;
                                        vtfPreview.pixels[(i5 * i11) + i23 + i33] = (i4 << 24) | iArr2[i36];
                                    }
                                    i33++;
                                    i30 = i30;
                                    vtfPreview2 = vtfPreview;
                                    i31 = i3;
                                }
                                i32++;
                                vtfPreview2 = vtfPreview2;
                                i31 = i31;
                            }
                            VtfPreview vtfPreview3 = vtfPreview2;
                            iImageBytes2 = i + (i14 == 15 ? 16 : 8);
                            i23 += 4;
                            bArr2 = bArr;
                            vtfPreview2 = vtfPreview3;
                            b = 255;
                            i6 = 1;
                            i8 = 8;
                            c = 7;
                        }
                        i22 += 4;
                        bArr2 = bArr;
                        b = 255;
                        i6 = 1;
                        i8 = 8;
                        c = 7;
                    }
                    return vtfPreview2;
                }
                int i37 = 0;
                while (true) {
                    int[] iArr3 = vtfPreview2.pixels;
                    if (i37 >= iArr3.length) {
                        return vtfPreview2;
                    }
                    int i38 = (i37 * 4) + iImageBytes2;
                    iArr3[i37] = ((bArr[i38 + 3] & 255) << 24) | ((bArr[(i14 == 0 ? 0 : 2) + i38] & 255) << 16) | ((bArr[i38 + 1] & 255) << 8) | (bArr[(i14 == 0 ? 2 : 0) + i38] & 255);
                    i37++;
                }
            }
        }
        throw new IOException("Invalid VTF preview.");
    }

    private static int imageBytes(int i, int i2, int i3) throws IOException {
        if (i3 == 0 || i3 == 12) {
            return i * i2 * 4;
        }
        if (i3 == 13 || i3 == 15) {
            return ((i + 3) / 4) * ((i2 + 3) / 4) * (i3 == 15 ? 16 : 8);
        }
        throw new IOException("Unsupported VTF pixel format " + i3 + ".");
    }

    private static int mix(int i, int i2, int i3, int i4, int i5) {
        int[] iArr = {0, 8, 16};
        int i6 = 0;
        for (int i7 = 0; i7 < 3; i7++) {
            int i8 = iArr[i7];
            i6 |= (((((i >> i8) & 255) * i3) + (((i2 >> i8) & 255) * i4)) / i5) << i8;
        }
        return i6;
    }
}
