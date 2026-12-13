package com.rabie.tv2.features.dlna.movie;
import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.HttpURLConnection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

/** Owns one movie-relay generation and every blocking resource created by it. */
public final class MovieRelaySession191 implements AutoCloseable {
    public interface Handler { void serve(MovieRelaySession191 owner, Socket socket); }

    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final Set<Socket> clients = java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Set<HttpURLConnection> upstream = java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Set<Closeable> streams = java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Set<HttpURLConnection> commands = java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Set<Closeable> commandStreams = java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final ThreadPoolExecutor workers = new ThreadPoolExecutor(
            4, 4, 20, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(8),
            r -> { Thread t = new Thread(r, "movie-relay-session"); t.setDaemon(true); return t; },
            new ThreadPoolExecutor.AbortPolicy());
    private volatile ServerSocket listener;
    private volatile Thread acceptThread;
    private final String localBase;

    private MovieRelaySession191(String localBase) { this.localBase = localBase; }

    public static MovieRelaySession191 start(String ip, Handler handler) throws IOException {
        ServerSocket server = new ServerSocket(0);
        MovieRelaySession191 session = null;
        try {
            MovieRelaySession191 created = new MovieRelaySession191("http://" + ip + ":" + server.getLocalPort());
            session = created;
            created.listener = server;
            Thread accept = new Thread(() -> created.acceptLoop(handler), "movie-relay-listener");
            accept.setDaemon(true);
            created.acceptThread = accept;
            accept.start();
            return created;
        } catch (RuntimeException | Error failure) {
            if (session != null) session.close(); else closeQuietly(server);
            throw failure;
        }
    }

    public String baseUrl() { return localBase; }
    public boolean isOpen() { return !closed.get(); }

    private void acceptLoop(Handler handler) {
        while (isOpen()) {
            Socket socket = null;
            try {
                socket = listener.accept();
                if (!track(socket)) break;
                final Socket accepted = socket;
                workers.execute(() -> {
                    try { if (isOpen()) handler.serve(this, accepted); }
                    finally { untrack(accepted); closeQuietly(accepted); }
                });
            } catch (IOException failure) {
                closeQuietly(socket);
                if (isOpen()) close();
                break;
            } catch (RejectedExecutionException rejected) {
                untrack(socket); closeQuietly(socket);
            }
        }
    }

    public boolean track(Socket socket) {
        if (socket == null || !isOpen()) { closeQuietly(socket); return false; }
        clients.add(socket);
        if (!isOpen() && clients.remove(socket)) { closeQuietly(socket); return false; }
        return true;
    }
    public void untrack(Socket socket) { if (socket != null) clients.remove(socket); }

    public boolean track(HttpURLConnection connection) {
        if (connection == null || !isOpen()) { if (connection != null) connection.disconnect(); return false; }
        upstream.add(connection);
        if (!isOpen() && upstream.remove(connection)) { connection.disconnect(); return false; }
        return true;
    }
    public void untrack(HttpURLConnection connection) { if (connection != null) upstream.remove(connection); }

    public boolean track(Closeable stream) {
        if (stream == null || !isOpen()) { closeQuietly(stream); return false; }
        streams.add(stream);
        if (!isOpen() && streams.remove(stream)) { closeQuietly(stream); return false; }
        return true;
    }
    public void untrack(Closeable stream) { if (stream != null) streams.remove(stream); }


    public boolean trackCommand(HttpURLConnection connection) {
        if (connection == null || !isOpen()) { if (connection != null) connection.disconnect(); return false; }
        commands.add(connection);
        if (!isOpen() && commands.remove(connection)) { connection.disconnect(); return false; }
        return true;
    }
    public void untrackCommand(HttpURLConnection connection) { if (connection != null) commands.remove(connection); }
    public boolean trackCommand(Closeable stream) {
        if (stream == null || !isOpen()) { closeQuietly(stream); return false; }
        commandStreams.add(stream);
        if (!isOpen() && commandStreams.remove(stream)) { closeQuietly(stream); return false; }
        return true;
    }
    public void untrackCommand(Closeable stream) { if (stream != null) commandStreams.remove(stream); }
    public void cancelCommands() {
        for (Closeable stream : commandStreams) closeQuietly(stream);
        commandStreams.clear();
        for (HttpURLConnection connection : commands) connection.disconnect();
        commands.clear();
    }

    @Override public void close() {
        if (!closed.compareAndSet(false, true)) return;
        closeQuietly(listener);
        Thread accept = acceptThread;
        if (accept != null) accept.interrupt();
        for (Socket socket : clients) closeQuietly(socket);
        clients.clear();
        cancelCommands();
        for (Closeable stream : streams) closeQuietly(stream);
        streams.clear();
        for (HttpURLConnection connection : upstream) connection.disconnect();
        upstream.clear();
        workers.shutdownNow();
    }

    private static void closeQuietly(Closeable closeable) {
        if (closeable != null) try { closeable.close(); } catch (IOException ignored) { }
    }
    private static void closeQuietly(Socket socket) { closeQuietly((Closeable) socket); }
    private static void closeQuietly(ServerSocket socket) { closeQuietly((Closeable) socket); }
}
