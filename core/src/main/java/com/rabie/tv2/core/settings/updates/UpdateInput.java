package com.rabie.tv2.core.settings.updates;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public final class UpdateInput {
    private UpdateInput() {}
    public static String readUtf8(InputStream input) throws IOException {
        return readUtf8(input, 2 * 1024 * 1024);
    }
    public static String readUtf8(InputStream input, int limit) throws IOException {
        if (limit <= 0) throw new IllegalArgumentException("Invalid response limit");
        try (InputStream in = input; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192]; int n;
            while ((n = in.read(buffer)) != -1) {
                if (out.size() > limit - n) throw new IOException("Update response exceeds limit");
                out.write(buffer, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
    public static String requireHttps(String address) {
        try {
            URI uri = new URI(address);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                    || uri.getUserInfo() != null) throw new IllegalArgumentException("Unsafe update link");
            return uri.toASCIIString();
        } catch (Exception e) { throw new IllegalArgumentException("Unsafe update link"); }
    }
}
