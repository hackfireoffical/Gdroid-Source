package com.gmodvr.flat;

import android.app.ActivityManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.bouncycastle.asn1.BERTags;

/* JADX INFO: loaded from: classes.dex */
final class UpdateInstaller {
    static final String ACTION = "com.gmodvr.flat.UPDATE_INSTALL_STATUS";

    public static void requireIdle(Context context) throws IOException {
        if (ImportService.running || SteamDownloadService.active() || SteamDownloadService.activationPending(context) || SteamDownloadService.discarding()) {
            throw new IOException("Finish or cancel game downloads and content imports before installing an update.");
        }
        ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
        List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = activityManager == null ? null : activityManager.getRunningAppProcesses();
        if (runningAppProcesses == null) {
            throw new IOException("Cannot check whether a game is running. Reopen the launcher and retry.");
        }
        List<ActivityManager.RunningServiceInfo> runningServices = activityManager.getRunningServices(Integer.MAX_VALUE);
        if (runningServices != null) {
            for (ActivityManager.RunningServiceInfo runningServiceInfo : runningServices) {
                if (runningServiceInfo.service != null && context.getPackageName().equals(runningServiceInfo.service.getPackageName()) && !UpdateDownloadService.class.getName().equals(runningServiceInfo.service.getClassName())) {
                    throw new IOException("Finish other downloads and content imports before installing an update.");
                }
            }
        }
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : runningAppProcesses) {
            if (runningAppProcessInfo.uid == Process.myUid() && runningAppProcessInfo.pid != Process.myPid() && runningAppProcessInfo.processName.endsWith(":game")) {
                throw new IOException("Quit the running game and finish importing content before installing an update.");
            }
        }
    }

    public static void verify(Context context, File file, UpdateRelease.Candidate candidate) throws IOException {
        if (Build.VERSION.SDK_INT < 28) {
            verifyLegacy(context, file, candidate);
            return;
        }
        PackageManager packageManager = context.getPackageManager();
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(context.getPackageName(), 134217728);
            PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(file.getAbsolutePath(), 134217856);
            if (packageArchiveInfo == null || packageArchiveInfo.applicationInfo == null || packageArchiveInfo.signingInfo == null || packageInfo.signingInfo == null) {
                throw new IOException("Cannot read the signed update APK.");
            }
            Bundle bundle = packageArchiveInfo.applicationInfo.metaData;
            requireIdentity(context.getPackageName(), BuildConfig.UPDATE_ABI, packageInfo.getLongVersionCode(), candidate, packageArchiveInfo.packageName, bundle != null ? bundle.getString("com.gmodvr.UPDATE_ABI", "") : "", packageArchiveInfo.getLongVersionCode(), (packageArchiveInfo.applicationInfo.flags & 2) != 0, signatures(packageInfo.signingInfo.getApkContentsSigners()), signatures(packageArchiveInfo.signingInfo.getApkContentsSigners()));
        } catch (PackageManager.NameNotFoundException e) {
            throw new IOException("Cannot verify the installed app identity.", e);
        }
    }

    private static void verifyLegacy(Context context, File file, UpdateRelease.Candidate candidate) throws IOException {
        ApplicationInfo applicationInfo;
        PackageManager packageManager = context.getPackageManager();
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(context.getPackageName(), 64);
            PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(file.getAbsolutePath(), BERTags.PRIVATE);
            if (packageArchiveInfo == null || (applicationInfo = packageArchiveInfo.applicationInfo) == null || packageArchiveInfo.signatures == null || packageInfo.signatures == null) {
                throw new IOException("Cannot read the signed update APK.");
            }
            Bundle bundle = applicationInfo.metaData;
            requireIdentity(context.getPackageName(), BuildConfig.UPDATE_ABI, packageInfo.versionCode, candidate, packageArchiveInfo.packageName, bundle != null ? bundle.getString("com.gmodvr.UPDATE_ABI", "") : "", packageArchiveInfo.versionCode, (packageArchiveInfo.applicationInfo.flags & 2) != 0, signatures(packageInfo.signatures), signatures(packageArchiveInfo.signatures));
        } catch (PackageManager.NameNotFoundException e) {
            throw new IOException("Cannot verify the installed app identity.", e);
        }
    }

    public static final class NotNewer extends IOException {
        public NotNewer(String str) {
            super("GDroid " + str + " on GitHub is not newer than this build. Nothing was changed.");
        }
    }

    public static void requireIdentity(String str, String str2, long j, UpdateRelease.Candidate candidate, String str3, String str4, long j2, boolean z, Set<String> set, Set<String> set2) throws IOException {
        if (!str.equals(str3) || !str2.equals(str4) || !str2.equals(candidate.abi) || z) {
            throw new IOException("This APK is not a release of your installed app variant.");
        }
        if (set.isEmpty() || !set.equals(set2)) {
            throw new IOException("The update signing certificate does not match this installation. Keep the installed app; do not uninstall it to work around this error.");
        }
        if (j2 <= j) {
            throw new NotNewer(candidate.tag);
        }
    }

    private static Set<String> signatures(Signature[] signatureArr) {
        HashSet hashSet = new HashSet();
        if (signatureArr != null) {
            for (Signature signature : signatureArr) {
                hashSet.add(UpdateDownload.digest(signature.toByteArray()));
            }
        }
        return hashSet;
    }

    /* JADX WARN: Code duplicated, block: B:66:0x012e A[Catch: all -> 0x012b, TRY_LEAVE, TryCatch #6 {all -> 0x012b, blocks: (B:12:0x0064, B:66:0x012e, B:63:0x0127, B:59:0x0121), top: B:89:0x0064, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:79:0x0121 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:83:0x0131 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v10, types: [android.content.pm.PackageInstaller$Session] */
    /* JADX WARN: Type inference failed for: r6v2 */
    /* JADX WARN: Type inference failed for: r6v5 */
    /* JADX WARN: Type inference failed for: r6v6, types: [android.content.pm.PackageInstaller$Session] */
    /* JADX WARN: Type inference failed for: r6v7 */
    /* JADX WARN: Type inference failed for: r6v8 */
    /* JADX WARN: Type inference failed for: r6v9 */
    public static void install(Context context, UpdateManager updateManager, File file, UpdateRelease.Candidate candidate) throws Throwable {
        boolean z;
        Throwable th;
        FileInputStream fileInputStream;
        Throwable th2;
        requireIdle(context);
        Objects.requireNonNull(updateManager);
        if (!UpdateDownload.verify(file, candidate, new UpdateInstaller$$ExternalSyntheticLambda4(updateManager))) {
            UpdateDownload.remove(file);
            throw new IOException("The saved update failed verification. Download it again.");
        }
        verify(context, file, candidate);
        if (!context.getPackageManager().canRequestPackageInstalls()) {
            throw new IOException("Allow GDroid to install updates, then retry.");
        }
        if (file.getParentFile().getUsableSpace() < candidate.size + 67108864) {
            throw new IOException("Not enough free storage to stage the installation.");
        }
        PackageInstaller packageInstaller = context.getPackageManager().getPackageInstaller();
        ?? r6 = 1;
        PackageInstaller.SessionParams sessionParams = new PackageInstaller.SessionParams(1);
        sessionParams.setAppPackageName(context.getPackageName());
        sessionParams.setSize(candidate.size);
        sessionParams.setInstallReason(4);
        if (Build.VERSION.SDK_INT >= 31) {
            sessionParams.setRequireUserAction(1);
        }
        int iCreateSession = packageInstaller.createSession(sessionParams);
        try {
            String strRecordSession = updateManager.recordSession(iCreateSession);
            PackageInstaller.Session sessionOpenSession = packageInstaller.openSession(iCreateSession);
            try {
                try {
                    FileInputStream fileInputStream2 = new FileInputStream(file);
                    try {
                        r6 = sessionOpenSession;
                        fileInputStream = fileInputStream2;
                        try {
                            OutputStream outputStreamOpenWrite = sessionOpenSession.openWrite("base.apk", 0L, candidate.size);
                            try {
                                byte[] bArr = new byte[131072];
                                while (true) {
                                    int i = fileInputStream.read(bArr);
                                    if (i == -1) {
                                        break;
                                    }
                                    UpdateDownload.checkCanceled(new UpdateInstaller$$ExternalSyntheticLambda4(updateManager));
                                    outputStreamOpenWrite.write(bArr, 0, i);
                                    th = th;
                                    th2 = th;
                                    try {
                                        fileInputStream.close();
                                        throw th2;
                                    } catch (Throwable th3) {
                                        th2.addSuppressed(th3);
                                        throw th2;
                                    }
                                }
                                r6.fsync(outputStreamOpenWrite);
                                if (outputStreamOpenWrite != null) {
                                    outputStreamOpenWrite.close();
                                }
                                fileInputStream.close();
                                UpdateDownload.checkCanceled(new UpdateInstaller$$ExternalSyntheticLambda4(updateManager));
                                requireIdle(context);
                                r6.commit(PendingIntent.getBroadcast(context, iCreateSession, new Intent(context, (Class<?>) UpdateInstallReceiver.class).setAction(ACTION).setData(Uri.parse("gdroid-update://install/" + iCreateSession + "/" + strRecordSession)), Build.VERSION.SDK_INT >= 31 ? 167772160 : 134217728).getIntentSender());
                                try {
                                    r6.close();
                                } catch (Throwable th4) {
                                    th = th4;
                                    z = true;
                                    if (!z) {
                                        try {
                                            packageInstaller.abandonSession(iCreateSession);
                                        } catch (RuntimeException unused) {
                                        }
                                        updateManager.clearSession();
                                    }
                                    throw th;
                                }
                            } catch (Throwable th5) {
                                if (outputStreamOpenWrite == null) {
                                    throw th5;
                                }
                                try {
                                    outputStreamOpenWrite.close();
                                    throw th5;
                                } catch (Throwable th6) {
                                    th5.addSuppressed(th6);
                                    throw th5;
                                }
                                if (!z) {
                                    packageInstaller.abandonSession(iCreateSession);
                                    updateManager.clearSession();
                                }
                                throw th;
                            }
                        } catch (Throwable th7) {
                            th = th7;
                            th2 = th;
                            fileInputStream.close();
                            throw th2;
                        }
                    } catch (Throwable th8) {
                        th = th8;
                        r6 = sessionOpenSession;
                        fileInputStream = fileInputStream2;
                    }
                } catch (Throwable th9) {
                    th = th9;
                    r6 = sessionOpenSession;
                    th = th;
                    if (r6 != 0) {
                        throw th;
                    }
                    try {
                        r6.close();
                        throw th;
                    } catch (Throwable th10) {
                        th.addSuppressed(th10);
                        throw th;
                    }
                    th = th;
                    z = false;
                    if (!z) {
                        packageInstaller.abandonSession(iCreateSession);
                        updateManager.clearSession();
                    }
                    throw th;
                }
            } catch (Throwable th11) {
                th = th11;
                th = th;
                if (r6 != 0) {
                    throw th;
                }
                r6.close();
                throw th;
                th = th;
                z = false;
                if (!z) {
                    packageInstaller.abandonSession(iCreateSession);
                    updateManager.clearSession();
                }
                throw th;
            }
        } catch (Throwable th12) {
            th = th12;
            z = false;
            if (!z) {
                packageInstaller.abandonSession(iCreateSession);
                updateManager.clearSession();
            }
            throw th;
        }
    }
}
