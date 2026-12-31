package com.rabie.tv2.domain.dlna;

import java.io.StringWriter;
import java.net.URL;
import java.util.Locale;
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
 * Pure-JVM DLNA movie SOAP/DIDL-Lite XML and media MIME/DLNA-features policy
 * extracted from MovieXml174 and MovieRelay174 (continuation 91).
 */
public final class MovieXmlPolicy191 {
    private MovieXmlPolicy191() { }

    public static String features(boolean range) {
        return "DLNA.ORG_OP=" + (range ? "01" : "00")
                + ";DLNA.ORG_CI=0;DLNA.ORG_FLAGS=01700000000000000000000000000000";
    }

    public static String contentType(String upstream, String fallback) {
        if (upstream == null || upstream.trim().isEmpty()) return fallback;
        String type = upstream.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        if (type.equals("application/octet-stream") || type.startsWith("text/")) return fallback;
        if (type.equals("video/mkv")) return "video/x-matroska";
        if (type.equals("video/x-m4v")) return "video/mp4";
        return type;
    }

    public static String mime(String source) {
        String p;
        try {
            p = new URL(source).getPath().toLowerCase(Locale.ROOT);
        } catch (Exception e) {
            p = source.toLowerCase(Locale.ROOT);
        }
        if (p.endsWith(".m3u8")) return "application/vnd.apple.mpegurl";
        if (p.endsWith(".mp4") || p.endsWith(".m4v")) return "video/mp4";
        if (p.endsWith(".mkv")) return "video/x-matroska";
        if (p.endsWith(".ts")) return "video/mp2t";
        if (p.endsWith(".avi")) return "video/x-msvideo";
        if (p.endsWith(".webm")) return "video/webm";
        return "application/octet-stream";
    }

    public static String extension(String m) {
        if (m.contains("mpegurl")) return ".m3u8";
        if (m.equals("video/mp4")) return ".mp4";
        if (m.equals("video/x-matroska")) return ".mkv";
        if (m.equals("video/mp2t")) return ".ts";
        if (m.equals("video/webm")) return ".webm";
        return ".bin";
    }

    private static String xml(Document d) throws Exception {
        Transformer t = TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        StringWriter w = new StringWriter();
        t.transform(new DOMSource(d), new StreamResult(w));
        return w.toString();
    }

    private static Element child(Document d, Element p, String ns, String name, String text) {
        Element e = d.createElementNS(ns, name);
        if (text != null) e.setTextContent(text);
        p.appendChild(e);
        return e;
    }

    public static String soap(String service, String action, Map<String, String> args) throws Exception {
        String ns = "http://schemas.xmlsoap.org/soap/envelope/";
        Document d = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element root = d.createElementNS(ns, "s:Envelope");
        root.setAttributeNS(ns, "s:encodingStyle", "http://schemas.xmlsoap.org/soap/encoding/");
        d.appendChild(root);
        Element b = child(d, root, ns, "s:Body", null);
        Element a = child(d, b, service, "u:" + action, null);
        for (Map.Entry<String, String> x : args.entrySet()) {
            child(d, a, null, x.getKey(), x.getValue());
        }
        return xml(d);
    }

    public static String metadata(String title, String url, String mime, long size, boolean range) throws Exception {
        String ns = "urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/";
        Document d = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element root = d.createElementNS(ns, "DIDL-Lite");
        d.appendChild(root);
        Element item = child(d, root, ns, "item", null);
        item.setAttribute("id", "0");
        item.setAttribute("parentID", "0");
        item.setAttribute("restricted", "1");
        child(d, item, "http://purl.org/dc/elements/1.1/", "dc:title", title);
        child(d, item, "urn:schemas-upnp-org:metadata-1-0/upnp/", "upnp:class", "object.item.videoItem");
        Element res = child(d, item, ns, "res", url);
        res.setAttribute("protocolInfo", "http-get:*:" + mime + ":" + features(range));
        if (size >= 0) res.setAttribute("size", Long.toString(size));
        return xml(d);
    }
}
