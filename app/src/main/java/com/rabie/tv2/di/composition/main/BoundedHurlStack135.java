package com.rabie.tv2.di.composition.main;
import android.content.Context;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.HttpResponse;
import com.android.volley.toolbox.HurlStack;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import com.rabie.tv2.data.repositories.catalogue.CatalogueStore145;
import com.rabie.tv2.features.main.runtime.*;
import com.rabie.tv2.data.sources.CatalogueStringRequest;

/** Spools catalogue JSON to disk BEFORE Volley allocates its response byte array. */
public final class BoundedHurlStack135 extends HurlStack {
    private final File directory;
    public BoundedHurlStack135(Context context) {
        directory = new File(context.getNoBackupFilesDir(), "catalogue145"); directory.mkdirs();
        File[] old = directory.listFiles();
        if (old != null) for (File f : old) if (!f.getName().endsWith(".bak") && System.currentTimeMillis()-f.lastModified()>86400000L) f.delete();
    }
    @Override public HttpResponse executeRequest(Request<?> request, Map<String,String> headers)
            throws IOException, AuthFailureError {
        HttpResponse response = super.executeRequest(request, headers);
        String url = request.getUrl();
        boolean catalogue = request instanceof com.rabie.tv2.data.sources.CatalogueStringRequest && (url.contains("action=get_live_streams") || url.contains("action=get_vod_streams")
            || url.contains("action=get_series&") || url.endsWith("action=get_series")
            || url.contains("action=get_all_channels") || url.contains("action=get_live_categories")
            || url.contains("action=get_vod_categories") || url.contains("action=get_series_categories"));
        InputStream input = response.getContent();
        if (!catalogue || input == null || response.getStatusCode()<200 || response.getStatusCode()>299) return response;
        // Header identity partitions MAC/accounts as well as provider URLs; nothing sensitive is logged.
        java.util.TreeMap<String,String> identityHeaders = new java.util.TreeMap<>(request.getHeaders());
        long expected = response.getContentLength();
        for (com.android.volley.Header h : response.getHeaders())
            if (h.getName().equalsIgnoreCase("Content-Encoding") && !h.getValue().equalsIgnoreCase("identity")) expected = -1;
        File file;
        long started = android.os.SystemClock.elapsedRealtime();
        try {
            file = new CatalogueStore145(directory).receive(url + "\n" + identityHeaders.toString(), input, expected, request::isCanceled);
        } catch (IOException error) {
            android.util.Log.w("Catalogue145", "Download/validation failed; previous snapshot retained");
            throw error;
        }
        android.util.Log.i("Catalogue145", "bytes=" + file.length() + " download_validate_ms=" + (android.os.SystemClock.elapsedRealtime()-started));
        byte[] marker=("@catalogue145:"+file.getAbsolutePath()).getBytes(StandardCharsets.UTF_8);
        // Original transport headers may claim gzip or an unrelated charset. Marker is ASCII.
        return new HttpResponse(200, java.util.Collections.emptyList(), marker.length, new ByteArrayInputStream(marker));
    }
}
