package com.rabie.tv2.features.cast.live;

import com.rabie.tv2.domain.cast.LiveCastSourcePolicy191;

/** Source selection only. No networking, URL rewrites, player commands or DLNA changes. */
public final class LiveCastSource159 {
    private LiveCastSource159() {}

    public static String select(boolean live, String legacySource, String preparedUri) {
        return LiveCastSourcePolicy191.select(live, legacySource, preparedUri);
    }

    static boolean http(String value) {
        return LiveCastSourcePolicy191.http(value);
    }
}
