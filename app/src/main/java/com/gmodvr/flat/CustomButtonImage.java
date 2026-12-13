package com.gmodvr.flat;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/* JADX INFO: loaded from: classes.dex */
final class CustomButtonImage {
    private static final int BYTES = 262144;
    private static final int MAX_ENCODED = 360448;
    static final int SIZE = 256;
    final String encoded;
    private final byte[] pixels;

    private CustomButtonImage(byte[] bArr, String str) {
        this.pixels = bArr;
        this.encoded = str;
    }

    public static CustomButtonImage fromArgb(int[] iArr) {
        if (iArr.length != 65536) {
            throw new IllegalArgumentException("Invalid button image dimensions.");
        }
        byte[] bArr = new byte[BYTES];
        for (int i = 0; i < iArr.length; i++) {
            int i2 = iArr[i];
            int i3 = i * 4;
            bArr[i3] = (byte) (i2 >>> 16);
            bArr[i3 + 1] = (byte) (i2 >>> 8);
            bArr[i3 + 2] = (byte) i2;
            bArr[i3 + 3] = (byte) (i2 >>> 24);
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            DeflaterOutputStream deflaterOutputStream = new DeflaterOutputStream(byteArrayOutputStream);
            try {
                deflaterOutputStream.write(bArr);
                deflaterOutputStream.close();
                return new CustomButtonImage(bArr, Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray()));
            } catch (Throwable th) {
                try {
                    deflaterOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static CustomButtonImage decode(String str) {
        int i;
        if (str == null || str.isEmpty() || str.length() > MAX_ENCODED) {
            throw new IllegalArgumentException("Invalid button image data.");
        }
        try {
            InflaterInputStream inflaterInputStream = new InflaterInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(str)));
            try {
                byte[] bArr = new byte[BYTES];
                int i2 = 0;
                while (i2 < BYTES && (i = inflaterInputStream.read(bArr, i2, BYTES - i2)) != -1) {
                    i2 += i;
                }
                if (i2 != BYTES || inflaterInputStream.read() != -1) {
                    throw new IllegalArgumentException("Invalid button image dimensions.");
                }
                CustomButtonImage customButtonImage = new CustomButtonImage(bArr, str);
                inflaterInputStream.close();
                return customButtonImage;
            } catch (Throwable th) {
                try {
                    inflaterInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid button image data.", e);
        }
    }

    public byte[] rgba() {
        return (byte[]) this.pixels.clone();
    }

    public int[] argb() {
        int[] iArr = new int[Enums.EProtoAppType.k_EAppTypeBeta_VALUE];
        for (int i = 0; i < 65536; i++) {
            byte[] bArr = this.pixels;
            int i2 = i * 4;
            iArr[i] = (bArr[i2 + 2] & 255) | ((bArr[i2 + 3] & 255) << 24) | ((bArr[i2] & 255) << 16) | ((bArr[i2 + 1] & 255) << 8);
        }
        return iArr;
    }
}
