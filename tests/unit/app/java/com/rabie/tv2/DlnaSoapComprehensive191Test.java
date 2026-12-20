package com.rabie.tv2;

import static org.junit.Assert.*;

import java.io.StringReader;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import com.rabie.tv2.features.dlna.control.DlnaEndpoint162;
import com.rabie.tv2.features.dlna.control.DlnaSoap163;
import com.rabie.tv2.features.login.*;
import com.rabie.tv2.features.sources.m3u.*;

/**
 * Pure-JVM contract tests for the DLNA/UPnP SOAP writer and the AVTransport endpoint resolver.
 * They complement DlnaSoap163Test / DlnaEndpoint162Test: envelope structure, validation limits,
 * injection resistance, argument order, DIDL typing and description-document hardening.
 * No Android classes are used, so they also run under the plain JVM unit-test task.
 */
public class DlnaSoapComprehensive191Test {
    private static final String SERVICE = "urn:schemas-upnp-org:service:AVTransport:1";
    private static final String SOAP_NS = "http://schemas.xmlsoap.org/soap/envelope/";

    private static Document parse(String xml) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        return f.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    private static Element firstChildElement(Node parent) {
        for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element) return (Element) n;
        }
        return null;
    }

    // ---------------------------------------------------------------- envelope structure

    @Test public void envelopeHasSoapRootBodyAndServiceNamespacedCommand() throws Exception {
        Document d = parse(DlnaSoap163.simple(SERVICE, "Stop", false));
        Element root = d.getDocumentElement();
        assertEquals(SOAP_NS, root.getNamespaceURI());
        assertEquals("Envelope", root.getLocalName());
        assertEquals("http://schemas.xmlsoap.org/soap/encoding/",
                root.getAttributeNS(SOAP_NS, "encodingStyle"));
        Element body = firstChildElement(root);
        assertEquals("Body", body.getLocalName());
        assertEquals(SOAP_NS, body.getNamespaceURI());
        Element command = firstChildElement(body);
        assertEquals("Stop", command.getLocalName());
        assertEquals(SERVICE, command.getNamespaceURI());
    }

    @Test public void declarationIsPresentAndUtf8() {
        String xml = DlnaSoap163.simple(SERVICE, "Pause", false);
        assertTrue(xml.startsWith("<?xml"));
        assertTrue(xml.toLowerCase().contains("utf-8"));
    }

    @Test public void instanceIdIsAlwaysFirstArgument() throws Exception {
        Document d = parse(DlnaSoap163.simple(SERVICE, "Play", true));
        Element command = firstChildElement(firstChildElement(d.getDocumentElement()));
        assertEquals("InstanceID", firstChildElement(command).getLocalName());
        assertEquals("0", firstChildElement(command).getTextContent());
    }

    @Test public void argumentOrderIsPreserved() throws Exception {
        Map<String, String> args = new LinkedHashMap<>();
        args.put("Zeta", "1"); args.put("Alpha", "2"); args.put("Mid", "3");
        Document d = parse(DlnaSoap163.action(SERVICE, "Seek", args));
        Element command = firstChildElement(firstChildElement(d.getDocumentElement()));
        NodeList kids = command.getChildNodes();
        StringBuilder order = new StringBuilder();
        for (int i = 0; i < kids.getLength(); i++) {
            if (kids.item(i) instanceof Element) order.append(((Element) kids.item(i)).getLocalName()).append(',');
        }
        assertEquals("Zeta,Alpha,Mid,", order.toString());
    }

    @Test public void emptyArgumentMapProducesCommandWithoutChildren() throws Exception {
        Document d = parse(DlnaSoap163.action(SERVICE, "GetTransportInfo", new LinkedHashMap<String, String>()));
        Element command = firstChildElement(firstChildElement(d.getDocumentElement()));
        assertNull(firstChildElement(command));
    }

    @Test public void nullArgumentValueBecomesEmptyElement() throws Exception {
        Map<String, String> args = new LinkedHashMap<>();
        args.put("CurrentURIMetaData", null);
        Document d = parse(DlnaSoap163.action(SERVICE, "SetAVTransportURI", args));
        assertEquals("", d.getElementsByTagName("CurrentURIMetaData").item(0).getTextContent());
    }

    // ---------------------------------------------------------------- validation limits

    @Test(expected = IllegalArgumentException.class) public void rejectsNullService() {
        DlnaSoap163.action(null, "Play", new LinkedHashMap<String, String>());
    }

    @Test(expected = IllegalArgumentException.class) public void rejectsNullAction() {
        DlnaSoap163.action(SERVICE, null, new LinkedHashMap<String, String>());
    }

    @Test(expected = IllegalArgumentException.class) public void rejectsServiceWithoutUrnPrefix() {
        DlnaSoap163.simple("http://evil/service", "Play", true);
    }

    @Test(expected = IllegalArgumentException.class) public void rejectsServiceWithSpaceOrQuote() {
        DlnaSoap163.simple("urn:a b\"c", "Play", true);
    }

    @Test(expected = IllegalArgumentException.class) public void rejectsActionStartingWithDigit() {
        DlnaSoap163.simple(SERVICE, "1Play", true);
    }

    @Test(expected = IllegalArgumentException.class) public void rejectsActionWithMarkup() {
        DlnaSoap163.simple(SERVICE, "Play><x", true);
    }

    @Test(expected = IllegalArgumentException.class) public void rejectsEmptyAction() {
        DlnaSoap163.simple(SERVICE, "", true);
    }

    @Test public void actionLengthBoundaryIs64Characters() {
        StringBuilder ok = new StringBuilder("A");
        while (ok.length() < 64) ok.append('b');
        assertNotNull(DlnaSoap163.simple(SERVICE, ok.toString(), false));
        try {
            DlnaSoap163.simple(SERVICE, ok + "c", false);
            fail("65 characters must be rejected");
        } catch (IllegalArgumentException expected) { /* ok */ }
    }

    @Test public void rejectsInvalidArgumentNames() {
        String[] bad = {"1x", "a b", "a>b", "a:b", "", "x\ny"};
        for (String name : bad) {
            Map<String, String> args = new LinkedHashMap<>();
            args.put(name, "v");
            try {
                DlnaSoap163.action(SERVICE, "Play", args);
                fail("argument name must be rejected: [" + name + "]");
            } catch (IllegalArgumentException expected) { /* ok */ }
        }
    }

    // ---------------------------------------------------------------- injection resistance

    @Test public void markupInsideValueStaysText() throws Exception {
        String hostile = "</u:Play><evil attr=\"1\"/>&lt;&amp;";
        Map<String, String> args = new LinkedHashMap<>();
        args.put("CurrentURI", hostile);
        Document d = parse(DlnaSoap163.action(SERVICE, "SetAVTransportURI", args));
        assertEquals(0, d.getElementsByTagName("evil").getLength());
        assertEquals(hostile, d.getElementsByTagName("CurrentURI").item(0).getTextContent());
    }

    @Test public void hostileTitleCannotBreakDidlOrEnvelope() throws Exception {
        String title = "</dc:title><res>http://evil/</res><dc:title>x & ' \" <";
        Document env = parse(DlnaSoap163.setUri(SERVICE, "http://edge/a?x=1&y=2", title, "video/mp4", true));
        Document didl = parse(env.getElementsByTagName("CurrentURIMetaData").item(0).getTextContent());
        assertEquals(1, didl.getElementsByTagName("res").getLength());
        assertEquals("http://edge/a?x=1&y=2", didl.getElementsByTagName("res").item(0).getTextContent());
        assertEquals(title, didl.getElementsByTagName("dc:title").item(0).getTextContent());
    }

    @Test public void arabicAndSupplementaryCharactersRoundTrip() throws Exception {
        String title = "قناة الأخبار \uD83D\uDCFA HD";
        Document env = parse(DlnaSoap163.setUri(SERVICE, "http://edge/live", title, "video/mp2t", true));
        Document didl = parse(env.getElementsByTagName("CurrentURIMetaData").item(0).getTextContent());
        assertEquals(title, didl.getElementsByTagName("dc:title").item(0).getTextContent());
    }

    // ---------------------------------------------------------------- DIDL-Lite typing

    @Test public void audioMimeSelectsAudioItem() throws Exception {
        Document didl = parse(DlnaSoap163.metadata("http://edge/a.mp3", "Song", "audio/mpeg"));
        assertEquals("object.item.audioItem", didl.getElementsByTagName("upnp:class").item(0).getTextContent());
    }

    @Test public void videoMimeSelectsVideoItem() throws Exception {
        Document didl = parse(DlnaSoap163.metadata("http://edge/a.mp4", "Movie", "video/mp4"));
        assertEquals("object.item.videoItem", didl.getElementsByTagName("upnp:class").item(0).getTextContent());
    }

    @Test public void didlRootCarriesRequiredNamespaces() throws Exception {
        Document didl = parse(DlnaSoap163.metadata("http://edge/a", "T", "video/mp4"));
        Element root = didl.getDocumentElement();
        assertEquals("urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/", root.getNamespaceURI());
        assertEquals("http://purl.org/dc/elements/1.1/", root.getAttribute("xmlns:dc"));
        assertEquals("urn:schemas-upnp-org:metadata-1-0/upnp/", root.getAttribute("xmlns:upnp"));
    }

    @Test public void didlItemIsRestrictedRootLevel() throws Exception {
        Element item = (Element) parse(DlnaSoap163.metadata("http://edge/a", "T", "video/mp4"))
                .getElementsByTagName("item").item(0);
        assertEquals("0", item.getAttribute("id"));
        assertEquals("0", item.getAttribute("parentID"));
        assertEquals("1", item.getAttribute("restricted"));
    }

    @Test public void protocolInfoUsesExactMime() throws Exception {
        String[] mimes = {"video/mp4", "video/x-matroska", "video/mp2t", "audio/aac"};
        for (String mime : mimes) {
            Element res = (Element) parse(DlnaSoap163.metadata("http://edge/a", "T", mime))
                    .getElementsByTagName("res").item(0);
            assertEquals("http-get:*:" + mime + ":*", res.getAttribute("protocolInfo"));
        }
    }

    // ---------------------------------------------------------------- endpoint hardening

    private static String description(String control) {
        return "<root xmlns='urn:schemas-upnp-org:device-1-0'><device><friendlyName>TV</friendlyName>"
                + "<serviceList><service><serviceType>" + SERVICE + "</serviceType><controlURL>"
                + control + "</controlURL></service></serviceList></device></root>";
    }

    @Test public void nullOrOversizedDescriptionIsRejected() {
        assertNull(DlnaEndpoint162.parse(null, "http://tv/desc.xml"));
        StringBuilder big = new StringBuilder(description("/av"));
        while (big.length() <= 262144) big.append(' ');
        assertNull(DlnaEndpoint162.parse(big.toString(), "http://tv/desc.xml"));
    }

    @Test public void doctypeIsRejectedCaseInsensitively() {
        assertNull(DlnaEndpoint162.parse("<!doctype root>" + description("/av"), "http://tv/desc.xml"));
        assertNull(DlnaEndpoint162.parse("<!entity x 'y'>" + description("/av"), "http://tv/desc.xml"));
    }

    @Test public void malformedXmlReturnsNullInsteadOfThrowing() {
        assertNull(DlnaEndpoint162.parse("<root><device>", "http://tv/desc.xml"));
        assertNull(DlnaEndpoint162.parse("not xml at all", "http://tv/desc.xml"));
    }

    @Test public void httpsControlIsAccepted() {
        assertEquals("https://tv/av",
                DlnaEndpoint162.resolve("https://tv/desc.xml", "", "/av"));
    }

    @Test public void userInfoAndFragmentControlUrlsAreRejected() {
        assertEquals("", DlnaEndpoint162.resolve("http://tv/desc.xml", "", "http://user:pw@tv/av"));
        assertEquals("", DlnaEndpoint162.resolve("http://tv/desc.xml", "", "/av#frag"));
    }

    @Test public void nonHttpDescriptionOrBlankControlIsRejected() {
        assertEquals("", DlnaEndpoint162.resolve("ftp://tv/desc.xml", "", "/av"));
        assertEquals("", DlnaEndpoint162.resolve("http://tv/desc.xml", "", "   "));
        assertEquals("", DlnaEndpoint162.resolve("not a uri", "", "/av"));
    }

    @Test public void avTransportVersionTwoIsAcceptedButUnversionedIsNot() {
        String v2 = description("/av").replace("AVTransport:1", "AVTransport:2");
        assertNotNull(DlnaEndpoint162.parse(v2, "http://tv/desc.xml"));
        String bare = description("/av").replace("AVTransport:1", "AVTransport");
        assertNull(DlnaEndpoint162.parse(bare, "http://tv/desc.xml"));
    }

    @Test public void firstServiceWithUsableControlWins() {
        String xml = description("/av").replace("<serviceList>",
                "<serviceList><service><serviceType>" + SERVICE + "</serviceType><controlURL></controlURL></service>");
        DlnaEndpoint162.Endpoint endpoint = DlnaEndpoint162.parse(xml, "http://tv/desc.xml");
        assertNotNull(endpoint);
        assertEquals("http://tv/av", endpoint.control);
        assertEquals(SERVICE, endpoint.service);
    }

    @Test public void relativeUrlBaseIsResolvedAgainstDescription() {
        assertEquals("http://tv/base/av",
                DlnaEndpoint162.resolve("http://tv/dir/desc.xml", "/base/", "av"));
    }

    @Test public void friendlyNameComesFromEnclosingDeviceOnly() {
        String xml = "<root xmlns='urn:schemas-upnp-org:device-1-0'><device><friendlyName>Outer</friendlyName>"
                + "<deviceList><device><friendlyName>Inner</friendlyName><serviceList><service><serviceType>"
                + SERVICE + "</serviceType><controlURL>/av</controlURL></service></serviceList></device></deviceList>"
                + "</device></root>";
        assertEquals("Inner", DlnaEndpoint162.parse(xml, "http://tv/desc.xml").name);
    }
}
