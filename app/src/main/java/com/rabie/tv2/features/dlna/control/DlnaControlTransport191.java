package com.rabie.tv2.features.dlna.control;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import com.rabie.tv2.core.memory.*;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.presentation.adapters.*;

/** Owns SOAP control transport and its diagnostic state; has no Android/UI dependency. */
public final class DlnaControlTransport191 {
    public interface Connections { HttpURLConnection open(String url) throws Exception; }
    public interface Diagnostics { void swallowed(Exception error); }
    private final Connections connections;
    private final Diagnostics diagnostics;
    private final java.util.concurrent.atomic.AtomicLong commandRevision = new java.util.concurrent.atomic.AtomicLong();
    private final Object commandLock = new Object();
    private HttpURLConnection activeConnection;
    public long beginCommand() {
        synchronized (commandLock) {
            long ticket = commandRevision.incrementAndGet();
            disconnectActiveLocked();
            return ticket;
        }
    }
    public boolean isCurrentCommand(long ticket) { return commandRevision.get() == ticket; }
    public void cancelCommand() {
        synchronized (commandLock) { commandRevision.incrementAndGet(); disconnectActiveLocked(); }
    }
    private void disconnectActiveLocked() {
        HttpURLConnection connection = activeConnection;
        activeConnection = null;
        if (connection != null) try { connection.disconnect(); } catch (Exception ignored) { }
    }
    private volatile int lastError;
    private volatile String lastAction = "";
    private volatile String serviceType = "urn:schemas-upnp-org:service:AVTransport:1";

    public DlnaControlTransport191(Diagnostics diagnostics) {
        this(url -> (HttpURLConnection) new URL(url).openConnection(), diagnostics);
    }
    public DlnaControlTransport191(Connections connections, Diagnostics diagnostics) {
        this.connections = connections;
        this.diagnostics = diagnostics;
    }
    public int getLastError() { return lastError; }
    public void setLastError(int value) { lastError = value; }
    public String getLastAction() { return lastAction; }
    public void setLastAction(String value) { lastAction = value; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String value) { serviceType = value; }

    /** Preserves HTTP status/-1 and legacy error retention semantics. No implicit retries. */
    public int post(String controlUrl, String action, String body) {
        return post(commandRevision.get(), controlUrl, action, body);
    }

    /** A command ticket owns the in-flight connection; cancellation disconnects blocked I/O. */
    public int post(long ticket, String controlUrl, String action, String body) {
        HttpURLConnection connection = null;
        final String commandService;
        try {
            synchronized (commandLock) {
                if (commandRevision.get() != ticket) return -1;
                lastAction = action;
                commandService = serviceType;
            }
            connection = connections.open(controlUrl);
            synchronized (commandLock) {
                if (commandRevision.get() != ticket) { connection.disconnect(); return -1; }
                activeConnection = connection;
            }
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Connection", "close");
            connection.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\"");
            connection.setRequestProperty("SOAPAction", "\"" + commandService + "#" + action + "\"");
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.getBytes(Charset.forName("UTF-8")));
            }
            if (!isCurrentCommand(ticket)) return -1;
            int status = connection.getResponseCode();
            if (!isCurrentCommand(ticket)) return -1;
            if (status >= 400) {
                Integer parsedError = null;
                try (InputStream error = connection.getErrorStream()) {
                    String text = readText(error);
                    int start = text.indexOf("<errorCode>");
                    if (start >= 0) {
                        int end = text.indexOf("</errorCode>", start);
                        if (end > start) {
                            try { parsedError = Integer.parseInt(text.substring(start + 11, end).trim()); }
                            catch (NumberFormatException invalid) { parsedError = 0; }
                        }
                    }
                } catch (Exception error) { diagnostics.swallowed(error); }
                synchronized (commandLock) {
                    if (commandRevision.get() != ticket) return -1;
                    if (parsedError != null) lastError = parsedError;
                }
            }
            try { connection.getInputStream().close(); }
            catch (Exception error) { diagnostics.swallowed(error); }
            return isCurrentCommand(ticket) ? status : -1;
        } catch (Exception error) {
            return -1;
        } finally {
            if (connection != null) {
                synchronized (commandLock) {
                    if (activeConnection == connection) activeConnection = null;
                }
                connection.disconnect();
            }
        }
    }
    private static String readText(InputStream input) throws Exception {
        java.io.InputStreamReader reader = new java.io.InputStreamReader(input, Charset.forName("UTF-8"));
        StringBuilder text = new StringBuilder();
        char[] buffer = new char[2048];
        int count;
        while ((count = reader.read(buffer)) != -1) text.append(buffer, 0, count);
        return text.toString();
    }
}
