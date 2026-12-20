package com.rabie.tv2.features.dlna.movie;

import com.rabie.tv2.domain.dlna.MovieXmlPolicy191;
import java.util.Map;

public final class MovieXml174 {
    public static String soap(String service, String action, Map<String, String> args) throws Exception {
        return MovieXmlPolicy191.soap(service, action, args);
    }

    public static String metadata(String title, String url, String mime, long size, boolean range) throws Exception {
        return MovieXmlPolicy191.metadata(title, url, mime, size, range);
    }
}
