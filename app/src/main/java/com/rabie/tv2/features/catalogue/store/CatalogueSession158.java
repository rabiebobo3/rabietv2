package com.rabie.tv2.features.catalogue.store;

/** Reconnecting a portal session never requires clearing an already loaded catalogue. */
public final class CatalogueSession158 {
    public enum Action { REUSE, WAIT, RENEW_SESSION }
    private CatalogueSession158() {}
    public static Action action(boolean tokenReady, boolean baseReady, boolean reconnecting) {
        if (reconnecting) return Action.WAIT;
        if (tokenReady && baseReady) return Action.REUSE;
        return Action.RENEW_SESSION;
    }
    public static boolean valid(String originalServer, String currentServer, int originalRefresh,
                                int currentRefresh, boolean refreshing, boolean destroyed,
                                int request, int latestRequest) {
        return !destroyed && !refreshing && originalServer.equals(currentServer)
            && originalRefresh == currentRefresh && request == latestRequest;
    }
}
