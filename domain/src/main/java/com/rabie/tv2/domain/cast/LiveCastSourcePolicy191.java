package com.rabie.tv2.domain.cast;

import java.net.URI;

/**
 * Pure-JVM Live Cast source selection and handoff policy extracted from the Android Cast
 * feature layer (continuations 86 & 92). No networking, URL rewrites, player commands or DLNA changes.
 */
public final class LiveCastSourcePolicy191 {
    private LiveCastSourcePolicy191() { }

    public static String select(boolean live, String legacySource, String preparedUri) {
        if (!live) return legacySource;
        if (http(preparedUri)) return preparedUri;
        return legacySource;
    }

    public static boolean canHandoff(boolean live, boolean casting, boolean connected, String resolved) {
        return live && casting && connected && http(resolved);
    }

    public static boolean http(String value) {
        if (value == null || value.isEmpty()) return false;
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    && uri.getHost() != null
                    && !uri.getHost().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}
