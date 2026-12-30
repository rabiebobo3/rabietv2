package com.rabie.tv2;

import com.rabie.tv2.features.dlna.control.DlnaControlTransport191;
import org.junit.Test;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.*;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.domain.account.*;

public class DlnaControlTransport191Test {
    static class Connection extends HttpURLConnection {
        final ByteArrayOutputStream body = new ByteArrayOutputStream();
        final Map<String,String> headers = new HashMap<>();
        int status = 200;
        String fault = "";
        boolean disconnected, outputClosed, inputClosed, errorClosed, failOutput;
        Connection() throws Exception { super(new URL("http://renderer/control")); }
        public void connect() {}
        public boolean usingProxy() { return false; }
        public void disconnect() { disconnected = true; }
        public void setRequestProperty(String key, String value) { headers.put(key, value); }
        public OutputStream getOutputStream() throws IOException {
            if (failOutput) throw new IOException("write failure");
            return new FilterOutputStream(body) { public void close() throws IOException { outputClosed = true; super.close(); } };
        }
        public int getResponseCode() { return status; }
        public InputStream getInputStream() throws IOException {
            if (status >= 400) throw new IOException("HTTP error");
            return new ByteArrayInputStream(new byte[0]) { public void close() { inputClosed = true; } };
        }
        public InputStream getErrorStream() {
            return new ByteArrayInputStream(fault.getBytes(StandardCharsets.UTF_8)) { public void close() { errorClosed = true; } };
        }
    }
    DlnaControlTransport191 transport(Connection connection) {
        return new DlnaControlTransport191(url -> connection, error -> {});
    }
    @Test public void defaultStateIsCompatible() throws Exception {
        DlnaControlTransport191 t = transport(new Connection());
        assertEquals(0, t.getLastError()); assertEquals("", t.getLastAction());
        assertEquals("urn:schemas-upnp-org:service:AVTransport:1", t.getServiceType());
    }
    @Test public void sendsExactSoapHeadersBodyAndTimeouts() throws Exception {
        Connection c = new Connection(); DlnaControlTransport191 t = transport(c);
        t.setServiceType("urn:renderer:2");
        assertEquals(200, t.post("http://renderer/control", "Play", "<body>قناة</body>"));
        assertEquals("POST", c.getRequestMethod()); assertEquals(5000, c.getConnectTimeout()); assertEquals(5000, c.getReadTimeout());
        assertTrue(c.getDoOutput()); assertEquals("close", c.headers.get("Connection"));
        assertEquals("text/xml; charset=\"utf-8\"", c.headers.get("Content-Type"));
        assertEquals("\"urn:renderer:2#Play\"", c.headers.get("SOAPAction"));
        assertEquals("<body>قناة</body>", new String(c.body.toByteArray(), StandardCharsets.UTF_8));
        assertEquals("Play", t.getLastAction()); assertTrue(c.outputClosed && c.inputClosed && c.disconnected);
    }
    @Test public void preservesHttpFaultAndParsesUpnpCode() throws Exception {
        Connection c = new Connection(); c.status = 500; c.fault = "<fault><errorCode> 714 </errorCode></fault>";
        DlnaControlTransport191 t = transport(c);
        assertEquals(500, t.post("url", "SetAVTransportURI", "body"));
        assertEquals(714, t.getLastError()); assertTrue(c.errorClosed && c.disconnected);
    }
    @Test public void malformedNumericCodeBecomesZeroAsBefore() throws Exception {
        Connection c = new Connection(); c.status = 500; c.fault = "<errorCode>bad</errorCode>";
        DlnaControlTransport191 t = transport(c); t.setLastError(701);
        assertEquals(500, t.post("url", "Play", "")); assertEquals(0, t.getLastError());
    }
    @Test public void absentFaultCodeDoesNotClearLegacyError() throws Exception {
        Connection c = new Connection(); c.status = 500; c.fault = "<fault/>";
        DlnaControlTransport191 t = transport(c); t.setLastError(701);
        assertEquals(500, t.post("url", "Play", "")); assertEquals(701, t.getLastError());
    }
    @Test public void successfulRequestDoesNotClearLegacyError() throws Exception {
        DlnaControlTransport191 t = transport(new Connection()); t.setLastError(701);
        assertEquals(200, t.post("url", "Play", "")); assertEquals(701, t.getLastError());
    }
    @Test public void networkFailureReturnsMinusOneAndRecordsAttemptWithoutRetry() {
        int[] attempts = {0};
        DlnaControlTransport191 t = new DlnaControlTransport191(url -> { attempts[0]++; throw new IOException("offline"); }, error -> {});
        assertEquals(-1, t.post("url", "Stop", "")); assertEquals("Stop", t.getLastAction()); assertEquals(1, attempts[0]);
    }
    @Test public void outputFailureDisconnectsAndDoesNotEscape() throws Exception {
        Connection c = new Connection(); c.failOutput = true;
        assertEquals(-1, transport(c).post("url", "Play", "")); assertTrue(c.disconnected);
    }
    @Test public void distinctSessionsDoNotShareDiagnosticState() throws Exception {
        DlnaControlTransport191 first = transport(new Connection()), second = transport(new Connection());
        first.setLastError(714); first.setLastAction("Stop"); first.setServiceType("custom");
        assertEquals(0, second.getLastError()); assertEquals("", second.getLastAction());
        assertEquals("urn:schemas-upnp-org:service:AVTransport:1", second.getServiceType());
    }
    @Test public void cancellingCommandDisconnectsItsInFlightConnection() throws Exception {
        final java.util.concurrent.CountDownLatch entered = new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch released = new java.util.concurrent.CountDownLatch(1);
        Connection c = new Connection() {
            @Override public int getResponseCode() {
                entered.countDown();
                try { released.await(2, java.util.concurrent.TimeUnit.SECONDS); }
                catch (InterruptedException error) { Thread.currentThread().interrupt(); }
                return 200;
            }
            @Override public void disconnect() { super.disconnect(); released.countDown(); }
        };
        DlnaControlTransport191 t = transport(c);
        long ticket = t.beginCommand();
        final int[] result = { 0 };
        Thread worker = new Thread(() -> result[0] = t.post(ticket, "url", "Play", ""));
        worker.start();
        assertTrue(entered.await(1, java.util.concurrent.TimeUnit.SECONDS));
        t.cancelCommand();
        worker.join(2000);
        assertFalse(worker.isAlive()); assertEquals(-1, result[0]); assertTrue(c.disconnected);
    }

