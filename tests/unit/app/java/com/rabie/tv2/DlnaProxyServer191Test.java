package com.rabie.tv2;

import com.rabie.tv2.features.dlna.live.DlnaProxyServer191;
import org.junit.Test;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.features.login.*;
import com.rabie.tv2.domain.account.*;

public class DlnaProxyServer191Test {
    private DlnaProxyServer191 proxy() { return new DlnaProxyServer191(0, 0, error -> {}); }
    @Test public void initialStateAndUrlAreEmpty() {
        DlnaProxyServer191 p = proxy(); assertEquals(0, p.getPort()); assertFalse(p.isRunning()); assertEquals("", p.url("http://media", "192.168.1.2")); p.stop();
    }
    @Test public void startReusesExistingListenerRatherThanChangingHandler() throws Exception {
        DlnaProxyServer191 p = proxy();
        try {
            int port = p.start(client -> client.getOutputStream().write(17));
            assertTrue(port > 0); assertEquals(port, p.start(client -> fail("Must retain active handler")));
            try (Socket client = new Socket("127.0.0.1", port)) { client.setSoTimeout(2000); assertEquals(17, client.getInputStream().read()); assertEquals(-1, client.getInputStream().read()); }
        } finally { p.stop(); }
    }
    @Test public void stopClosesListenerClearsStateAndAllowsRestart() throws Exception {
        DlnaProxyServer191 p = proxy();
        try {
            p.start(client -> {}); p.stop(); p.stop(); assertFalse(p.isRunning()); assertEquals(0, p.getPort());
            assertTrue(p.start(client -> {}) > 0); assertTrue(p.isRunning());
        } finally { p.stop(); }
    }
    @Test public void busyRangeReturnsZeroWithoutRunning() throws Exception {
        try (ServerSocket blocker = new ServerSocket(0)) {
            DlnaProxyServer191 p = new DlnaProxyServer191(blocker.getLocalPort(), blocker.getLocalPort(), error -> {});
            try { assertEquals(0, p.start(client -> {})); assertFalse(p.isRunning()); assertEquals(0, p.getPort()); }
            finally { p.stop(); }
        }
    }
    @Test public void urlPreservesLegacyEncodingAndRequiresLanIp() throws Exception {
        DlnaProxyServer191 p = proxy();
        try {
            int port = p.start(client -> {});
            assertEquals("", p.url("http://media/a", ""));
            assertEquals("http://192.168.1.2:" + port + "/ts?u=http%3A%2F%2Fmedia%2Fa%3Fx%3D1%26y%3D2", p.url("http://media/a?x=1&y=2", "192.168.1.2"));
            p.stop(); assertEquals("", p.url("http://media", "192.168.1.2"));
        } finally { p.stop(); }
    }
    @Test public void handlerFailureClosesClientWithoutKillingListener() throws Exception {
        CountDownLatch entered = new CountDownLatch(1); AtomicInteger requests = new AtomicInteger();
        DlnaProxyServer191 p = proxy();
        try {
            int port = p.start(client -> { requests.incrementAndGet(); entered.countDown(); throw new java.io.IOException("handler failed"); });
            try (Socket client = new Socket("127.0.0.1", port)) { client.setSoTimeout(2000); assertTrue(entered.await(2, TimeUnit.SECONDS)); assertEquals(-1, client.getInputStream().read()); }
            assertTrue(p.isRunning()); assertEquals(1, requests.get());
        } finally { p.stop(); }
    }
    @Test public void stopClosesEstablishedClientAndInterruptsWorker() throws Exception {
        DlnaProxyServer191 p = proxy(); CountDownLatch entered = new CountDownLatch(1), finished = new CountDownLatch(1);
        int port = p.start(client -> { entered.countDown(); try { Thread.sleep(30000); } finally { finished.countDown(); } });
        try (Socket client = new Socket("127.0.0.1", port)) {
            client.setSoTimeout(2000); assertTrue(entered.await(2, TimeUnit.SECONDS)); p.stop();
            assertEquals(-1, client.getInputStream().read()); assertTrue(finished.await(2, TimeUnit.SECONDS));
        } finally { p.stop(); }
    }
    private static class Connection extends HttpURLConnection {
        final CountDownLatch disconnected = new CountDownLatch(1);
        Connection() throws Exception { super(new URL("http://localhost/")); }
        public void disconnect() { disconnected.countDown(); }
        public boolean usingProxy() { return false; }
        public void connect() { }
    }
    @Test public void stopDisconnectsRegisteredUpstream() throws Exception {
        DlnaProxyServer191 p = proxy(); Connection upstream = new Connection(); CountDownLatch entered = new CountDownLatch(1);
        int port = p.start(client -> { DlnaProxyServer191.track(upstream); entered.countDown(); Thread.sleep(30000); });
        try (Socket client = new Socket("127.0.0.1", port)) {
            assertTrue(entered.await(2, TimeUnit.SECONDS)); p.stop(); assertTrue(upstream.disconnected.await(2, TimeUnit.SECONDS));
        } finally { p.stop(); }
    }
    @Test public void handlerCompletionClosesForgottenUpstream() throws Exception {
        DlnaProxyServer191 p = proxy(); Connection upstream = new Connection();
        int port = p.start(client -> DlnaProxyServer191.track(upstream));
        try (Socket client = new Socket("127.0.0.1", port)) { assertTrue(upstream.disconnected.await(2, TimeUnit.SECONDS)); }
        finally { p.stop(); }
    }
    @Test public void oldWorkerCannotAttachUpstreamAfterStopAndRestart() throws Exception {
        DlnaProxyServer191 p = proxy(); Connection upstream = new Connection(); CountDownLatch entered = new CountDownLatch(1), resume = new CountDownLatch(1), finished = new CountDownLatch(1);
        int port = p.start(client -> {
            entered.countDown();
            while (true) { try { resume.await(); break; } catch (InterruptedException expected) { } }
            try { DlnaProxyServer191.track(upstream); fail("Late attach must fail"); }
            catch (java.io.InterruptedIOException expected) { finished.countDown(); }
        });
        try (Socket client = new Socket("127.0.0.1", port)) {
            assertTrue(entered.await(2, TimeUnit.SECONDS)); p.stop(); assertTrue(p.start(c -> c.getOutputStream().write(42)) > 0);
            resume.countDown(); assertTrue(finished.await(2, TimeUnit.SECONDS)); assertTrue(upstream.disconnected.await(2, TimeUnit.SECONDS));
            try (Socket next = new Socket("127.0.0.1", p.getPort())) { next.setSoTimeout(2000); assertEquals(42, next.getInputStream().read()); }
        } finally { resume.countDown(); p.stop(); }
    }
    @Test public void explicitNewMediaReplacesHandlerWithoutChangingPublicPort() throws Exception {
        DlnaProxyServer191 p = proxy(); CountDownLatch entered = new CountDownLatch(1), finished = new CountDownLatch(1);
        int port = p.start(client -> { entered.countDown(); try { Thread.sleep(30000); } finally { finished.countDown(); } });
        try (Socket old = new Socket("127.0.0.1", port)) {
            old.setSoTimeout(2000); assertTrue(entered.await(2, TimeUnit.SECONDS));
            assertEquals(port, p.replaceHandler(client -> client.getOutputStream().write(93)));
            assertEquals(-1, old.getInputStream().read()); assertTrue(finished.await(2, TimeUnit.SECONDS));
            try (Socket next = new Socket("127.0.0.1", port)) { next.setSoTimeout(2000); assertEquals(93, next.getInputStream().read()); }
        } finally { p.stop(); }
    }
}
