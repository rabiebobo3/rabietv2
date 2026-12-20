package com.rabie.tv2.core.settings.updates;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import java.io.File;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;

/** Fail-closed package, version and installed-signer checks, before invoking installer. */
public final class UpdatePackageVerifier {
    private UpdatePackageVerifier() {}
    public static void verify(Context context, File file) throws Exception {
        if (file == null || !file.isFile() || file.length() > UpdateArchive.MAX_APK_BYTES)
            throw new SecurityException("Invalid update file");
        PackageManager pm = context.getPackageManager();
        int flags = Build.VERSION.SDK_INT >= 28
                ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES;
        PackageInfo installed = pm.getPackageInfo(context.getPackageName(), flags);
        PackageInfo candidate = pm.getPackageArchiveInfo(file.getAbsolutePath(), flags);
        if (candidate == null || !UpdateIdentityPolicy.allows(installed.packageName,
                candidate.packageName, version(installed), version(candidate),
                signers(installed), signers(candidate)))
            throw new SecurityException("Update identity verification failed");
    }
    private static long version(PackageInfo p) {
        return Build.VERSION.SDK_INT >= 28 ? p.getLongVersionCode() : p.versionCode;
    }
    private static Set<String> signers(PackageInfo p) throws Exception {
        Signature[] signatures = Build.VERSION.SDK_INT >= 28 && p.signingInfo != null
                ? p.signingInfo.getApkContentsSigners() : p.signatures;
        Set<String> result = new HashSet<>();
        if (signatures != null) for (Signature signature : signatures) {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(signature.toByteArray());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
            result.add(hex.toString());
        }
        return result;
    }
}
