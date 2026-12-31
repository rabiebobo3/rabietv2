package com.rabie.tv2;

import org.junit.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.Assert.*;
import com.rabie.tv2.features.main.MainActivity;
import com.rabie.tv2.features.sources.servers.SourceRequests191;
import com.rabie.tv2.di.composition.main.MainScreenComposition191;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.features.sources.session.SourceFeatureSession191;

/** Source boundary checks, deliberately not represented as Android lifecycle tests. */
public class SourceOwnershipArchitecture191Test {
    private String source(String relative) throws Exception {
        for (String root : new String[]{"../feature/sources/src/main/java/com/rabie/tv2/", "feature/sources/src/main/java/com/rabie/tv2/", "../feature/sources/src/main/kotlin/com/rabie/tv2/", "feature/sources/src/main/kotlin/com/rabie/tv2/", "../feature/src/main/java/com/rabie/tv2/", "feature/src/main/java/com/rabie/tv2/", "../app/src/main/java/com/rabie/tv2/", "app/src/main/java/com/rabie/tv2/", "src/main/java/com/rabie/tv2/"}) {
            Path candidate = Path.of(root + relative);
            if (Files.isRegularFile(candidate)) return new String(Files.readAllBytes(candidate), java.nio.charset.StandardCharsets.UTF_8);
        }
        throw new java.nio.file.NoSuchFileException(relative);
    }
    @Test public void sourceResourceOwnerDoesNotRetainScreen() throws Exception {
        String text = source("features/sources/servers/SourceRequests191.kt");
        assertFalse(text.contains("MainActivity"));
        assertFalse(text.contains("import android.app"));
        assertFalse(text.contains("import android.view"));
        for (String field : new String[]{"requestQueue", "portalRequestQueue", "stalkerPageRequestQueue"})
            assertTrue(text.contains("lateinit var " + field + ": RequestQueue"));
    }
    @Test public void activityDoesNotReintroduceRequestStorage() throws Exception {
        String text = source("features/main/MainActivity.kt");
        assertFalse(text.contains("val sourceRequests191"));
        assertTrue(source("di/composition/main/MainScreenComposition191.kt").contains("internal val sourceRequests191 get() = sourceFeatureSession191.requests"));
        assertTrue(source("features/sources/session/SourceFeatureSession191.kt").contains("val requests = SourceRequests191()"));
        for (String field : new String[]{"requestQueue", "portalRequestQueue", "stalkerPageRequestQueue", "requestTag"})
            assertFalse(text.matches("(?s).*\\bvar\\s+" + field + "\\b.*"));
    }
    @Test public void lifecycleStopsAllOwnedQueues() throws Exception {
        String text = source("features/main/runtime/MainLifecycle191.kt");
        for (String call : new String[]{"mainSourceRuntimeAccess191.stopCatalogue()", "mainSourceRuntimeAccess191.stopPortal()", "mainSourceRuntimeAccess191.stopPages()"})
            assertTrue(call, text.contains(call));
    }
    @Test public void cancellationUsesSameOwnerAsLoading() throws Exception {
        String text = source("features/sources/runtime/SourceCancellationComposition191.kt");
        assertTrue(text.contains("sourceRequests191.cancelTagged()"));
        assertTrue(text.contains("sourceRequests191.playlist.cancelCurrent()"));
        String m3u = source("features/sources/m3u/MainM3u.kt");
        assertTrue(m3u.contains("sourceRequests191.coordinator.beginM3uPlaylist"));
        assertTrue(m3u.contains("request.attachCancellation"));
        assertTrue(m3u.contains("request.complete()"));
    }
}
