package com.rabie.tv2.features.dlna.control;

import com.rabie.tv2.domain.dlna.DlnaControlPolicy191;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/** Bounded DLNA SOAP control transport. Diagnostic results never contain URLs or response text. */
public final class DlnaControl161 {
    private DlnaControl161() {}

    public static final class Result {
        public final int http, fault;
        public final String error;
        public final String stage, exception;

        Result(int http, int fault, String error) { this(http, fault, error, "", ""); }
        Result(int http, int fault, String error, String stage, String exception) {
            this.http = http; this.fault = fault; this.error = error; this.stage = stage; this.exception = exception;
        }

        public boolean success() { return http >= 200 && http < 300 && fault == 0 && error.isEmpty(); }

        public String diagnostic() {
            return (http > 0 ? "HTTP " + http : "HTTP —")
                + (fault > 0 ? " | UPnP " + fault : "")
                + (error.isEmpty() ? "" : " | " + error)
                + (stage.isEmpty() ? "" : " | " + stage)
                + (exception.isEmpty() ? "" : " | " + exception);
        }
    }

    public static int faultCode(String xml) { return DlnaControlPolicy191.faultCode(xml); }

    public static Result response(int status, String xml) {
        DlnaControlPolicy191.FaultStatus parsed = DlnaControlPolicy191.parseFault(xml);
        return new Result(status, parsed.fault, parsed.error);
    }

    public static String classify(Exception e) { return DlnaControlPolicy191.classify(e); }

    public static Result post(String control, String service, String action, String body) {
        HttpURLConnection c = null; int status = -1; String stage = "VALIDATE";
        try {
            URL u = new URL(control);
            if (!("http".equalsIgnoreCase(u.getProtocol()) || "https".equalsIgnoreCase(u.getProtocol())) || u.getHost().isEmpty()) {
                return new Result(-1, 0, "INVALID_CONTROL_URL");
            }
            if (service == null || service.indexOf('\r') >= 0 || service.indexOf('\n') >= 0 || action == null || !action.matches("[A-Za-z][A-Za-z0-9_]{0,63}")) {
                return new Result(-1, 0, "INVALID_SOAP_ACTION");
            }
            stage = "OPEN_CONNECTION";
            c = (HttpURLConnection) u.openConnection();
            c.setRequestMethod("POST");
            c.setConnectTimeout(5000);
            c.setReadTimeout(5000);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("Connection", "close");
            c.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\"");
            c.setRequestProperty("SOAPAction", DlnaControlPolicy191.soapAction(service, action));
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            c.setDoOutput(true);
            c.setFixedLengthStreamingMode(bytes.length);
            stage = "WRITE_REQUEST";
            try (OutputStream out = c.getOutputStream()) { out.write(bytes); }
            stage = "READ_STATUS";
            status = c.getResponseCode();
            stage = "READ_BODY";
            InputStream stream = status >= 400 ? c.getErrorStream() : c.getInputStream();
            String text = "";
            if (stream != null) {
                try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    byte[] b = new byte[2048];
                    int n;
                    while (out.size() < 32768 && (n = in.read(b, 0, Math.min(b.length, 32768 - out.size()))) != -1) {
                        out.write(b, 0, n);
                    }
                    text = new String(out.toByteArray(), StandardCharsets.UTF_8);
                }
            }
            return response(status, text);
        } catch (Exception e) {
            String type = e.getClass().getSimpleName().replaceAll("[^A-Za-z0-9_]", "");
            return new Result(status, 0, classify(e), stage, type.substring(0, Math.min(48, type.length())));
        } finally {
            if (c != null) c.disconnect();
        }
    }
}
