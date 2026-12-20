package com.rabie.tv2.core.settings.updates;

import java.util.Set;

public final class UpdateIdentityPolicy {
    private UpdateIdentityPolicy() {}
    public static boolean allows(String installedPackage, String candidatePackage,
                                 long installedVersion, long candidateVersion,
                                 Set<String> installedSigners, Set<String> candidateSigners) {
        return installedPackage != null && installedPackage.equals(candidatePackage)
                && candidateVersion > installedVersion
                && installedSigners != null && !installedSigners.isEmpty()
                && candidateSigners != null && installedSigners.equals(candidateSigners);
    }
}
