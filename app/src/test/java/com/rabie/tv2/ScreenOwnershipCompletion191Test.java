package com.rabie.tv2;

import org.junit.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.Assert.*;
import com.rabie.tv2.core.contracts.PortalScreenPort191;
import com.rabie.tv2.core.contracts.PortalScreenSnapshot191;
import com.rabie.tv2.features.cast.ui.*;
import com.rabie.tv2.features.dlna.live.*;
import com.rabie.tv2.features.dlna.movie.*;
import com.rabie.tv2.features.main.MainActivity;
import com.rabie.tv2.features.sources.stalker.Ultimate187Host;
import com.rabie.tv2.application.composition.main.MainScreenComposition191;
import com.rabie.tv2.core.ui.tasks.MainUiTasks191;
import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.features.main.runtime.*;
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191;
import com.rabie.tv2.presentation.catalogue.StalkerScreenState191;

/** Structural boundary checks; not a substitute for device acceptance. */
public class ScreenOwnershipCompletion191Test {
    private String read(String name) throws Exception {
        return new String(Files.readAllBytes(Path.of("src/main/java/com/rabie/tv2/" + name)), java.nio.charset.StandardCharsets.UTF_8);
    }
    @Test public void activityHasNoMutableStorageForwardersOrBusinessFields() throws Exception {
        String activity = read("features/main/MainActivity.kt");
        assertFalse(activity.matches("(?s).*\\bvar\\s+\\w+.*"));
        assertFalse(activity.contains("this::"));
        for (String field : new String[]{"currentItems", "currentCh", "currentMode", "database", "networkCallback169", "serverDialog", "hideOverlayRunnable"})
            assertFalse("State returned to Activity: " + field, activity.matches("(?s).*\\b(?:val|var)\\s+" + field + "\\b.*"));
    }
    @Test public void activeAdaptersAreNotNestedActivityTypes() throws Exception {
        try (var files = Files.walk(Path.of("src/main/java"))) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                if (!file.toString().endsWith(".kt") && !file.toString().endsWith(".java")) continue;
                String source = new String(Files.readAllBytes(file), java.nio.charset.StandardCharsets.UTF_8);
                for (String type : new String[]{"FullSideAdapter", "GroupAdapter", "ItemAdapter", "ServerAdapter", "ManageAdapter", "XtreamCallback"})
                    assertFalse(file + " uses nested type " + type, source.contains("MainActivity." + type));
            }
        }
    }
    @Test public void portalRuntimeUsesPortNotAndroidOrReceiverFeatures() throws Exception {
        String source = read("features/sources/stalker/Ultimate187Host.kt");
        for (String forbidden : new String[]{"MainActivity", "import android.", "WeakReference", ".playOnCast(", ".dlnaSend(", ".dlnaMovie174("})
            assertFalse("Portal runtime dependency: " + forbidden, source.contains(forbidden));
        assertTrue(source.contains("PortalScreenPort191"));
        assertTrue(source.contains("fun sync(snapshot: PortalScreenSnapshot191)"));
    }
    @Test public void lifecycleClosesOwnedCallbackQueueAndDialogs() throws Exception {
        String lifecycle = read("features/main/runtime/MainLifecycle191.kt");
        assertTrue(lifecycle.contains("screen.uiTasks191.close()"));
        String composition = read("application/composition/main/MainScreenComposition191.kt");
        String sources = read("features/sources/session/SourceFeatureSession191.kt");
        assertTrue(composition.contains("sourceFeatureSession191.close()"));
        assertTrue(sources.contains("val screenResources = ServerScreenResources191()"));
        assertTrue(sources.contains("finally { screenResources.close() }"));
        assertTrue(read("features/main/MainActivity.kt").contains("screen.destroy { super.onDestroy() }"));
        String scope = read("core/ui/tasks/MainUiTasks191.kt");
        assertTrue(scope.contains("handler.removeCallbacksAndMessages(null)"));
        assertFalse(scope.contains("MainActivity"));
    }
    @Test public void navigationAndPagingOwnersHaveNoAndroidOrScreenDependency() throws Exception {
        for (String path : new String[]{"presentation/catalogue/ScreenNavigationState191.kt", "presentation/catalogue/StalkerScreenState191.kt"}) {
            String source = read(path);
            assertFalse(source.contains("MainActivity"));
            assertFalse(source.contains("import android."));
            assertFalse(source.contains("import androidx."));
        }
    }
}
