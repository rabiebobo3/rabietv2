package com.rabie.tv2.features.dlna.control;

import com.rabie.tv2.domain.dlna.DlnaSoapPolicy191;
import java.util.Map;

/** Independently implemented XML writer; nested DIDL is serialized then escaped exactly once by SOAP. */
public final class DlnaSoap163 {
    private DlnaSoap163() {}

    public static String action(String service, String action, Map<String, String> args) {
        return DlnaSoapPolicy191.action(service, action, args);
    }

    public static String metadata(String url, String title, String mime) {
        return DlnaSoapPolicy191.metadata(url, title, mime);
    }

    public static String setUri(String service, String url, String title, String mime, boolean withMetadata) {
        return DlnaSoapPolicy191.setUri(service, url, title, mime, withMetadata);
    }

    public static String simple(String service, String command, boolean speed) {
        return DlnaSoapPolicy191.simple(service, command, speed);
    }
}
