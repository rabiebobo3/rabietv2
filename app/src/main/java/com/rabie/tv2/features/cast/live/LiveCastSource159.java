package com.rabie.tv2.features.cast.live;

import java.net.URI;
import com.rabie.tv2.features.main.runtime.*;

/** Source selection only. No networking, URL rewrites, player commands or DLNA changes. */
public final class LiveCastSource159 {
    private LiveCastSource159() {}
    public static String select(boolean live, String legacySource, String preparedUri) {
        if (!live) return legacySource;
        if (http(preparedUri)) return preparedUri;
        return legacySource;
    }
    static boolean http(String value) {
        if (value == null || value.isEmpty()) return false;
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                && uri.getHost() != null && !uri.getHost().isEmpty();
        } catch (Exception e) { return false; }
    }
}
