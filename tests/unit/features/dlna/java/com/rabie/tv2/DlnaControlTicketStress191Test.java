package com.rabie.tv2;

import static org.junit.Assert.*;

import com.rabie.tv2.features.dlna.control.DlnaControlTransport191;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import com.rabie.tv2.core.common.memory.*;

/**
 * Direct (non-relay) DLNA command-ticket suite: A to B to A replacement, late completion,
 * cancellation while blocked, and fault-code ownership. Local cancellation can interrupt local I/O
 * but cannot undo a command the receiver already accepted; these tests assert only local behaviour.
 */
public class DlnaControlTicketStress191Test {
    /** Scriptable connection; the response phase can block until released or disconnected. */
    static class Conn extends HttpURLConnection {
        final CountDownLatch entered = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        volatile boolean disconnected, blockResponse;
        int status = 200;
        String fault = "";
        Conn() throws Exception { super(new URL("http://renderer/control")); }
        public void connect() {}
        public boolean usingProxy() { return false; }
        public void disconnect() { disconnected = true; release.countDown(); }
        public void setRequestProperty(String k, String v) {}
        public OutputStream getOutputStream() { return new ByteArrayOutputStream(); }
        public int getResponseCode() throws IOException {
            entered.countDown();
            if (blockResponse) {
                try { release.await(5, TimeUnit.SECONDS); } catch (InterruptedException e) { throw new IOException(e); }
                if (disconnected) throw new IOException("disconnected while blocked");
            }
            return status;
        }
        public InputStream getInputStream() throws IOException {
            if (status >= 400) throw new IOException("HTTP error");
            return new ByteArrayInputStream(new byte[0]);
        }
        public InputStream getErrorStream() {
            return new ByteArrayInputStream(fault.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static DlnaControlTransport191 transportOf(Conn... queue) {
        final AtomicInteger next = new AtomicInteger();
        return new DlnaControlTransport191(url -> queue[Math.min(next.getAndIncrement(), queue.length - 1)], e -> {});
    }

    @Test public void staleTicketIsRejectedBeforeAnyConnectionIsOpened() throws Exception {
        final AtomicInteger opened = new AtomicInteger();
        DlnaControlTransport191 t = new DlnaControlTransport191(url -> { opened.incrementAndGet(); return new Conn(); }, e -> {});
        long a = t.beginCommand();
        t.beginCommand();
        assertEquals(-1, t.post(a, "http://renderer/control", "Play", "<x/>"));
        assertEquals(0, opened.get());
    }

    @Test public void aThenBThenAGivesFreshTicketThatOldAcannotReuse() throws Exception {
        DlnaControlTransport191 t = transportOf(new Conn());
        long a1 = t.beginCommand();
        long b = t.beginCommand();
        long a2 = t.beginCommand();
        assertTrue(a1 != a2 && a1 != b && b != a2);
        assertFalse(t.isCurrentCommand(a1));
        assertFalse(t.isCurrentCommand(b));
        assertTrue(t.isCurrentCommand(a2));
        assertEquals(-1, t.post(a1, "http://renderer/control", "Play", "<x/>"));
        assertEquals(200, t.post(a2, "http://renderer/control", "Play", "<x/>"));
    }

    @Test public void newCommandWhileFirstIsBlockedDisconnectsItAndFirstReportsMinusOne() throws Exception {
        final Conn first = new Conn();
        first.blockResponse = true;
        final DlnaControlTransport191 t = transportOf(first, new Conn());
        final long a = t.beginCommand();
        final int[] result = {Integer.MIN_VALUE};
        Thread worker = new Thread(() -> result[0] = t.post(a, "http://renderer/control", "SetAVTransportURI", "<x/>"));
        worker.start();
        assertTrue(first.entered.await(3, TimeUnit.SECONDS));
        long b = t.beginCommand();
        worker.join(4000);
        assertFalse("blocked worker must be released by the replacing command", worker.isAlive());
        assertTrue(first.disconnected);
        assertEquals(-1, result[0]);
        assertEquals(200, t.post(b, "http://renderer/control", "Play", "<x/>"));
    }

    @Test public void cancelCommandWhileBlockedReleasesWorkerAndPoisonsTicket() throws Exception {
        final Conn c = new Conn();
        c.blockResponse = true;
        final DlnaControlTransport191 t = transportOf(c);
        final long a = t.beginCommand();
        final int[] result = {Integer.MIN_VALUE};
        Thread worker = new Thread(() -> result[0] = t.post(a, "http://renderer/control", "Stop", "<x/>"));
        worker.start();
        assertTrue(c.entered.await(3, TimeUnit.SECONDS));
        t.cancelCommand();
        worker.join(4000);
        assertFalse(worker.isAlive());
        assertEquals(-1, result[0]);
        assertFalse(t.isCurrentCommand(a));
    }

    @Test public void staleFaultCodeDoesNotOverwriteNewerCommandState() throws Exception {
        final Conn failing = new Conn();
        failing.status = 500;
        failing.fault = "<errorCode>718</errorCode>";
        failing.blockResponse = true;
        final DlnaControlTransport191 t = transportOf(failing);
        final long a = t.beginCommand();
        final int[] result = {Integer.MIN_VALUE};
        Thread worker = new Thread(() -> result[0] = t.post(a, "http://renderer/control", "Play", "<x/>"));
        worker.start();
        assertTrue(failing.entered.await(3, TimeUnit.SECONDS));
        t.beginCommand();
        worker.join(4000);
        assertEquals(-1, result[0]);
        assertEquals("a replaced command must not publish its fault code", 0, t.getLastError());
    }

    @Test public void currentCommandFaultCodeIsPublishedWithStatus() throws Exception {
        Conn failing = new Conn();
        failing.status = 500;
        failing.fault = "<s:Fault><errorCode>701</errorCode></s:Fault>";
        DlnaControlTransport191 t = transportOf(failing);
        long a = t.beginCommand();
        assertEquals(500, t.post(a, "http://renderer/control", "Play", "<x/>"));
        assertEquals(701, t.getLastError());
    }

    @Test public void repeatedReplacementNeverLeavesAConnectionActive() throws Exception {
        Conn[] conns = new Conn[25];
        for (int i = 0; i < conns.length; i++) conns[i] = new Conn();
        DlnaControlTransport191 t = transportOf(conns);
        for (int i = 0; i < conns.length; i++) {
            long ticket = t.beginCommand();
            assertEquals(200, t.post(ticket, "http://renderer/control", "Play", "<x/>"));
            assertTrue("each finished command disconnects its own connection", conns[i].disconnected);
        }
        t.cancelCommand();
        t.cancelCommand();
    }

    @Test public void lastActionIsOnlyRecordedForTheCurrentTicket() throws Exception {
        DlnaControlTransport191 t = transportOf(new Conn());
        long a = t.beginCommand();
        t.beginCommand();
        t.post(a, "http://renderer/control", "StaleAction", "<x/>");
        assertEquals("", t.getLastAction());
    }

    @Test public void openFailureReturnsMinusOneWithoutRetry() throws Exception {
        final AtomicInteger attempts = new AtomicInteger();
        DlnaControlTransport191 t = new DlnaControlTransport191(url -> { attempts.incrementAndGet(); throw new IOException("refused"); }, e -> {});
        long a = t.beginCommand();
        assertEquals(-1, t.post(a, "http://renderer/control", "Play", "<x/>"));
        assertEquals(1, attempts.get());
    }
}
