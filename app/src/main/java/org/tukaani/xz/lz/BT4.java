package org.tukaani.xz.lz;

import org.tukaani.xz.ArrayCache;

/* JADX INFO: loaded from: classes3.dex */
final class BT4 extends LZEncoder {
    private int cyclicPos;
    private final int cyclicSize;
    private final int depthLimit;
    private final Hash234 hash;
    private int lzPos;
    private final Matches matches;
    private final int[] tree;

    public static int getMemoryUsage(int i) {
        return Hash234.getMemoryUsage(i) + (i / 128) + 10;
    }

    public BT4(int i, int i2, int i3, int i4, int i5, int i6, ArrayCache arrayCache) {
        super(i, i2, i3, i4, i5, arrayCache);
        this.cyclicPos = -1;
        int i7 = i + 1;
        this.cyclicSize = i7;
        this.lzPos = i7;
        this.hash = new Hash234(i, arrayCache);
        this.tree = arrayCache.getIntArray(i7 * 2, false);
        this.matches = new Matches(i4 - 1);
        this.depthLimit = i6 <= 0 ? (i4 / 2) + 16 : i6;
    }

    @Override // org.tukaani.xz.lz.LZEncoder
    public void putArraysToCache(ArrayCache arrayCache) {
        arrayCache.putArray(this.tree);
        this.hash.putArraysToCache(arrayCache);
        super.putArraysToCache(arrayCache);
    }

    private int movePos() {
        int iMovePos = movePos(this.niceLen, 4);
        if (iMovePos != 0) {
            int i = this.lzPos + 1;
            this.lzPos = i;
            if (i == Integer.MAX_VALUE) {
                int i2 = Integer.MAX_VALUE - this.cyclicSize;
                this.hash.normalize(i2);
                LZEncoder.normalize(this.tree, this.cyclicSize * 2, i2);
                this.lzPos -= i2;
            }
            int i3 = this.cyclicPos + 1;
            this.cyclicPos = i3;
            if (i3 == this.cyclicSize) {
                this.cyclicPos = 0;
            }
        }
        return iMovePos;
    }

    /* JADX WARN: Code duplicated, block: B:15:0x0063  */
    @Override // org.tukaani.xz.lz.LZEncoder
    public Matches getMatches() {
        int len;
        int i;
        int i2 = 0;
        this.matches.count = 0;
        int i3 = this.matchLenMax;
        int i4 = this.niceLen;
        int iMovePos = movePos();
        if (iMovePos < i3) {
            if (iMovePos == 0) {
                return this.matches;
            }
            i3 = iMovePos;
            if (i4 > iMovePos) {
                i4 = i3;
            }
        }
        this.hash.calcHashes(this.buf, this.readPos);
        int hash2Pos = this.lzPos - this.hash.getHash2Pos();
        int hash3Pos = this.lzPos - this.hash.getHash3Pos();
        int hash4Pos = this.hash.getHash4Pos();
        this.hash.updateTables(this.lzPos);
        int i5 = this.cyclicSize;
        if (hash2Pos < i5) {
            byte[] bArr = this.buf;
            int i6 = this.readPos;
            if (bArr[i6 - hash2Pos] == bArr[i6]) {
                Matches matches = this.matches;
                len = 2;
                matches.len[0] = 2;
                matches.dist[0] = hash2Pos - 1;
                matches.count = 1;
            } else {
                len = 0;
            }
        } else {
            len = 0;
        }
        if (hash2Pos != hash3Pos && hash3Pos < i5) {
            byte[] bArr2 = this.buf;
            int i7 = this.readPos;
            if (bArr2[i7 - hash3Pos] == bArr2[i7]) {
                Matches matches2 = this.matches;
                int[] iArr = matches2.dist;
                int i8 = matches2.count;
                matches2.count = i8 + 1;
                iArr[i8] = hash3Pos - 1;
                hash2Pos = hash3Pos;
                len = 3;
            }
        }
        if (this.matches.count > 0) {
            len = MatchLength.getLen(this.buf, this.readPos, hash2Pos, len, i3);
            Matches matches3 = this.matches;
            matches3.len[matches3.count - 1] = len;
            if (len >= i4) {
                skip(i4, hash4Pos);
                return this.matches;
            }
        }
        int i9 = len >= 3 ? len : 3;
        int i10 = this.depthLimit;
        int i11 = this.cyclicPos;
        int i12 = (i11 << 1) + 1;
        int i13 = i11 << 1;
        int i14 = 0;
        int i15 = 0;
        while (true) {
            int i16 = this.lzPos - hash4Pos;
            int i17 = i10 - 1;
            if (i10 == 0 || i16 >= (i = this.cyclicSize)) {
                break;
            }
            int i18 = this.cyclicPos;
            int i19 = i18 - i16;
            if (i16 <= i18) {
                i = i2;
            }
            int i20 = (i19 + i) << 1;
            int iMin = Math.min(i14, i15);
            byte[] bArr3 = this.buf;
            int i21 = this.readPos;
            int i22 = i14;
            if (bArr3[(i21 + iMin) - i16] == bArr3[i21 + iMin] && (iMin = MatchLength.getLen(bArr3, i21, i16, iMin + 1, i3)) > i9) {
                Matches matches4 = this.matches;
                int[] iArr2 = matches4.len;
                int i23 = matches4.count;
                iArr2[i23] = iMin;
                matches4.dist[i23] = i16 - 1;
                matches4.count = i23 + 1;
                if (iMin >= i4) {
                    int[] iArr3 = this.tree;
                    iArr3[i13] = iArr3[i20];
                    iArr3[i12] = iArr3[i20 + 1];
                    return matches4;
                }
                i9 = iMin;
            }
            byte[] bArr4 = this.buf;
            int i24 = this.readPos;
            if ((bArr4[(i24 + iMin) - i16] & 255) < (bArr4[i24 + iMin] & 255)) {
                int[] iArr4 = this.tree;
                iArr4[i13] = hash4Pos;
                int i25 = i20 + 1;
                hash4Pos = iArr4[i25];
                i13 = i25;
                i15 = iMin;
                i14 = i22;
            } else {
                int[] iArr5 = this.tree;
                iArr5[i12] = hash4Pos;
                hash4Pos = iArr5[i20];
                i12 = i20;
                i14 = iMin;
            }
            i10 = i17;
            i2 = 0;
        }
        int[] iArr6 = this.tree;
        iArr6[i12] = 0;
        iArr6[i13] = 0;
        return this.matches;
    }