    @Test public void closedTransportRejectsNewCommandsWithoutOpeningNetwork() {
        int[] opens = {0};
        DlnaControlTransport191 t = new DlnaControlTransport191(url -> { opens[0]++; return new Connection(); }, error -> {});
        long beforeClose = t.beginCommand();
        t.close();
        assertFalse(t.isCurrentCommand(beforeClose));
        assertTrue(t.isClosed());
        long staleReferenceTicket = t.beginCommand();
        assertEquals(-1, t.post(staleReferenceTicket, "url", "Play", ""));
        assertEquals(0, opens[0]);
        t.close();
        assertTrue(t.isClosed());
    }

    @Test public void newCommandRetiresPreviousConnection() throws Exception {
        // Register a connection by blocking the response phase.
        final java.util.concurrent.CountDownLatch entered = new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
        Connection blocked = new Connection() {
            @Override public int getResponseCode() { entered.countDown(); try { release.await(2, java.util.concurrent.TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } return 200; }
            @Override public void disconnect() { super.disconnect(); release.countDown(); }
        };
        DlnaControlTransport191 active = new DlnaControlTransport191(url -> blocked, error -> {});
        long old = active.beginCommand();
        Thread worker = new Thread(() -> active.post(old, "url", "Play", "")); worker.start();
        assertTrue(entered.await(1, java.util.concurrent.TimeUnit.SECONDS));
        long newer = active.beginCommand(); worker.join(2000);
        assertFalse(worker.isAlive()); assertTrue(blocked.disconnected); assertTrue(active.isCurrentCommand(newer));
    }

}
