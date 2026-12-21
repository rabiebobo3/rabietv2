package com.rabie.tv2.features.dlna.live;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.*;
import java.util.*;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.features.main.runtime.*;

/** Owns one listener generation, its downstream clients, workers and registered upstreams. */
public final class DlnaProxyServer191 {
    public interface Handler { void serve(Socket client) throws Exception; }
    public interface Diagnostics { void swallowed(Exception error); }
    private static final ThreadLocal<Client> CURRENT = new ThreadLocal<>();
    private final int firstPort, lastPort;
    private final Diagnostics diagnostics;
    private final Set<Client> clients = new HashSet<>();
    private ServerSocket listener;
    private Handler listenerHandler;
    private int port;

    private static final class Client {
        final Socket socket;
        final Set<HttpURLConnection> upstreams = Collections.newSetFromMap(new IdentityHashMap<>());
        volatile boolean cancelled;
        Thread worker;
        Client(Socket socket) { this.socket = socket; }
        synchronized void add(HttpURLConnection connection) throws IOException {
            if (cancelled) { connection.disconnect(); throw new InterruptedIOException("DLNA stopped"); }
            upstreams.add(connection);
        }
        synchronized void remove(HttpURLConnection connection) { upstreams.remove(connection); }
        void close() {
            List<HttpURLConnection> owned;
            synchronized (this) { cancelled = true; owned = new ArrayList<>(upstreams); upstreams.clear(); }
            if (worker != null && worker != Thread.currentThread()) worker.interrupt();
            try { socket.close(); } catch (IOException ignored) { }
            for (HttpURLConnection connection : owned) { try { connection.disconnect(); } catch (Exception ignored) { } }
        }
    }
    /** Register before connect/read, so stop can disconnect a blocked upstream too. */
    public static HttpURLConnection track(HttpURLConnection connection) throws IOException {
        Client client = CURRENT.get();
        if (client != null) client.add(connection);
        return connection;
    }
    public static void release(HttpURLConnection connection) {
        Client client = CURRENT.get();
        if (client != null) client.remove(connection);
        connection.disconnect();
    }
    public static boolean cancelled() {
        Client client = CURRENT.get();
        return Thread.currentThread().isInterrupted() || (client != null && client.cancelled);
    }
    public DlnaProxyServer191(Diagnostics diagnostics) { this(8012, 8022, diagnostics); }
    public DlnaProxyServer191(int firstPort, int lastPort, Diagnostics diagnostics) {
        if (firstPort < 0 || lastPort > 65535 || firstPort > lastPort) throw new IllegalArgumentException("Invalid port range");
        this.firstPort = firstPort; this.lastPort = lastPort; this.diagnostics = diagnostics;
    }
    public synchronized int getPort() { return port; }
    public synchronized boolean isRunning() { return listener != null && !listener.isClosed() && port > 0; }
    public synchronized int start(Handler handler) {
        if (isRunning()) return port;
        ServerSocket bound = null;
        for (int candidate = firstPort; candidate <= lastPort; candidate++) {
            try { bound = new ServerSocket(candidate); break; }
            catch (IOException unavailable) { diagnostics.swallowed(unavailable); }
        }
        if (bound == null) return 0;
        final ServerSocket socket = bound;
        listener = socket; listenerHandler = handler; port = socket.getLocalPort();
        new Thread(() -> {
            try {
                while (!socket.isClosed()) {
                    Socket accepted = socket.accept();
                    Client client = new Client(accepted);
                    synchronized (DlnaProxyServer191.this) {
                        if (listener != socket || socket.isClosed()) { client.close(); continue; }
                        final Handler selectedHandler = listenerHandler;
                        clients.add(client);
                        client.worker = new Thread(() -> {
                            CURRENT.set(client);
                            try { if (!client.cancelled) selectedHandler.serve(client.socket); }
                            catch (Exception error) { if (!client.cancelled) diagnostics.swallowed(error); }
                            finally {
                                client.close(); CURRENT.remove();
                                synchronized (DlnaProxyServer191.this) { clients.remove(client); }
                            }
                        }, "dlna-proxy-client");
                        client.worker.start();
                    }
                }
            } catch (Exception error) { if (!socket.isClosed()) diagnostics.swallowed(error); }
        }, "dlna-proxy-accept").start();
        return port;
    }
    /** Explicit new media ownership: keep the public port, replace captured credentials,
     * and retire streams owned by the previous handler. start() remains idempotent. */
    public int replaceHandler(Handler handler) {
        List<Client> previous;
        int activePort;
        synchronized (this) {
            if (!isRunning()) return start(handler);
            listenerHandler = handler; activePort = port;
            previous = new ArrayList<>(clients); clients.clear();
        }
        for (Client client : previous) client.close();
        return activePort;
    }
    public void stop() {
        List<Client> owned;
        synchronized (this) {
            try { if (listener != null) listener.close(); }
            catch (IOException error) { diagnostics.swallowed(error); }
            finally { listener = null; listenerHandler = null; port = 0; }
            owned = new ArrayList<>(clients); clients.clear();
        }
        // Never disconnect network streams while holding the listener monitor.
        for (Client client : owned) client.close();
    }
    public synchronized String url(String mediaUrl, String lanIp) {
        if (lanIp.isEmpty() || !isRunning()) return "";
        try { return "http://" + lanIp + ":" + port + "/ts?u=" + URLEncoder.encode(mediaUrl, "UTF-8"); }
        catch (Exception error) { diagnostics.swallowed(error); return ""; }
    }
}
