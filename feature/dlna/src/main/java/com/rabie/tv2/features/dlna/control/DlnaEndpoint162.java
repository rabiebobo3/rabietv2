package com.rabie.tv2.features.dlna.control;

import com.rabie.tv2.core.common.diagnostics.Diag;
import com.rabie.tv2.domain.dlna.DlnaEndpointPolicy191;

/** Resolve AVTransport control URL from its own service, never another UPnP service. */
public final class DlnaEndpoint162 {
    private DlnaEndpoint162() {}

    public static final class Endpoint {
        public final String control, service, name;
        Endpoint(String control, String service, String name) {
            this.control = control;
            this.service = service;
            this.name = name;
        }
    }

    public static String resolve(String description, String urlBase, String control) {
        return DlnaEndpointPolicy191.resolve(description, urlBase, control);
    }

    public static Endpoint parse(String xml, String description) {
        DlnaEndpointPolicy191.Endpoint resolved =
                DlnaEndpointPolicy191.parse(xml, description, Diag::swallowed);
        if (resolved == null) return null;
        return new Endpoint(resolved.control, resolved.service, resolved.name);
    }
}
