package com.rabie.tv2.domain.dlna;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pure-JVM DLNA relay URL scheme, same-origin credential stripping, and CRLF header
 * sanitization policy extracted from DlnaRelay163 (continuation 96).
 */
public final class DlnaRelayHeaderPolicy191 {
    private DlnaRelayHeaderPolicy191() { }

    public static boolean http(URL u) {
        if (u == null || u.getProtocol() == null) return false;
        return u.getProtocol().equalsIgnoreCase("http") || u.getProtocol().equalsIgnoreCase("https");
    }

    public static int effectivePort(URL u) {
        return u.getPort() < 0 ? u.getDefaultPort() : u.getPort();
    }

    public static boolean sameOrigin(URL a, URL b) {
        if (a == null || b == null) return false;
        return a.getProtocol().equalsIgnoreCase(b.getProtocol())
                && a.getHost().equalsIgnoreCase(b.getHost())
                && effectivePort(a) == effectivePort(b);
    }

    public static Map<String, String> forwardHeaders(URL origin, URL target, Map<String, String> headers) {
        Map<String, String> out = new LinkedHashMap<>();
        if (headers == null) return out;
        boolean same = sameOrigin(origin, target);
        for (Map.Entry<String, String> h : headers.entrySet()) {
            String key = h.getKey();
            String val = h.getValue();
            if (key == null || val == null || key.matches(".*[\\r\\n].*") || val.matches("(?s).*[\\r\\n].*")) {
                continue;
            }
            if (same || key.equalsIgnoreCase("User-Agent") || key.equalsIgnoreCase("Accept")) {
                out.put(key, val);
            }
        }
        return out;
    }
}
