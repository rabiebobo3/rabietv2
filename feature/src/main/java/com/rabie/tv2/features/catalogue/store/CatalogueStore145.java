package com.rabie.tv2.features.catalogue.store;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.core.common.diagnostics.Diag;

/** Original implementation: streamed download -> validated private snapshot. No provider URLs in filenames. */
public final class CatalogueStore145 {
    public interface Cancel { boolean cancelled(); }
    public static final long LIMIT = 256L * 1024 * 1024;
    private final File directory;
    public CatalogueStore145(File directory) throws IOException {
        this.directory = directory;
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Catalogue directory unavailable");
    }
    public static String key(String identity) throws IOException {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(identity.getBytes(StandardCharsets.UTF_8));
            StringBuilder s = new StringBuilder();
            for (byte b : digest) s.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
            return s.toString();
        } catch (Exception e) { throw new IOException("Catalogue key failure"); }
    }
    public synchronized File receive(String identity, InputStream input, long expected, Cancel cancel) throws IOException {
        File target = new File(directory, key(identity) + ".json");
        File backup = new File(directory, key(identity) + ".bak");
        if (!target.exists() && backup.exists() && !backup.renameTo(target)) throw new IOException("Catalogue recovery failed");
        File temp = File.createTempFile("download-", ".part", directory);
        long start = System.nanoTime(), bytes = 0;
        try {
            try (InputStream in = input; FileOutputStream out = new FileOutputStream(temp)) {
                byte[] buffer = new byte[16384]; int n;
                while ((n = in.read(buffer)) != -1) {
                    if (cancel.cancelled()) throw new InterruptedIOException("Catalogue cancelled");
                    bytes += n;
                    if (bytes > LIMIT) throw new IOException("Catalogue exceeds 256 MiB safety limit");
                    out.write(buffer, 0, n);
                }
                if (expected >= 0 && expected != bytes) throw new EOFException("Incomplete catalogue");
                out.flush(); out.getFD().sync();
            }
            if (cancel.cancelled()) throw new InterruptedIOException("Catalogue cancelled");
            validate(temp, cancel);
            if (cancel.cancelled()) throw new InterruptedIOException("Catalogue cancelled");
            if (backup.exists() && !backup.delete()) throw new IOException("Catalogue backup cleanup failed");
            if (target.exists() && !target.renameTo(backup)) throw new IOException("Catalogue backup failed");
            if (!temp.renameTo(target)) {
                backup.renameTo(target);
                throw new IOException("Catalogue commit failed");
            }
            backup.delete();
            // Numeric, credential-free measurements for local diagnosis.
            try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(new File(directory, "last-metrics.txt")), StandardCharsets.UTF_8))) {
                out.println("engine=145 bytes=" + bytes + " download_validate_ms=" + ((System.nanoTime()-start)/1000000));
            } catch (IOException ignored) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(ignored); }
            return target;
        } finally { temp.delete(); }
    }
    public static void validate(File file, Cancel cancel) throws IOException {
        try (JsonReader reader = new JsonReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            reader.setLenient(false);
            validateEnvelope(reader, cancel, 0);
            if (reader.peek() != JsonToken.END_DOCUMENT) throw new IOException("Trailing catalogue content");
        } catch (IllegalStateException e) { throw new IOException("Invalid catalogue JSON", e); }
    }
    private static void validateEnvelope(JsonReader reader, Cancel cancel, int depth) throws IOException {
        if (depth > 6) throw new IOException("Catalogue envelope too deep");
        if (reader.peek() == JsonToken.BEGIN_ARRAY) {
            reader.beginArray();
            while (reader.hasNext()) {
                if (cancel.cancelled()) throw new InterruptedIOException("Catalogue cancelled");
                if (reader.peek() != JsonToken.BEGIN_OBJECT) throw new IOException("Expected catalogue object");
                reader.skipValue();
            }
            reader.endArray(); return;
        }
        if (reader.peek() != JsonToken.BEGIN_OBJECT) throw new IOException("Expected catalogue array");
        reader.beginObject(); boolean found = false;
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (name.equals("js") || name.equals("data") || name.equals("channels")) {
                validateEnvelope(reader, cancel, depth + 1); found = true;
            } else reader.skipValue();
        }
        reader.endObject();
        if (!found) throw new IOException("Missing catalogue array");
    }
}
