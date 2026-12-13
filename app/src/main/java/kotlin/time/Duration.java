package kotlin.time;

import com.google.protobuf.DescriptorProtos;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt__StringsKt;
import org.tukaani.xz.common.Util;

/* JADX INFO: compiled from: Duration.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class Duration implements Comparable<Duration> {
    public final long rawValue;
    public static final Companion Companion = new Companion(null);
    public static final long ZERO = m8408constructorimpl(0);
    public static final long INFINITE = DurationKt.durationOfMillis(4611686018427387903L);
    public static final long NEG_INFINITE = DurationKt.durationOfMillis(-4611686018427387903L);

    /* JADX INFO: renamed from: equals-impl, reason: not valid java name */
    public static boolean m8409equalsimpl(long j, Object obj) {
        return (obj instanceof Duration) && j == ((Duration) obj).m8432unboximpl();
    }

    /* JADX INFO: renamed from: getValue-impl, reason: not valid java name */
    public static final long m8421getValueimpl(long j) {
        return j >> 1;
    }

    /* JADX INFO: renamed from: hashCode-impl, reason: not valid java name */
    public static int m8422hashCodeimpl(long j) {
        return Long.hashCode(j);
    }

    /* JADX INFO: renamed from: isInMillis-impl, reason: not valid java name */
    public static final boolean m8424isInMillisimpl(long j) {
        return (((int) j) & 1) == 1;
    }

    /* JADX INFO: renamed from: isInNanos-impl, reason: not valid java name */
    public static final boolean m8425isInNanosimpl(long j) {
        return (((int) j) & 1) == 0;
    }

    /* JADX INFO: renamed from: isNegative-impl, reason: not valid java name */
    public static final boolean m8427isNegativeimpl(long j) {
        return j < 0;
    }

    public boolean equals(Object obj) {
        return m8409equalsimpl(this.rawValue, obj);
    }

    public int hashCode() {
        return m8422hashCodeimpl(this.rawValue);
    }

    /* JADX INFO: renamed from: unbox-impl, reason: not valid java name */
    public final /* synthetic */ long m8432unboximpl() {
        return this.rawValue;
    }

    @Override // java.lang.Comparable
    public /* bridge */ /* synthetic */ int compareTo(Duration duration) {
        return m8431compareToLRDsOJo(duration.m8432unboximpl());
    }

    /* JADX INFO: renamed from: getStorageUnit-impl, reason: not valid java name */
    public static final DurationUnit m8420getStorageUnitimpl(long j) {
        return m8425isInNanosimpl(j) ? DurationUnit.NANOSECONDS : DurationUnit.MILLISECONDS;
    }

    /* JADX INFO: renamed from: constructor-impl, reason: not valid java name */
    public static long m8408constructorimpl(long j) {
        if (DurationJvmKt.getDurationAssertionsEnabled()) {
            if (m8425isInNanosimpl(j)) {
                long jM8421getValueimpl = m8421getValueimpl(j);
                if (-4611686018426999999L > jM8421getValueimpl || jM8421getValueimpl >= 4611686018427000000L) {
                    throw new AssertionError(m8421getValueimpl(j) + " ns is out of nanoseconds range");
                }
            } else {
                long jM8421getValueimpl2 = m8421getValueimpl(j);
                if (-4611686018427387903L > jM8421getValueimpl2 || jM8421getValueimpl2 >= 4611686018427387904L) {
                    throw new AssertionError(m8421getValueimpl(j) + " ms is out of milliseconds range");
                }
                long jM8421getValueimpl3 = m8421getValueimpl(j);
                if (-4611686018426L <= jM8421getValueimpl3 && jM8421getValueimpl3 < 4611686018427L) {
                    throw new AssertionError(m8421getValueimpl(j) + " ms is denormalized");
                }
            }
        }
        return j;
    }

    /* JADX INFO: compiled from: Duration.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }
    }

    /* JADX INFO: renamed from: unaryMinus-UwyO8pc, reason: not valid java name */
    public static final long m8430unaryMinusUwyO8pc(long j) {
        return DurationKt.durationOf(-m8421getValueimpl(j), ((int) j) & 1);
    }

    /* JADX INFO: renamed from: isInfinite-impl, reason: not valid java name */
    public static final boolean m8426isInfiniteimpl(long j) {
        return j == INFINITE || j == NEG_INFINITE;
    }

    /* JADX INFO: renamed from: isFinite-impl, reason: not valid java name */
    public static final boolean m8423isFiniteimpl(long j) {
        return !m8426isInfiniteimpl(j);
    }

    /* JADX INFO: renamed from: getAbsoluteValue-UwyO8pc, reason: not valid java name */
    public static final long m8410getAbsoluteValueUwyO8pc(long j) {
        return m8427isNegativeimpl(j) ? m8430unaryMinusUwyO8pc(j) : j;
    }

    /* JADX INFO: renamed from: compareTo-LRDsOJo, reason: not valid java name */
    public int m8431compareToLRDsOJo(long j) {
        return m8407compareToLRDsOJo(this.rawValue, j);
    }

    /* JADX INFO: renamed from: compareTo-LRDsOJo, reason: not valid java name */
    public static int m8407compareToLRDsOJo(long j, long j2) {
        long j3 = j ^ j2;
        if (j3 < 0 || (((int) j3) & 1) == 0) {
            return Intrinsics.compare(j, j2);
        }
        int i = (((int) j) & 1) - (((int) j2) & 1);
        return m8427isNegativeimpl(j) ? -i : i;
    }

    /* JADX INFO: renamed from: getHoursComponent-impl, reason: not valid java name */
    public static final int m8411getHoursComponentimpl(long j) {
        if (m8426isInfiniteimpl(j)) {
            return 0;
        }
        return (int) (m8413getInWholeHoursimpl(j) % ((long) 24));
    }

    /* JADX INFO: renamed from: getMinutesComponent-impl, reason: not valid java name */
    public static final int m8417getMinutesComponentimpl(long j) {
        if (m8426isInfiniteimpl(j)) {
            return 0;
        }
        return (int) (m8415getInWholeMinutesimpl(j) % ((long) 60));
    }

    /* JADX INFO: renamed from: getSecondsComponent-impl, reason: not valid java name */
    public static final int m8419getSecondsComponentimpl(long j) {
        if (m8426isInfiniteimpl(j)) {
            return 0;
        }
        return (int) (m8416getInWholeSecondsimpl(j) % ((long) 60));
    }

    /* JADX INFO: renamed from: getNanosecondsComponent-impl, reason: not valid java name */
    public static final int m8418getNanosecondsComponentimpl(long j) {
        long jM8421getValueimpl;
        if (m8426isInfiniteimpl(j)) {
            return 0;
        }
        if (m8424isInMillisimpl(j)) {
            jM8421getValueimpl = DurationKt.millisToNanos(m8421getValueimpl(j) % ((long) DescriptorProtos.Edition.EDITION_2023_VALUE));
        } else {
            jM8421getValueimpl = m8421getValueimpl(j) % ((long) 1000000000);
        }
        return (int) jM8421getValueimpl;
    }

    /* JADX INFO: renamed from: toLong-impl, reason: not valid java name */
    public static final long m8428toLongimpl(long j, DurationUnit unit) {
        Intrinsics.checkNotNullParameter(unit, "unit");
        if (j == INFINITE) {
            return Util.VLI_MAX;
        }
        if (j == NEG_INFINITE) {
            return Long.MIN_VALUE;
        }
        return DurationUnitKt__DurationUnitJvmKt.convertDurationUnit(m8421getValueimpl(j), m8420getStorageUnitimpl(j), unit);
    }

    /* JADX INFO: renamed from: getInWholeDays-impl, reason: not valid java name */
    public static final long m8412getInWholeDaysimpl(long j) {
        return m8428toLongimpl(j, DurationUnit.DAYS);
    }

    /* JADX INFO: renamed from: getInWholeHours-impl, reason: not valid java name */
    public static final long m8413getInWholeHoursimpl(long j) {
        return m8428toLongimpl(j, DurationUnit.HOURS);
    }

    /* JADX INFO: renamed from: getInWholeMinutes-impl, reason: not valid java name */
    public static final long m8415getInWholeMinutesimpl(long j) {
        return m8428toLongimpl(j, DurationUnit.MINUTES);
    }

    /* JADX INFO: renamed from: getInWholeSeconds-impl, reason: not valid java name */
    public static final long m8416getInWholeSecondsimpl(long j) {
        return m8428toLongimpl(j, DurationUnit.SECONDS);
    }

    /* JADX INFO: renamed from: getInWholeMilliseconds-impl, reason: not valid java name */
    public static final long m8414getInWholeMillisecondsimpl(long j) {
        return (m8424isInMillisimpl(j) && m8423isFiniteimpl(j)) ? m8421getValueimpl(j) : m8428toLongimpl(j, DurationUnit.MILLISECONDS);
    }

    public String toString() {
        return m8429toStringimpl(this.rawValue);
    }

    /* JADX INFO: renamed from: toString-impl, reason: not valid java name */
    public static String m8429toStringimpl(long j) {
        if (j == 0) {
            return "0s";
        }
        if (j == INFINITE) {
            return "Infinity";
        }
        if (j == NEG_INFINITE) {
            return "-Infinity";
        }
        boolean zM8427isNegativeimpl = m8427isNegativeimpl(j);
        StringBuilder sb = new StringBuilder();
        if (zM8427isNegativeimpl) {
            sb.append('-');
        }
        long jM8410getAbsoluteValueUwyO8pc = m8410getAbsoluteValueUwyO8pc(j);
        long jM8412getInWholeDaysimpl = m8412getInWholeDaysimpl(jM8410getAbsoluteValueUwyO8pc);
        int iM8411getHoursComponentimpl = m8411getHoursComponentimpl(jM8410getAbsoluteValueUwyO8pc);
        int iM8417getMinutesComponentimpl = m8417getMinutesComponentimpl(jM8410getAbsoluteValueUwyO8pc);
        int iM8419getSecondsComponentimpl = m8419getSecondsComponentimpl(jM8410getAbsoluteValueUwyO8pc);
        int iM8418getNanosecondsComponentimpl = m8418getNanosecondsComponentimpl(jM8410getAbsoluteValueUwyO8pc);
        int i = 0;
        boolean z = jM8412getInWholeDaysimpl != 0;
        boolean z2 = iM8411getHoursComponentimpl != 0;
        boolean z3 = iM8417getMinutesComponentimpl != 0;
        boolean z4 = (iM8419getSecondsComponentimpl == 0 && iM8418getNanosecondsComponentimpl == 0) ? false : true;
        if (z) {
            sb.append(jM8412getInWholeDaysimpl);
            sb.append('d');
            i = 1;
        }
        if (z2 || (z && (z3 || z4))) {
            int i2 = i + 1;
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(iM8411getHoursComponentimpl);
            sb.append('h');
            i = i2;
        }
        if (z3 || (z4 && (z2 || z))) {
            int i3 = i + 1;
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(iM8417getMinutesComponentimpl);
            sb.append('m');
            i = i3;
        }
        if (z4) {
            int i4 = i + 1;
            if (i > 0) {
                sb.append(' ');
            }
            if (iM8419getSecondsComponentimpl != 0 || z || z2 || z3) {
                m8406appendFractionalimpl(j, sb, iM8419getSecondsComponentimpl, iM8418getNanosecondsComponentimpl, 9, "s", false);
            } else if (iM8418getNanosecondsComponentimpl >= 1000000) {
                m8406appendFractionalimpl(j, sb, iM8418getNanosecondsComponentimpl / 1000000, iM8418getNanosecondsComponentimpl % 1000000, 6, "ms", false);
            } else if (iM8418getNanosecondsComponentimpl >= 1000) {
                m8406appendFractionalimpl(j, sb, iM8418getNanosecondsComponentimpl / DescriptorProtos.Edition.EDITION_2023_VALUE, iM8418getNanosecondsComponentimpl % DescriptorProtos.Edition.EDITION_2023_VALUE, 3, "us", false);
            } else {
                sb.append(iM8418getNanosecondsComponentimpl);
                sb.append("ns");
            }
            i = i4;
        }
        if (zM8427isNegativeimpl && i > 1) {
            sb.insert(1, '(').append(')');
        }
        return sb.toString();
    }

    /* JADX INFO: renamed from: appendFractional-impl, reason: not valid java name */
    public static final void m8406appendFractionalimpl(long j, StringBuilder sb, int i, int i2, int i3, String str, boolean z) {
        sb.append(i);
        if (i2 != 0) {
            sb.append('.');
            String strPadStart = StringsKt__StringsKt.padStart(String.valueOf(i2), i3, '0');
            int i4 = -1;
            int length = strPadStart.length() - 1;
            if (length >= 0) {
                while (true) {
                    int i5 = length - 1;
                    if (strPadStart.charAt(length) != '0') {
                        i4 = length;
                        break;
                    } else if (i5 < 0) {
                        break;
                    } else {
                        length = i5;
                    }
                }
            }
            int i6 = i4 + 1;
            if (!z && i6 < 3) {
                sb.append((CharSequence) strPadStart, 0, i6);
                Intrinsics.checkNotNullExpressionValue(sb, "append(...)");
            } else {
                sb.append((CharSequence) strPadStart, 0, ((i4 + 3) / 3) * 3);
                Intrinsics.checkNotNullExpressionValue(sb, "append(...)");
            }
        }
        sb.append(str);
    }
}
