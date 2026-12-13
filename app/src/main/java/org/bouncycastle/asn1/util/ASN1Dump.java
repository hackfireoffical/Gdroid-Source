package org.bouncycastle.asn1.util;

import java.math.BigInteger;
import org.bouncycastle.asn1.ASN1BMPString;
import org.bouncycastle.asn1.ASN1BitString;
import org.bouncycastle.asn1.ASN1Boolean;
import org.bouncycastle.asn1.ASN1Encodable;
import org.bouncycastle.asn1.ASN1Enumerated;
import org.bouncycastle.asn1.ASN1External;
import org.bouncycastle.asn1.ASN1GeneralizedTime;
import org.bouncycastle.asn1.ASN1GraphicString;
import org.bouncycastle.asn1.ASN1IA5String;
import org.bouncycastle.asn1.ASN1Integer;
import org.bouncycastle.asn1.ASN1Null;
import org.bouncycastle.asn1.ASN1NumericString;
import org.bouncycastle.asn1.ASN1ObjectDescriptor;
import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.ASN1OctetString;
import org.bouncycastle.asn1.ASN1Primitive;
import org.bouncycastle.asn1.ASN1PrintableString;
import org.bouncycastle.asn1.ASN1RelativeOID;
import org.bouncycastle.asn1.ASN1Sequence;
import org.bouncycastle.asn1.ASN1Set;
import org.bouncycastle.asn1.ASN1T61String;
import org.bouncycastle.asn1.ASN1TaggedObject;
import org.bouncycastle.asn1.ASN1UTCTime;
import org.bouncycastle.asn1.ASN1UTF8String;
import org.bouncycastle.asn1.ASN1Util;
import org.bouncycastle.asn1.ASN1VideotexString;
import org.bouncycastle.asn1.ASN1VisibleString;
import org.bouncycastle.asn1.BEROctetString;
import org.bouncycastle.asn1.BERSequence;
import org.bouncycastle.asn1.BERSet;
import org.bouncycastle.asn1.BERTaggedObject;
import org.bouncycastle.asn1.DERBitString;
import org.bouncycastle.asn1.DERSequence;
import org.bouncycastle.asn1.DERSet;
import org.bouncycastle.asn1.DERTaggedObject;
import org.bouncycastle.asn1.DLBitString;
import org.bouncycastle.util.Strings;
import org.bouncycastle.util.encoders.Hex;

/* JADX INFO: loaded from: classes3.dex */
public class ASN1Dump {
    private static final int SAMPLE_SIZE = 32;
    private static final String TAB = "    ";

