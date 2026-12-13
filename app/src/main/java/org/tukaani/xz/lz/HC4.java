package org.tukaani.xz.lz;

import org.tukaani.xz.ArrayCache;

/* JADX INFO: loaded from: classes3.dex */
final class HC4 extends LZEncoder {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final int[] chain;
    private int cyclicPos;
    private final int cyclicSize;
    private final int depthLimit;
    private final Hash234 hash;
    private int lzPos;
    private final Matches matches;

    public static int getMemoryUsage(int i) {
        return Hash234.getMemoryUsage(i) + (i / 256) + 10;
    }

    public HC4(int i, int i2, int i3, int i4, int i5, int i6, ArrayCache arrayCache) {
        super(i, i2, i3, i4, i5, arrayCache);
        this.cyclicPos = -1;
        this.hash = new Hash234(i, arrayCache);
        int i7 = i + 1;
        this.cyclicSize = i7;
        this.chain = arrayCache.getIntArray(i7, false);
        this.lzPos = i7;
        this.matches = new Matches(i4 - 1);
        this.depthLimit = i6 <= 0 ? (i4 / 4) + 4 : i6;
    }

    @Override // org.tukaani.xz.lz.LZEncoder
    public void putArraysToCache(ArrayCache arrayCache) {
        arrayCache.putArray(this.chain);
        this.hash.putArraysToCache(arrayCache);
        super.putArraysToCache(arrayCache);
    }

    private int movePos() {
        int iMovePos = movePos(4, 4);
        if (iMovePos != 0) {
            int i = this.lzPos + 1;
            this.lzPos = i;
            if (i == Integer.MAX_VALUE) {
                int i2 = Integer.MAX_VALUE - this.cyclicSize;
                this.hash.normalize(i2);
                LZEncoder.normalize(this.chain, this.cyclicSize, i2);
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

    /* JADX WARN: Code duplicated, block: B:15:0x0067  */
    @Override // org.tukaani.xz.lz.LZEncoder
    public Matches getMatches() {
        int len;
        int i;
        int len2;
        this.matches.count = 0;
        int i2 = this.matchLenMax;
        int i3 = this.niceLen;
        int iMovePos = movePos();
        if (iMovePos < i2) {
            if (iMovePos == 0) {
                return this.matches;
            }
            i2 = iMovePos;
            if (i3 > iMovePos) {
                i3 = i2;
            }
        }
        this.hash.calcHashes(this.buf, this.readPos);
        int hash2Pos = this.lzPos - this.hash.getHash2Pos();
        int hash3Pos = this.lzPos - this.hash.getHash3Pos();
        int hash4Pos = this.hash.getHash4Pos();
        this.hash.updateTables(this.lzPos);
        this.chain[this.cyclicPos] = hash4Pos;
        int i4 = this.cyclicSize;
        if (hash2Pos < i4) {
            byte[] bArr = this.buf;
            int i5 = this.readPos;
            if (bArr[i5 - hash2Pos] == bArr[i5]) {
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
        if (hash2Pos != hash3Pos && hash3Pos < i4) {
            byte[] bArr2 = this.buf;
            int i6 = this.readPos;
            if (bArr2[i6 - hash3Pos] == bArr2[i6]) {
                Matches matches2 = this.matches;
                int[] iArr = matches2.dist;
                int i7 = matches2.count;
                matches2.count = i7 + 1;
                iArr[i7] = hash3Pos - 1;
                hash2Pos = hash3Pos;
                len = 3;
            }
        }
        if (this.matches.count > 0) {
            len = MatchLength.getLen(this.buf, this.readPos, hash2Pos, len, i2);
            Matches matches3 = this.matches;
            matches3.len[matches3.count - 1] = len;
            if (len >= i3) {
                return matches3;
            }
        }
        int i8 = len >= 3 ? len : 3;
        int i9 = this.depthLimit;
        while (true) {
            int i10 = this.lzPos - hash4Pos;
            int i11 = i9 - 1;
            if (i9 == 0 || i10 >= (i = this.cyclicSize)) {
                break;
            }
            int[] iArr2 = this.chain;
            int i12 = this.cyclicPos;
            int i13 = i12 - i10;
            if (i10 <= i12) {
                i = 0;
            }
            int i14 = iArr2[i13 + i];
            byte[] bArr3 = this.buf;
            int i15 = this.readPos;
            if (bArr3[(i15 + i8) - i10] == bArr3[i15 + i8] && bArr3[i15 - i10] == bArr3[i15] && (len2 = MatchLength.getLen(bArr3, i15, i10, 1, i2)) > i8) {
                Matches matches4 = this.matches;
                int[] iArr3 = matches4.len;
                int i16 = matches4.count;
                iArr3[i16] = len2;
                matches4.dist[i16] = i10 - 1;
                matches4.count = i16 + 1;
                if (len2 >= i3) {
                    return matches4;
                }
                i8 = len2;
            }
            hash4Pos = i14;
            i9 = i11;
        }
        return this.matches;
    }

    @Override // org.tukaani.xz.lz.LZEncoder
    public void skip(int i) {
        while (true) {
            int i2 = i - 1;
            if (i <= 0) {
                return;
            }
            if (movePos() != 0) {
                this.hash.calcHashes(this.buf, this.readPos);
                this.chain[this.cyclicPos] = this.hash.getHash4Pos();
                this.hash.updateTables(this.lzPos);
            }
            i = i2;
        }
    }
}
