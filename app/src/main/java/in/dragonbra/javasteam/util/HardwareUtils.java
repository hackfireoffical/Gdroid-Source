package in.dragonbra.javasteam.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.SystemUtils;

/* JADX INFO: loaded from: classes2.dex */
public class HardwareUtils {
    private static String MACHINE_NAME;
    private static String SERIAL_NUMBER;

    public static byte[] getMachineID() {
        String str = SERIAL_NUMBER;
        if (str != null) {
            return str.getBytes();
        }
        if (SystemUtils.IS_OS_WINDOWS) {
            SERIAL_NUMBER = getSerialNumberWin();
        }
        if (SystemUtils.IS_OS_MAC) {
            SERIAL_NUMBER = getSerialNumberMac();
        }
        if (SystemUtils.IS_OS_LINUX) {
            SERIAL_NUMBER = getSerialNumberUnix();
        }
        if (SERIAL_NUMBER == null) {
            SERIAL_NUMBER = "JavaSteam-SerialNumber";
        }
        return SERIAL_NUMBER.getBytes();
    }

    private static String getSerialNumberWin() {
        String strTrim = null;
        try {
            Process processExec = Runtime.getRuntime().exec(new String[]{"wmic", "bios", "get", "serialnumber"});
            try {
                processExec.getOutputStream().close();
            } catch (IOException unused) {
            }
            Scanner scanner = new Scanner(processExec.getInputStream());
            while (scanner.hasNext()) {
                try {
                    if ("SerialNumber".equals(scanner.next())) {
                        strTrim = scanner.next().trim();
                        break;
                    }
                } catch (Throwable th) {
                    try {
                        scanner.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            }
            scanner.close();
            return strTrim;
        } catch (IOException unused2) {
            return null;
        }
    }

    private static String getSerialNumberMac() {
        String line;
        String strTrim;
        try {
            Process processExec = Runtime.getRuntime().exec(new String[]{"/usr/sbin/system_profiler", "SPHardwareDataType"});
            try {
                processExec.getOutputStream().close();
            } catch (IOException unused) {
            }
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processExec.getInputStream()));
            do {
                try {
                    line = bufferedReader.readLine();
                    if (line == null) {
                        strTrim = null;
                    }
                    bufferedReader.close();
                    return strTrim;
                } catch (Throwable th) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } while (!line.contains("Serial Number"));
            strTrim = line.split(":")[1].trim();
            bufferedReader.close();
            return strTrim;
        } catch (IOException unused2) {
            return null;
        }
    }

    private static String getSerialNumberUnix() {
        String dmidecode = readDmidecode();
        return dmidecode == null ? readLshal() : dmidecode;
    }

    private static BufferedReader read(String str) {
        try {
            Process processExec = Runtime.getRuntime().exec(str.split(" "));
            try {
                processExec.getOutputStream().close();
            } catch (IOException unused) {
            }
            return new BufferedReader(new InputStreamReader(processExec.getInputStream()));
        } catch (IOException unused2) {
            return null;
        }
    }

    private static String readDmidecode() {
        String line;
        String strTrim;
        try {
            BufferedReader bufferedReader = read("dmidecode -t system");
            if (bufferedReader == null) {
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
                return null;
            }
            do {
                try {
                    line = bufferedReader.readLine();
                    if (line == null) {
                        strTrim = null;
                    }
                    bufferedReader.close();
                    return strTrim;
                } catch (Throwable th) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } while (!line.contains("Serial Number:"));
            strTrim = line.split("Serial Number:")[1].trim();
            bufferedReader.close();
            return strTrim;
        } catch (IOException unused) {
            return null;
        }
    }

    private static String readLshal() {
        String line;
        String strTrim;
        try {
            BufferedReader bufferedReader = read("lshal");
            if (bufferedReader == null) {
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
                return null;
            }
            do {
                try {
                    line = bufferedReader.readLine();
                    if (line == null) {
                        strTrim = null;
                    }
                    bufferedReader.close();
                    return strTrim;
                } catch (Throwable th) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } while (!line.contains("system.hardware.serial ="));
            strTrim = line.split("system.hardware.serial =")[1].replaceAll("\\(string\\)|(\\')", "").trim();
            bufferedReader.close();
            return strTrim;
        } catch (IOException unused) {
            return null;
        }
    }

    public static String getMachineName() {
        return getMachineName(false);
    }

    public static String getMachineName(boolean z) {
        String str = MACHINE_NAME;
        if (str != null) {
            return str;
        }
        if (SystemUtils.IS_OS_ANDROID) {
            MACHINE_NAME = getAndroidDeviceName();
        } else {
            MACHINE_NAME = getDeviceName();
        }
        if (StringUtils.isBlank(MACHINE_NAME)) {
            MACHINE_NAME = "Unknown";
        }
        if (z || MACHINE_NAME.contains("Unknown")) {
            return MACHINE_NAME + " (JavaSteam)";
        }
        return MACHINE_NAME;
    }

    private static String getDeviceName() {
        String hostName = SystemUtils.getHostName();
        if (!StringUtils.isBlank(hostName)) {
            return hostName;
        }
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException unused) {
            return null;
        }
    }

    private static String getAndroidDeviceName() {
        String androidSystemProperty = getAndroidSystemProperty("ro.product.manufacturer");
        String androidSystemProperty2 = getAndroidSystemProperty("ro.product.model");
        if (androidSystemProperty == null || androidSystemProperty2 == null) {
            return "Android Device";
        }
        if (androidSystemProperty2.startsWith(androidSystemProperty)) {
            return androidSystemProperty2;
        }
        return androidSystemProperty + " " + androidSystemProperty2;
    }

    private static String getAndroidSystemProperty(String str) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, str);
        } catch (Exception unused) {
            return null;
        }
    }
}