    public static void _dumpAsString(String str, boolean z, ASN1Primitive aSN1Primitive, StringBuffer stringBuffer) {
        StringBuilder sb;
        String string;
        ASN1Primitive externalContent;
        String string2;
        BigInteger value;
        StringBuilder sb2;
        String str2;
        String strDumpBinaryDataAsString;
        String id;
        StringBuilder sb3;
        int length;
        String str3;
        String str4;
        String str5;
        String strLineSeparator = Strings.lineSeparator();
        if (!(aSN1Primitive instanceof ASN1Null)) {
            int i = 0;
            if (aSN1Primitive instanceof ASN1Sequence) {
                stringBuffer.append(str);
                if (aSN1Primitive instanceof BERSequence) {
                    str5 = "BER Sequence";
                } else {
                    str5 = aSN1Primitive instanceof DERSequence ? "DER Sequence" : "Sequence";
                }
                stringBuffer.append(str5);
                stringBuffer.append(strLineSeparator);
                ASN1Sequence aSN1Sequence = (ASN1Sequence) aSN1Primitive;
                String str6 = str + TAB;
                int size = aSN1Sequence.size();
                while (i < size) {
                    _dumpAsString(str6, z, aSN1Sequence.getObjectAt(i).toASN1Primitive(), stringBuffer);
                    i++;
                }
                return;
            }
            if (aSN1Primitive instanceof ASN1Set) {
                stringBuffer.append(str);
                if (aSN1Primitive instanceof BERSet) {
                    str4 = "BER Set";
                } else {
                    str4 = aSN1Primitive instanceof DERSet ? "DER Set" : "Set";
                }
                stringBuffer.append(str4);
                stringBuffer.append(strLineSeparator);
                ASN1Set aSN1Set = (ASN1Set) aSN1Primitive;
                String str7 = str + TAB;
                int size2 = aSN1Set.size();
                while (i < size2) {
                    _dumpAsString(str7, z, aSN1Set.getObjectAt(i).toASN1Primitive(), stringBuffer);
                    i++;
                }
                return;
            }
            if (aSN1Primitive instanceof ASN1TaggedObject) {
                stringBuffer.append(str);
                if (aSN1Primitive instanceof BERTaggedObject) {
                    str3 = "BER Tagged ";
                } else {
                    str3 = aSN1Primitive instanceof DERTaggedObject ? "DER Tagged " : "Tagged ";
                }
                stringBuffer.append(str3);
                ASN1TaggedObject aSN1TaggedObject = (ASN1TaggedObject) aSN1Primitive;
                stringBuffer.append(ASN1Util.getTagText(aSN1TaggedObject));
                if (!aSN1TaggedObject.isExplicit()) {
                    stringBuffer.append(" IMPLICIT ");
                }
                stringBuffer.append(strLineSeparator);
                string = str + TAB;
                externalContent = aSN1TaggedObject.getBaseObject().toASN1Primitive();
            } else {
                if (!(aSN1Primitive instanceof ASN1OctetString)) {
                    if (!(aSN1Primitive instanceof ASN1ObjectIdentifier)) {
                        if (aSN1Primitive instanceof ASN1RelativeOID) {
                            sb = new StringBuilder();
                            sb.append(str);
                            sb.append("RelativeOID(");
                            id = ((ASN1RelativeOID) aSN1Primitive).getId();
                        } else {
                            if (aSN1Primitive instanceof ASN1Boolean) {
                                sb = new StringBuilder();
                                sb.append(str);
                                sb.append("Boolean(");
                                sb.append(((ASN1Boolean) aSN1Primitive).isTrue());
                            } else {
                                if (aSN1Primitive instanceof ASN1Integer) {
                                    sb = new StringBuilder();
                                    sb.append(str);
                                    sb.append("Integer(");
                                    value = ((ASN1Integer) aSN1Primitive).getValue();
                                } else if (aSN1Primitive instanceof ASN1BitString) {
                                    ASN1BitString aSN1BitString = (ASN1BitString) aSN1Primitive;
                                    byte[] bytes = aSN1BitString.getBytes();
                                    int padBits = aSN1BitString.getPadBits();
                                    if (aSN1BitString instanceof DERBitString) {
                                        sb2 = new StringBuilder();
                                        sb2.append(str);
                                        str2 = "DER Bit String[";
                                    } else if (aSN1BitString instanceof DLBitString) {
                                        sb2 = new StringBuilder();
                                        sb2.append(str);
                                        str2 = "DL Bit String[";
                                    } else {
                                        sb2 = new StringBuilder();
                                        sb2.append(str);
                                        str2 = "BER Bit String[";
                                    }
                                    sb2.append(str2);
                                    sb2.append(bytes.length);
                                    sb2.append(", ");
                                    sb2.append(padBits);
                                    sb2.append("] ");
                                    stringBuffer.append(sb2.toString());
                                    if (z) {
                                        strDumpBinaryDataAsString = dumpBinaryDataAsString(str, bytes);
                                    }
                                } else {
                                    if (aSN1Primitive instanceof ASN1IA5String) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("IA5String(");
                                        string2 = ((ASN1IA5String) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1UTF8String) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("UTF8String(");
                                        string2 = ((ASN1UTF8String) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1NumericString) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("NumericString(");
                                        string2 = ((ASN1NumericString) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1PrintableString) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("PrintableString(");
                                        string2 = ((ASN1PrintableString) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1VisibleString) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("VisibleString(");
                                        string2 = ((ASN1VisibleString) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1BMPString) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("BMPString(");
                                        string2 = ((ASN1BMPString) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1T61String) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("T61String(");
                                        string2 = ((ASN1T61String) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1GraphicString) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("GraphicString(");
                                        string2 = ((ASN1GraphicString) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1VideotexString) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("VideotexString(");
                                        string2 = ((ASN1VideotexString) aSN1Primitive).getString();
                                    } else if (aSN1Primitive instanceof ASN1UTCTime) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("UTCTime(");
                                        string2 = ((ASN1UTCTime) aSN1Primitive).getTime();
                                    } else if (aSN1Primitive instanceof ASN1GeneralizedTime) {
                                        sb = new StringBuilder();
                                        sb.append(str);
                                        sb.append("GeneralizedTime(");
                                        string2 = ((ASN1GeneralizedTime) aSN1Primitive).getTime();
                                    } else {
                                        if (aSN1Primitive instanceof ASN1Enumerated) {
                                            sb = new StringBuilder();
                                            sb.append(str);
                                            sb.append("DER Enumerated(");
                                            value = ((ASN1Enumerated) aSN1Primitive).getValue();
                                        } else if (aSN1Primitive instanceof ASN1ObjectDescriptor) {
                                            sb = new StringBuilder();
                                            sb.append(str);
                                            sb.append("ObjectDescriptor(");
                                            string2 = ((ASN1ObjectDescriptor) aSN1Primitive).getBaseGraphicString().getString();
                                        } else if (aSN1Primitive instanceof ASN1External) {
                                            ASN1External aSN1External = (ASN1External) aSN1Primitive;
                                            stringBuffer.append(str + "External " + strLineSeparator);
                                            StringBuilder sb4 = new StringBuilder();
                                            sb4.append(str);
                                            sb4.append(TAB);
                                            string = sb4.toString();
                                            if (aSN1External.getDirectReference() != null) {
                                                stringBuffer.append(string + "Direct Reference: " + aSN1External.getDirectReference().getId() + strLineSeparator);
                                            }
                                            if (aSN1External.getIndirectReference() != null) {
                                                stringBuffer.append(string + "Indirect Reference: " + aSN1External.getIndirectReference().toString() + strLineSeparator);
                                            }
                                            if (aSN1External.getDataValueDescriptor() != null) {
                                                _dumpAsString(string, z, aSN1External.getDataValueDescriptor(), stringBuffer);
                                            }
                                            stringBuffer.append(string + "Encoding: " + aSN1External.getEncoding() + strLineSeparator);
                                            externalContent = aSN1External.getExternalContent();
                                        } else {
                                            sb = new StringBuilder();
                                            sb.append(str);
                                            sb.append(aSN1Primitive.toString());
                                        }
                                        sb.append(strLineSeparator);
                                        strDumpBinaryDataAsString = sb.toString();
                                    }
                                    sb.append(string2);
                                    sb.append(") ");
                                    sb.append(strLineSeparator);
                                    strDumpBinaryDataAsString = sb.toString();
                                }
                                sb.append(value);
                            }
                            sb.append(")");
                            sb.append(strLineSeparator);
                            strDumpBinaryDataAsString = sb.toString();
                        }
                        stringBuffer.append(strDumpBinaryDataAsString);
                        return;
                    }
                    sb = new StringBuilder();
                    sb.append(str);
                    sb.append("ObjectIdentifier(");
                    id = ((ASN1ObjectIdentifier) aSN1Primitive).getId();
                    sb.append(id);
                    sb.append(")");
                    sb.append(strLineSeparator);
                    strDumpBinaryDataAsString = sb.toString();
                    stringBuffer.append(strDumpBinaryDataAsString);
                    return;
                }
                ASN1OctetString aSN1OctetString = (ASN1OctetString) aSN1Primitive;
                if (aSN1Primitive instanceof BEROctetString) {
                    sb3 = new StringBuilder();
                    sb3.append(str);
                    sb3.append("BER Constructed Octet String[");
                    length = aSN1OctetString.getOctets().length;
                } else {
                    sb3 = new StringBuilder();
                    sb3.append(str);
                    sb3.append("DER Octet String[");
                    length = aSN1OctetString.getOctets().length;
                }
                sb3.append(length);
                sb3.append("] ");
                stringBuffer.append(sb3.toString());
                if (z) {
                    strDumpBinaryDataAsString = dumpBinaryDataAsString(str, aSN1OctetString.getOctets());
                    stringBuffer.append(strDumpBinaryDataAsString);
                    return;
                }
            }
            _dumpAsString(string, z, externalContent, stringBuffer);
            return;
        }
        stringBuffer.append(str);
        stringBuffer.append("NULL");
        stringBuffer.append(strLineSeparator);
    }

    private static String calculateAscString(byte[] bArr, int i, int i2) {
        StringBuffer stringBuffer = new StringBuffer();
        for (int i3 = i; i3 != i + i2; i3++) {
            byte b = bArr[i3];
            if (b >= 32 && b <= 126) {
                stringBuffer.append((char) b);
            }
        }
        return stringBuffer.toString();
    }

    public static String dumpAsString(Object obj) {
        return dumpAsString(obj, false);
    }

    public static String dumpAsString(Object obj, boolean z) {
        ASN1Primitive aSN1Primitive;
        if (obj instanceof ASN1Primitive) {
            aSN1Primitive = (ASN1Primitive) obj;
        } else {
            if (!(obj instanceof ASN1Encodable)) {
                return "unknown object type " + obj.toString();
            }
            aSN1Primitive = ((ASN1Encodable) obj).toASN1Primitive();
        }
        StringBuffer stringBuffer = new StringBuffer();
        _dumpAsString("", z, aSN1Primitive, stringBuffer);
        return stringBuffer.toString();
    }

    private static String dumpBinaryDataAsString(String str, byte[] bArr) {
        String strCalculateAscString;
        String strLineSeparator = Strings.lineSeparator();
        StringBuffer stringBuffer = new StringBuffer();
        String str2 = str + TAB;
        stringBuffer.append(strLineSeparator);
        for (int i = 0; i < bArr.length; i += 32) {
            int length = bArr.length - i;
            stringBuffer.append(str2);
            if (length > 32) {
                stringBuffer.append(Strings.fromByteArray(Hex.encode(bArr, i, 32)));
                stringBuffer.append(TAB);
                strCalculateAscString = calculateAscString(bArr, i, 32);
            } else {
                stringBuffer.append(Strings.fromByteArray(Hex.encode(bArr, i, bArr.length - i)));
                for (int length2 = bArr.length - i; length2 != 32; length2++) {
                    stringBuffer.append("  ");
                }
                stringBuffer.append(TAB);
                strCalculateAscString = calculateAscString(bArr, i, bArr.length - i);
            }
            stringBuffer.append(strCalculateAscString);
            stringBuffer.append(strLineSeparator);
        }
        return stringBuffer.toString();
    }
}
