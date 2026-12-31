package com.rabie.tv2.core.settings.updates;

import java.io.*;
import java.util.zip.GZIPInputStream;

/** One bounded, transactional implementation for every update-download path. */
public final class UpdateArchive {
    public static final long MAX_APK_BYTES = 256L * 1024 * 1024;
    private UpdateArchive() {}
    public static void unpack(InputStream compressed, File target) throws IOException {
        unpack(compressed, target, MAX_APK_BYTES);
    }
    public static void unpack(InputStream compressed, File target, long limit) throws IOException {
        if (limit <= 0) throw new IllegalArgumentException("Invalid archive limit");
        File temp = File.createTempFile("update-", ".part", target.getParentFile());
        boolean complete = false;
        try {
            try (InputStream raw = compressed;
                 GZIPInputStream in = new GZIPInputStream(raw);
                 FileOutputStream out = new FileOutputStream(temp)) {
                byte[] buffer = new byte[65536]; long total = 0; int n;
                while ((n = in.read(buffer)) != -1) {
                    if (total > limit - n) throw new IOException("Update exceeds size limit");
                    out.write(buffer, 0, n); total += n;
                }
                out.getFD().sync();
            }
            if (target.exists() && !target.delete()) throw new IOException("Cannot replace update");
            if (!temp.renameTo(target)) throw new IOException("Cannot commit update");
            complete = true;
        } finally { if (!complete) temp.delete(); }
    }
}