    private void skip(int i, int i2) {
        int i3;
        int i4 = this.depthLimit;
        int i5 = this.cyclicPos;
        int i6 = (i5 << 1) + 1;
        int i7 = i5 << 1;
        int i8 = 0;
        int i9 = 0;
        while (true) {
            int i10 = this.lzPos - i2;
            int i11 = i4 - 1;
            if (i4 == 0 || i10 >= (i3 = this.cyclicSize)) {
                break;
            }
            int i12 = this.cyclicPos;
            int i13 = i12 - i10;
            if (i10 <= i12) {
                i3 = 0;
            }
            int i14 = (i13 + i3) << 1;
            int iMin = Math.min(i8, i9);
            byte[] bArr = this.buf;
            int i15 = this.readPos;
            if (bArr[(i15 + iMin) - i10] == bArr[i15 + iMin] && (iMin = MatchLength.getLen(bArr, i15, i10, iMin + 1, i)) == i) {
                int[] iArr = this.tree;
                iArr[i7] = iArr[i14];
                iArr[i6] = iArr[i14 + 1];
                return;
            }
            byte[] bArr2 = this.buf;
            int i16 = this.readPos;
            if ((bArr2[(i16 + iMin) - i10] & 255) < (bArr2[i16 + iMin] & 255)) {
                int[] iArr2 = this.tree;
                iArr2[i7] = i2;
                int i17 = i14 + 1;
                i2 = iArr2[i17];
                i7 = i17;
                i9 = iMin;
            } else {
                int[] iArr3 = this.tree;
                iArr3[i6] = i2;
                i2 = iArr3[i14];
                i6 = i14;
                i8 = iMin;
            }
            i4 = i11;
        }
        int[] iArr4 = this.tree;
        iArr4[i6] = 0;
        iArr4[i7] = 0;
    }

    @Override // org.tukaani.xz.lz.LZEncoder
    public void skip(int i) {
        while (true) {
            int i2 = i - 1;
            if (i <= 0) {
                return;
            }
            int i3 = this.niceLen;
            int iMovePos = movePos();
            if (iMovePos >= i3) {
                this.hash.calcHashes(this.buf, this.readPos);
                int hash4Pos = this.hash.getHash4Pos();
                this.hash.updateTables(this.lzPos);
                skip(i3, hash4Pos);
            } else if (iMovePos != 0) {
                i3 = iMovePos;
                this.hash.calcHashes(this.buf, this.readPos);
                int hash4Pos2 = this.hash.getHash4Pos();
                this.hash.updateTables(this.lzPos);
                skip(i3, hash4Pos2);
            }
            i = i2;
        }
    }
}
