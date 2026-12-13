package okhttp3.internal;

import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt__StringsJVMKt;
import kotlin.text.StringsKt__StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import okhttp3.CacheControl;
import okhttp3.Headers;

/* JADX INFO: compiled from: -CacheControlCommon.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class _CacheControlCommonKt {
    public static final int commonClampToInt(long j) {
        if (j > 2147483647L) {
            return Integer.MAX_VALUE;
        }
        return (int) j;
    }

    public static final String commonToString(CacheControl cacheControl) {
        Intrinsics.checkNotNullParameter(cacheControl, "<this>");
        String headerValue$okhttp = cacheControl.getHeaderValue$okhttp();
        if (headerValue$okhttp != null) {
            return headerValue$okhttp;
        }
        StringBuilder sb = new StringBuilder();
        if (cacheControl.noCache()) {
            sb.append("no-cache, ");
        }
        if (cacheControl.noStore()) {
            sb.append("no-store, ");
        }
        if (cacheControl.maxAgeSeconds() != -1) {
            sb.append("max-age=");
            sb.append(cacheControl.maxAgeSeconds());
            sb.append(", ");
        }
        if (cacheControl.sMaxAgeSeconds() != -1) {
            sb.append("s-maxage=");
            sb.append(cacheControl.sMaxAgeSeconds());
            sb.append(", ");
        }
        if (cacheControl.isPrivate()) {
            sb.append("private, ");
        }
        if (cacheControl.isPublic()) {
            sb.append("public, ");
        }
        if (cacheControl.mustRevalidate()) {
            sb.append("must-revalidate, ");
        }
        if (cacheControl.maxStaleSeconds() != -1) {
            sb.append("max-stale=");
            sb.append(cacheControl.maxStaleSeconds());
            sb.append(", ");
        }
        if (cacheControl.minFreshSeconds() != -1) {
            sb.append("min-fresh=");
            sb.append(cacheControl.minFreshSeconds());
            sb.append(", ");
        }
        if (cacheControl.onlyIfCached()) {
            sb.append("only-if-cached, ");
        }
        if (cacheControl.noTransform()) {
            sb.append("no-transform, ");
        }
        if (cacheControl.immutable()) {
            sb.append("immutable, ");
        }
        if (sb.length() == 0) {
            return "";
        }
        Intrinsics.checkNotNullExpressionValue(sb.delete(sb.length() - 2, sb.length()), "delete(...)");
        String string = sb.toString();
        cacheControl.setHeaderValue$okhttp(string);
        return string;
    }

    public static final CacheControl commonForceNetwork(CacheControl.Companion companion) {
        Intrinsics.checkNotNullParameter(companion, "<this>");
        return new CacheControl.Builder().noCache().build();
    }

    public static final CacheControl commonForceCache(CacheControl.Companion companion) {
        Intrinsics.checkNotNullParameter(companion, "<this>");
        CacheControl.Builder builderOnlyIfCached = new CacheControl.Builder().onlyIfCached();
        Duration.Companion companion2 = Duration.Companion;
        return builderOnlyIfCached.m8470maxStaleLRDsOJo(DurationKt.toDuration(Integer.MAX_VALUE, DurationUnit.SECONDS)).build();
    }

    public static final CacheControl commonBuild(CacheControl.Builder builder) {
        Intrinsics.checkNotNullParameter(builder, "<this>");
        return new CacheControl(builder.getNoCache$okhttp(), builder.getNoStore$okhttp(), builder.getMaxAgeSeconds$okhttp(), -1, false, false, false, builder.getMaxStaleSeconds$okhttp(), builder.getMinFreshSeconds$okhttp(), builder.getOnlyIfCached$okhttp(), builder.getNoTransform$okhttp(), builder.getImmutable$okhttp(), null);
    }

    public static final CacheControl.Builder commonNoCache(CacheControl.Builder builder) {
        Intrinsics.checkNotNullParameter(builder, "<this>");
        builder.setNoCache$okhttp(true);
        return builder;
    }

    public static final CacheControl.Builder commonOnlyIfCached(CacheControl.Builder builder) {
        Intrinsics.checkNotNullParameter(builder, "<this>");
        builder.setOnlyIfCached$okhttp(true);
        return builder;
    }

    /* JADX WARN: Code duplicated, block: B:15:0x004f  */
    /* JADX WARN: Code duplicated, block: B:17:0x006c  */
    /* JADX WARN: Code duplicated, block: B:28:0x00c5  */
    /* JADX WARN: Code duplicated, block: B:32:0x00d4  */
    /* JADX WARN: Code duplicated, block: B:34:0x00dc  */
    /* JADX WARN: Code duplicated, block: B:36:0x00e4  */
    /* JADX WARN: Code duplicated, block: B:37:0x00e9  */
    /* JADX WARN: Code duplicated, block: B:39:0x00f1  */
    /* JADX WARN: Code duplicated, block: B:41:0x00fa  */
    /* JADX WARN: Code duplicated, block: B:43:0x0102  */
    /* JADX WARN: Code duplicated, block: B:44:0x0108  */
    /* JADX WARN: Code duplicated, block: B:46:0x0110  */
    /* JADX WARN: Code duplicated, block: B:47:0x0115  */
    /* JADX WARN: Code duplicated, block: B:49:0x011d  */
    /* JADX WARN: Code duplicated, block: B:50:0x0122  */
    /* JADX WARN: Code duplicated, block: B:52:0x012a  */
    /* JADX WARN: Code duplicated, block: B:53:0x012f  */
    /* JADX WARN: Code duplicated, block: B:55:0x0137  */
    /* JADX WARN: Code duplicated, block: B:56:0x013f  */
    /* JADX WARN: Code duplicated, block: B:58:0x0147  */
    /* JADX WARN: Code duplicated, block: B:59:0x014d  */
    /* JADX WARN: Code duplicated, block: B:61:0x0156  */
    /* JADX WARN: Code duplicated, block: B:62:0x015d  */
    /* JADX WARN: Code duplicated, block: B:64:0x0165  */
    /* JADX WARN: Code duplicated, block: B:65:0x016c  */
    /* JADX WARN: Code duplicated, block: B:67:0x0174  */
    public static final CacheControl commonParse(CacheControl.Companion companion, Headers headers) {
        int iIndexOfElement;
        int iIndexOfElement2;
        String string;
        int i;
        String string2;
        Headers headers2 = headers;
        Intrinsics.checkNotNullParameter(companion, "<this>");
        Intrinsics.checkNotNullParameter(headers2, "headers");
        int size = headers.size();
        boolean z = true;
        boolean z2 = true;
        int i2 = 0;
        String str = null;
        boolean z3 = false;
        boolean z4 = false;
        int nonNegativeInt = -1;
        int nonNegativeInt2 = -1;
        boolean z5 = false;
        boolean z6 = false;
        boolean z7 = false;
        int nonNegativeInt3 = -1;
        int nonNegativeInt4 = -1;
        boolean z8 = false;
        boolean z9 = false;
        boolean z10 = false;
        while (i2 < size) {
            String strName = headers2.name(i2);
            String strValue = headers2.value(i2);
            if (!StringsKt__StringsJVMKt.equals(strName, "Cache-Control", z)) {
                if (StringsKt__StringsJVMKt.equals(strName, "Pragma", z)) {
                }
                i2++;
                headers2 = headers;
                size = size;
            } else {
                if (str == null) {
                    str = strValue;
                }
                iIndexOfElement = 0;
                while (iIndexOfElement < strValue.length()) {
                    iIndexOfElement2 = indexOfElement(strValue, "=,;", iIndexOfElement);
                    String strSubstring = strValue.substring(iIndexOfElement, iIndexOfElement2);
                    Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                    string = StringsKt__StringsKt.trim(strSubstring).toString();
                    if (iIndexOfElement2 != strValue.length()) {
                        i = size;
                        if (strValue.charAt(iIndexOfElement2) == ',' && strValue.charAt(iIndexOfElement2) != ';') {
                            int iIndexOfNonWhitespace = _UtilCommonKt.indexOfNonWhitespace(strValue, iIndexOfElement2 + 1);
                            if (iIndexOfNonWhitespace < strValue.length() && strValue.charAt(iIndexOfNonWhitespace) == '\"') {
                                int i3 = iIndexOfNonWhitespace + 1;
                                int iIndexOf$default = StringsKt__StringsKt.indexOf$default((CharSequence) strValue, '\"', i3, false, 4, (Object) null);
                                string2 = strValue.substring(i3, iIndexOf$default);
                                Intrinsics.checkNotNullExpressionValue(string2, "substring(...)");
                                iIndexOfElement = iIndexOf$default + 1;
                            } else {
                                iIndexOfElement = indexOfElement(strValue, ",;", iIndexOfNonWhitespace);
                                String strSubstring2 = strValue.substring(iIndexOfNonWhitespace, iIndexOfElement);
                                Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
                                string2 = StringsKt__StringsKt.trim(strSubstring2).toString();
                            }
                        }
                        z = true;
                        if (StringsKt__StringsJVMKt.equals("no-cache", string, true)) {
                            z3 = true;
                        } else if (StringsKt__StringsJVMKt.equals("no-store", string, true)) {
                            z4 = true;
                        } else if (StringsKt__StringsJVMKt.equals("max-age", string, true)) {
                            nonNegativeInt = _UtilCommonKt.toNonNegativeInt(string2, -1);
                        } else if (StringsKt__StringsJVMKt.equals("s-maxage", string, true)) {
                            nonNegativeInt2 = _UtilCommonKt.toNonNegativeInt(string2, -1);
                        } else if (StringsKt__StringsJVMKt.equals("private", string, true)) {
                            z5 = true;
                        } else if (StringsKt__StringsJVMKt.equals("public", string, true)) {
                            z6 = true;
                        } else if (StringsKt__StringsJVMKt.equals("must-revalidate", string, true)) {
                            z7 = true;
                        } else if (StringsKt__StringsJVMKt.equals("max-stale", string, true)) {
                            nonNegativeInt3 = _UtilCommonKt.toNonNegativeInt(string2, Integer.MAX_VALUE);
                        } else if (StringsKt__StringsJVMKt.equals("min-fresh", string, true)) {
                            nonNegativeInt4 = _UtilCommonKt.toNonNegativeInt(string2, -1);
                        } else if (StringsKt__StringsJVMKt.equals("only-if-cached", string, true)) {
                            z8 = true;
                        } else if (StringsKt__StringsJVMKt.equals("no-transform", string, true)) {
                            z9 = true;
                        } else if (StringsKt__StringsJVMKt.equals("immutable", string, true)) {
                            z10 = true;
                        }
                        size = i;
                    } else {
                        i = size;
                    }
                    iIndexOfElement = iIndexOfElement2 + 1;
                    string2 = null;
                    z = true;
                    if (StringsKt__StringsJVMKt.equals("no-cache", string, true)) {
                        z3 = true;
                    } else if (StringsKt__StringsJVMKt.equals("no-store", string, true)) {
                        z4 = true;
                    } else if (StringsKt__StringsJVMKt.equals("max-age", string, true)) {
                        nonNegativeInt = _UtilCommonKt.toNonNegativeInt(string2, -1);
                    } else if (StringsKt__StringsJVMKt.equals("s-maxage", string, true)) {
                        nonNegativeInt2 = _UtilCommonKt.toNonNegativeInt(string2, -1);
                    } else if (StringsKt__StringsJVMKt.equals("private", string, true)) {
                        z5 = true;
                    } else if (StringsKt__StringsJVMKt.equals("public", string, true)) {
                        z6 = true;
                    } else if (StringsKt__StringsJVMKt.equals("must-revalidate", string, true)) {
                        z7 = true;
                    } else if (StringsKt__StringsJVMKt.equals("max-stale", string, true)) {
                        nonNegativeInt3 = _UtilCommonKt.toNonNegativeInt(string2, Integer.MAX_VALUE);
                    } else if (StringsKt__StringsJVMKt.equals("min-fresh", string, true)) {
                        nonNegativeInt4 = _UtilCommonKt.toNonNegativeInt(string2, -1);
                    } else if (StringsKt__StringsJVMKt.equals("only-if-cached", string, true)) {
                        z8 = true;
                    } else if (StringsKt__StringsJVMKt.equals("no-transform", string, true)) {
                        z9 = true;
                    } else if (StringsKt__StringsJVMKt.equals("immutable", string, true)) {
                        z10 = true;
                    }
                    size = i;
                }
                i2++;
                headers2 = headers;
                size = size;
            }
            z2 = false;
            iIndexOfElement = 0;
            while (iIndexOfElement < strValue.length()) {
                iIndexOfElement2 = indexOfElement(strValue, "=,;", iIndexOfElement);
                String strSubstring3 = strValue.substring(iIndexOfElement, iIndexOfElement2);
                Intrinsics.checkNotNullExpressionValue(strSubstring3, "substring(...)");
                string = StringsKt__StringsKt.trim(strSubstring3).toString();
                if (iIndexOfElement2 != strValue.length()) {
                    i = size;
                    if (strValue.charAt(iIndexOfElement2) == ',') {
                    }
                    z = true;
                    if (StringsKt__StringsJVMKt.equals("no-cache", string, true)) {
                        z3 = true;
                    } else if (StringsKt__StringsJVMKt.equals("no-store", string, true)) {
                        z4 = true;
                    } else if (StringsKt__StringsJVMKt.equals("max-age", string, true)) {
                        nonNegativeInt = _UtilCommonKt.toNonNegativeInt(string2, -1);
                    } else if (StringsKt__StringsJVMKt.equals("s-maxage", string, true)) {
                        nonNegativeInt2 = _UtilCommonKt.toNonNegativeInt(string2, -1);
                    } else if (StringsKt__StringsJVMKt.equals("private", string, true)) {
                        z5 = true;
                    } else if (StringsKt__StringsJVMKt.equals("public", string, true)) {
                        z6 = true;
                    } else if (StringsKt__StringsJVMKt.equals("must-revalidate", string, true)) {
                        z7 = true;
                    } else if (StringsKt__StringsJVMKt.equals("max-stale", string, true)) {
                        nonNegativeInt3 = _UtilCommonKt.toNonNegativeInt(string2, Integer.MAX_VALUE);
                    } else if (StringsKt__StringsJVMKt.equals("min-fresh", string, true)) {
                        nonNegativeInt4 = _UtilCommonKt.toNonNegativeInt(string2, -1);
                    } else if (StringsKt__StringsJVMKt.equals("only-if-cached", string, true)) {
                        z8 = true;
                    } else if (StringsKt__StringsJVMKt.equals("no-transform", string, true)) {
                        z9 = true;
                    } else if (StringsKt__StringsJVMKt.equals("immutable", string, true)) {
                        z10 = true;
                    }
                    size = i;
                } else {
                    i = size;
                }
                iIndexOfElement = iIndexOfElement2 + 1;
                string2 = null;
                z = true;
                if (StringsKt__StringsJVMKt.equals("no-cache", string, true)) {
                    z3 = true;
                } else if (StringsKt__StringsJVMKt.equals("no-store", string, true)) {
                    z4 = true;
                } else if (StringsKt__StringsJVMKt.equals("max-age", string, true)) {
                    nonNegativeInt = _UtilCommonKt.toNonNegativeInt(string2, -1);
                } else if (StringsKt__StringsJVMKt.equals("s-maxage", string, true)) {
                    nonNegativeInt2 = _UtilCommonKt.toNonNegativeInt(string2, -1);
                } else if (StringsKt__StringsJVMKt.equals("private", string, true)) {
                    z5 = true;
                } else if (StringsKt__StringsJVMKt.equals("public", string, true)) {
                    z6 = true;
                } else if (StringsKt__StringsJVMKt.equals("must-revalidate", string, true)) {
                    z7 = true;
                } else if (StringsKt__StringsJVMKt.equals("max-stale", string, true)) {
                    nonNegativeInt3 = _UtilCommonKt.toNonNegativeInt(string2, Integer.MAX_VALUE);
                } else if (StringsKt__StringsJVMKt.equals("min-fresh", string, true)) {
                    nonNegativeInt4 = _UtilCommonKt.toNonNegativeInt(string2, -1);
                } else if (StringsKt__StringsJVMKt.equals("only-if-cached", string, true)) {
                    z8 = true;
                } else if (StringsKt__StringsJVMKt.equals("no-transform", string, true)) {
                    z9 = true;
                } else if (StringsKt__StringsJVMKt.equals("immutable", string, true)) {
                    z10 = true;
                }
                size = i;
            }
            i2++;
            headers2 = headers;
            size = size;
        }
        return new CacheControl(z3, z4, nonNegativeInt, nonNegativeInt2, z5, z6, z7, nonNegativeInt3, nonNegativeInt4, z8, z9, z10, !z2 ? null : str);
    }

    public static final int indexOfElement(String str, String str2, int i) {
        int length = str.length();
        while (i < length) {
            if (StringsKt__StringsKt.contains$default((CharSequence) str2, str.charAt(i), false, 2, (Object) null)) {
                return i;
            }
            i++;
        }
        return str.length();
    }
}
