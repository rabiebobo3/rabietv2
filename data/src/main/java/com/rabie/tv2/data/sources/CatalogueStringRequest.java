package com.rabie.tv2.data.sources;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Only file-backed catalogue responses leave the main thread. */
public class CatalogueStringRequest extends StringRequest {
    private static final ExecutorService PARSER = Executors.newSingleThreadExecutor();
    public CatalogueStringRequest(int method, String url, Response.Listener<String> listener,
                                     Response.ErrorListener errorListener) {
        super(method,url,listener,errorListener);
    }
    @Override protected void deliverResponse(final String response) {
        if (!response.startsWith("@catalogue135:") && !response.startsWith("@catalogue145:")) { super.deliverResponse(response); return; }
        PARSER.execute(() -> {
            if (isCanceled()) {
                if (response.startsWith("@catalogue135:")) new java.io.File(response.substring("@catalogue135:".length())).delete(); return;
            }
            try { CatalogueStringRequest.super.deliverResponse(response); }
            catch (Exception error) {
                new Handler(Looper.getMainLooper()).post(() -> deliverError(new VolleyError(error)));
            }
        });
    }
}
