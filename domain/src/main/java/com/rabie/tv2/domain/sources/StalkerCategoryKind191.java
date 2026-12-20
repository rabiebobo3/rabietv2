package com.rabie.tv2.domain.sources;

/**
 * The two paged Stalker content kinds. Movies and series share one request lifecycle; only the
 * portal `type` parameter differs. Keeping this in Domain removes the "vod"/"series" literals from
 * the Android catalogue scope and lets both kinds be driven through a single code path.
 */
public enum StalkerCategoryKind191 {
    MOVIES("vod"),
    SERIES("series");

    private final String portalType;

    StalkerCategoryKind191(String portalType) { this.portalType = portalType; }

    /** Value of the portal `type=` query parameter for this kind. */
    public String portalType() { return portalType; }

    public static StalkerCategoryKind191 of(boolean movies) { return movies ? MOVIES : SERIES; }
}
