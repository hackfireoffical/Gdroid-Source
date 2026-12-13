package org.tukaani.xz.lzma;

import java.io.IOException;
import org.tukaani.xz.lz.LZDecoder;
import org.tukaani.xz.rangecoder.RangeDecoder;

/* JADX INFO: loaded from: classes3.dex */
public final class LZMADecoder extends LZMACoder {
    private final LiteralDecoder literalDecoder;
    private final LZDecoder lz;
    private final LengthDecoder matchLenDecoder;
    private final RangeDecoder rc;
    private final LengthDecoder repLenDecoder;

    public LZMADecoder(LZDecoder lZDecoder, RangeDecoder rangeDecoder, int i, int i2, int i3) {
        super(i3);
        this.matchLenDecoder = new LengthDecoder();
        this.repLenDecoder = new LengthDecoder();
        this.lz = lZDecoder;
        this.rc = rangeDecoder;
        this.literalDecoder = new LiteralDecoder(i, i2);
        reset();
    }

    @Override // org.tukaani.xz.lzma.LZMACoder
    public void reset() {
        super.reset();
        this.literalDecoder.reset();
        this.matchLenDecoder.reset();
        this.repLenDecoder.reset();
    }

    public boolean endMarkerDetected() {
        return this.reps[0] == -1;
    }

    public void decode() throws IOException {
        int iDecodeRepMatch;
        this.lz.repeatPending();
        while (this.lz.hasSpace()) {
            int pos = this.lz.getPos() & this.posMask;
            if (this.rc.decodeBit(this.isMatch[this.state.get()], pos) == 0) {
                this.literalDecoder.decode();
            } else {
                if (this.rc.decodeBit(this.isRep, this.state.get()) == 0) {
                    iDecodeRepMatch = decodeMatch(pos);
                } else {
                    iDecodeRepMatch = decodeRepMatch(pos);
                }
                this.lz.repeat(this.reps[0], iDecodeRepMatch);
            }
        }
        this.rc.normalize();
    }

    private int decodeMatch(int i) throws IOException {
        this.state.updateMatch();
        int[] iArr = this.reps;
        iArr[3] = iArr[2];
        iArr[2] = iArr[1];
        iArr[1] = iArr[0];
        int iDecode = this.matchLenDecoder.decode(i);
        int iDecodeBitTree = this.rc.decodeBitTree(this.distSlots[LZMACoder.getDistState(iDecode)]);
        if (iDecodeBitTree < 4) {
            this.reps[0] = iDecodeBitTree;
        } else {
            int i2 = iDecodeBitTree >> 1;
            int[] iArr2 = this.reps;
            int i3 = (2 | (iDecodeBitTree & 1)) << (i2 - 1);
            iArr2[0] = i3;
            if (iDecodeBitTree < 14) {
                iArr2[0] = this.rc.decodeReverseBitTree(this.distSpecial[iDecodeBitTree - 4]) | i3;
            } else {
                iArr2[0] = (this.rc.decodeDirectBits(i2 - 5) << 4) | i3;
                int[] iArr3 = this.reps;
                iArr3[0] = iArr3[0] | this.rc.decodeReverseBitTree(this.distAlign);
            }
        }
        return iDecode;
    }

    private int decodeRepMatch(int i) throws IOException {
        int i2;
        if (this.rc.decodeBit(this.isRep0, this.state.get()) == 0) {
            if (this.rc.decodeBit(this.isRep0Long[this.state.get()], i) == 0) {
                this.state.updateShortRep();
                return 1;
            }
        } else {
            if (this.rc.decodeBit(this.isRep1, this.state.get()) == 0) {
                i2 = this.reps[1];
            } else {
                if (this.rc.decodeBit(this.isRep2, this.state.get()) == 0) {
                    i2 = this.reps[2];
                } else {
                    int[] iArr = this.reps;
                    int i3 = iArr[3];
                    iArr[3] = iArr[2];
                    i2 = i3;
                }
                int[] iArr2 = this.reps;
                iArr2[2] = iArr2[1];
            }
            int[] iArr3 = this.reps;
            iArr3[1] = iArr3[0];
            iArr3[0] = i2;
        }
        this.state.updateLongRep();
        return this.repLenDecoder.decode(i);
    }

    public class LiteralDecoder extends LZMACoder.LiteralCoder {
        private final LiteralSubdecoder[] subdecoders;

        public LiteralDecoder(int i, int i2) {
            super(i, i2);
            this.subdecoders = new LiteralSubdecoder[1 << (i + i2)];
            int i3 = 0;
            while (true) {
                LiteralSubdecoder[] literalSubdecoderArr = this.subdecoders;
                if (i3 >= literalSubdecoderArr.length) {
                    return;
                }
                literalSubdecoderArr[i3] = new LiteralSubdecoder();
                i3++;
            }
        }

        public void reset() {
            int i = 0;
            while (true) {
                LiteralSubdecoder[] literalSubdecoderArr = this.subdecoders;
                if (i >= literalSubdecoderArr.length) {
                    return;
                }
                literalSubdecoderArr[i].reset();
                i++;
            }
        }

        public void decode() throws IOException {
            this.subdecoders[getSubcoderIndex(LZMADecoder.this.lz.getByte(0), LZMADecoder.this.lz.getPos())].decode();
        }

        public class LiteralSubdecoder extends LZMACoder.LiteralCoder.LiteralSubcoder {
            private LiteralSubdecoder() {
                super();
            }

            public void decode() throws IOException {
                int iDecodeBit = 1;
                if (LZMADecoder.this.state.isLiteral()) {
                    do {
                        iDecodeBit = LZMADecoder.this.rc.decodeBit(this.probs, iDecodeBit) | (iDecodeBit << 1);
                    } while (iDecodeBit < 256);
                } else {
                    int i = LZMADecoder.this.lz.getByte(LZMADecoder.this.reps[0]);
                    int i2 = 256;
                    int i3 = 1;
                    do {
                        i <<= 1;
                        int i4 = i & i2;
                        int iDecodeBit2 = LZMADecoder.this.rc.decodeBit(this.probs, i2 + i4 + i3);
                        i3 = (i3 << 1) | iDecodeBit2;
                        i2 &= (~i4) ^ (0 - iDecodeBit2);
                    } while (i3 < 256);
                    iDecodeBit = i3;
                }
                LZMADecoder.this.lz.putByte((byte) iDecodeBit);
                LZMADecoder.this.state.updateLiteral();
            }
        }
    }

    public class LengthDecoder extends LZMACoder.LengthCoder {
        private LengthDecoder() {
            super();
        }

        public int decode(int i) throws IOException {
            if (LZMADecoder.this.rc.decodeBit(this.choice, 0) == 0) {
                return LZMADecoder.this.rc.decodeBitTree(this.low[i]) + 2;
            }
            return LZMADecoder.this.rc.decodeBit(this.choice, 1) == 0 ? LZMADecoder.this.rc.decodeBitTree(this.mid[i]) + 10 : LZMADecoder.this.rc.decodeBitTree(this.high) + 18;
        }
    }
}
