package com.rabie.tv2.domain.dlna;

import java.io.StringWriter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Pure-JVM DLNA SOAP/DIDL-Lite XML writer extracted from the Android DLNA control layer
 * (continuation 87). Nested DIDL is serialized and escaped exactly once by SOAP.
 */
public final class DlnaSoapPolicy191 {
    private DlnaSoapPolicy191() { }

    private static String xml(Document d) throws Exception {
        Transformer t = TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        StringWriter w = new StringWriter();
        t.transform(new DOMSource(d), new StreamResult(w));
        return w.toString();
    }

    private static Element add(Document d, Element p, String name, String text) {
        Element e = d.createElement(name);
        if (text != null) e.setTextContent(text);
        p.appendChild(e);
        return e;
    }

    public static String action(String service, String action, Map<String, String> args) {
        if (service == null || !service.matches("urn:[A-Za-z0-9:_\\.-]+")
                || action == null || !action.matches("[A-Za-z][A-Za-z0-9_]{0,63}")) {
            throw new IllegalArgumentException("Invalid service/action");
        }
        try {
            Document d = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element envelope = d.createElementNS("http://schemas.xmlsoap.org/soap/envelope/", "s:Envelope");
            envelope.setAttribute("xmlns:s", "http://schemas.xmlsoap.org/soap/envelope/");
            envelope.setAttribute("s:encodingStyle", "http://schemas.xmlsoap.org/soap/encoding/");
            d.appendChild(envelope);
            Element body = d.createElementNS("http://schemas.xmlsoap.org/soap/envelope/", "s:Body");
            envelope.appendChild(body);
            Element command = d.createElementNS(service, "u:" + action);
            body.appendChild(command);
            for (Map.Entry<String, String> e : args.entrySet()) {
                if (!e.getKey().matches("[A-Za-z][A-Za-z0-9_]*")) {
                    throw new IllegalArgumentException();
                }
                add(d, command, e.getKey(), e.getValue());
            }
            return xml(d);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot serialize SOAP", e);
        }
    }

    public static String metadata(String url, String title, String mime) {
        try {
            Document d = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = d.createElementNS("urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/", "DIDL-Lite");
            root.setAttribute("xmlns", "urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/");
            root.setAttribute("xmlns:dc", "http://purl.org/dc/elements/1.1/");
            root.setAttribute("xmlns:upnp", "urn:schemas-upnp-org:metadata-1-0/upnp/");
            d.appendChild(root);
            Element item = add(d, root, "item", null);
            item.setAttribute("id", "0");
            item.setAttribute("parentID", "0");
            item.setAttribute("restricted", "1");
            Element name = d.createElementNS("http://purl.org/dc/elements/1.1/", "dc:title");
            name.setTextContent(title);
            item.appendChild(name);
            Element kind = d.createElementNS("urn:schemas-upnp-org:metadata-1-0/upnp/", "upnp:class");
            kind.setTextContent(mime.startsWith("audio/") ? "object.item.audioItem" : "object.item.videoItem");
            item.appendChild(kind);
            Element res = add(d, item, "res", url);
            res.setAttribute("protocolInfo", "http-get:*:" + mime + ":*");
            return xml(d);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot serialize DIDL", e);
        }
    }

    public static String setUri(String service, String url, String title, String mime, boolean withMetadata) {
        Map<String, String> args = new LinkedHashMap<>();
        args.put("InstanceID", "0");
        args.put("CurrentURI", url);
        args.put("CurrentURIMetaData", withMetadata ? metadata(url, title, mime) : "");
        return action(service, "SetAVTransportURI", args);
    }

    public static String simple(String service, String command, boolean speed) {
        Map<String, String> args = new LinkedHashMap<>();
        args.put("InstanceID", "0");
        if (speed) args.put("Speed", "1");
        return action(service, command, args);
    }
}
