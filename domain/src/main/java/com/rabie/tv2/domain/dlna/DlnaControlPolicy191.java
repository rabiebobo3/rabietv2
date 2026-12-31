package com.rabie.tv2.domain.dlna;

import java.io.EOFException;
import java.net.ConnectException;
import java.net.MalformedURLException;
import java.net.NoRouteToHostException;
import java.net.ProtocolException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.SSLException;

/**
 * Pure-JVM DLNA SOAP fault parsing and transport exception classification extracted from
 * DlnaControl161 (continuation 90). Diagnostic strings never include URLs or raw response text.
 */
public final class DlnaControlPolicy191 {
    private DlnaControlPolicy191() { }

    public static final class FaultStatus {
        public final int fault;
        public final String error;

        public FaultStatus(int fault, String error) {
            this.fault = fault;
            this.error = error;
        }
    }

    /** Builds the quoted UPnP SOAPAction header value used by each transport adapter. */
    public static String soapAction(String service, String action) {
        return "\"" + service + "#" + action + "\"";
    }

    public static int faultCode(String xml) {
        if (xml == null) return 0;
        Matcher m = Pattern.compile("<(?:[A-Za-z_][\\w.-]*:)?errorCode\\b[^>]*>\\s*([0-9]{1,6})\\s*</(?:[A-Za-z_][\\w.-]*:)?errorCode\\s*>").matcher(xml);
        try {
            return m.find() ? Integer.parseInt(m.group(1)) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    public static FaultStatus parseFault(String xml) {
        int fault = faultCode(xml);
        boolean soapFault = xml != null && Pattern.compile("<(?:[A-Za-z_][\\w.-]*:)?Fault\\b").matcher(xml).find();
        return new FaultStatus(fault, (soapFault && fault == 0) ? "SOAP_FAULT" : "");
    }

    public static String classify(Exception e) {
        if (e instanceof SocketTimeoutException) return "TIMEOUT";
        if (e instanceof ConnectException) return "CONNECT_FAILED";
        if (e instanceof UnknownHostException) return "HOST_NOT_FOUND";
        if (e instanceof NoRouteToHostException) return "NO_ROUTE";
        if (e instanceof EOFException) return "EMPTY_RESPONSE";
        if (e instanceof MalformedURLException || e instanceof IllegalArgumentException) return "INVALID_CONTROL_URL";
        String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
        if (e instanceof ProtocolException) return "PROTOCOL_ERROR";
        if (e instanceof SSLException) return "TLS_ERROR";
        if (message.contains("cleartext") || message.contains("cleartxt")) return "CLEARTEXT_BLOCKED";
        if (message.contains("reset")) return "CONNECTION_RESET";
        if (message.contains("broken pipe")) return "BROKEN_PIPE";
        if (message.contains("unexpected end") || message.contains("unexpected eof")) return "UNEXPECTED_EOF";
        if (e instanceof java.net.SocketException) return "SOCKET_ERROR";
        return "IO_ERROR";
    }
}
