package com.rabie.tv2;

import static org.junit.Assert.*;

import com.rabie.tv2.domain.sources.RequestGenerations191;
import com.rabie.tv2.domain.sources.SourceCancellation191;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import com.rabie.tv2.features.dlna.movie.MovieRelay172;
import com.rabie.tv2.features.dlna.movie.MovieRelay174;
import com.rabie.tv2.features.login.*;
import com.rabie.tv2.features.main.MainActivity;
import com.rabie.tv2.features.main.runtime.*;
import com.rabie.tv2.features.sources.servers.SourceRequests191;
import com.rabie.tv2.di.composition.main.MainScreenComposition191;
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191;
import com.rabie.tv2.features.sources.session.SourceFeatureSession191;
import com.rabie.tv2.presentation.adapters.*;

/**
 * Verifies production wiring for {@link SourceCancellation191} and {@link RequestGenerations191}:
 * pins the documented step order, ensures MainActivity exposes no mutable counter forwarding
 * properties or non-atomic increments, and exercises the production adapter pattern directly.
 */
public class SourceCancellationWiring191Test {
    private static List<File> productionJavaRoots() {
        List<File> roots = new ArrayList<>();
        for (String c : new String[] {"../app/src/main/java", "../feature/sources/src/main/java", "../feature/sources/src/main/kotlin", "../feature/src/main/java", "app/src/main/java", "feature/sources/src/main/java", "feature/sources/src/main/kotlin", "feature/src/main/java", "src/main/java"}) {
            File f = new File(c).getAbsoluteFile().toPath().normalize().toFile();
            if (f.isDirectory() && !roots.contains(f)) roots.add(f);
        }
        if (roots.isEmpty()) fail("production source roots not found, cwd=" + new File(".").getAbsolutePath());
        return roots;
    }
    private static File sourceFile(String relative) {
        for (File root : productionJavaRoots()) {
            File candidate = new File(root, "com/rabie/tv2/" + relative);
            if (candidate.isFile()) return candidate;
        }
        return new File(productionJavaRoots().get(0), "com/rabie/tv2/" + relative);
    }
    private static List<File> allProductionSources() {
        List<File> files = new ArrayList<>();
        for (File root : productionJavaRoots()) all(root, files);
        return files;
    }
    private static File appRoot() {
        for (String c : new String[] {"app/src/main/java", "src/main/java"}) {
            File f = new File(c);
            if (f.isDirectory()) return f;
        }
        fail("app source root not found, cwd=" + new File(".").getAbsolutePath());
        return null;
    }
    private static String read(File f) throws Exception { return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8); }
    private static void all(File dir, List<File> out) {
        File[] list = dir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isDirectory()) all(f, out);
            else if (f.getName().endsWith(".kt") || f.getName().endsWith(".java")) out.add(f);
        }
    }
    private static String wiring() throws Exception {
        return read(sourceFile("features/sources/runtime/SourceCancellationComposition191.kt"));
    }

    @Test public void wiringBindsStepsInTheDocumentedOrder() throws Exception {
        String s = wiring();
        String[] order = {"Runnable { invalidateSourceActivation() }", "Runnable { searchSession191.invalidate(); cancelCrossSourceSearch191() }",
                "Runnable { cancelDlnaCommand() }", "Runnable { cancelMovieRelayCommands() }", "sourceRequests191.generations,",
                "Runnable { sourceRequests191.cancelTagged() }", "Runnable { sourceRequests191.playlist.cancelCurrent() }"};
        int at = -1;
        for (String step : order) {
            int i = s.indexOf(step);
            assertTrue("missing step " + step, i >= 0);
            assertTrue("step out of order: " + step, i > at);
            at = i;
        }
    }

    @Test public void coordinatorIsConstructedWithoutPassingTheWholeActivity() throws Exception {
        String s = wiring();
        assertTrue(s.contains("SourceCancellation191("));
        assertFalse("coordinator must not receive the Activity", s.contains("SourceCancellation191(this") || s.contains("SourceCancellation191(activity"));
    }

    @Test public void activityUsesTheCoordinatorAndExposesNoMutableCounterForwarders() throws Exception {
        String a = read(sourceFile("features/main/MainActivity.kt"));
        String graph = read(new File(appRoot(), "com/rabie/tv2/di/composition/main/MainScreenComposition191.kt"));
        assertTrue(graph.contains("private val sourceCancellation191 by lazy { createSourceCancellation191() }"));
        assertTrue(graph.contains("internal val sourceRequests191 get() = sourceFeatureSession191.requests"));
        String sourceSession = read(sourceFile("features/sources/session/SourceFeatureSession191.kt"));
        assertTrue(sourceSession.contains("val requests = SourceRequests191()"));
        assertFalse(a.contains("val sourceRequests191"));
        String owner = read(sourceFile("features/sources/servers/SourceRequests191.kt"));
        assertTrue(owner.contains("val coordinator = SourceRequestCoordinator191()"));
        assertTrue(owner.contains("val generations get() = coordinator.generations()"));
        int at = -1;
        for (String queue : new String[]{"requestQueue", "portalRequestQueue", "stalkerPageRequestQueue"}) {
            int index = owner.indexOf(queue + ".cancelAll(requestTag)");
            assertTrue(queue + " cancellation order", index > at);
            at = index;
        }
        for (String f : new String[] {"portalPlaybackSelection", "proxyCastRequest143", "liveCastRequest142"}) {
            assertFalse(f + " must not exist as a mutable property on MainActivity", a.contains("var " + f));
        }
    }

    @Test public void noProductionSourceUsesNonAtomicCounterIncrementsOrSetters() throws Exception {
        List<File> files = new ArrayList<>();
        files.addAll(allProductionSources());
        String[] forbidden = {
                "portalPlaybackSelection", "proxyCastRequest143", "liveCastRequest142", "catalogueRequest158",
                "setPortalPlayback", "setProxyCast", "setLiveCast", "setCatalogueRequest"
        };
        for (File f : files) {
            String s = read(f);
            for (String token : forbidden) {
                assertFalse(f.getName() + " still references forbidden non-atomic token: " + token, s.contains(token));
            }
        }
    }

    @Test public void onlyOneFacadeExistsAndTheOldInlineSequenceIsGone() throws Exception {
        List<File> files = new ArrayList<>();
        files.addAll(allProductionSources());
        int facades = 0;
        for (File f : files) {
            if (!f.getName().endsWith(".kt")) continue;
            String s = read(f);
            // Interface declarations and composition delegates are not cancellation implementations.
            if (s.contains("fun MainSourceCancellation191Scope191.cancelSourceRequests(")) facades++;
            if (!f.getName().equals("SourceCancellationComposition191.kt")) {
                assertFalse(f.getName() + " duplicates the cancellation sequence",
                        s.contains("sourceRequests191.playlist.cancelCurrent()") && s.contains("searchSession191.invalidate()") && s.contains("MovieRelay172.cancelCommands()"));
            }
        }
        assertEquals(1, facades);
    }

    @Test public void productionAdapterPatternInvalidatesIssuedTicketsAcrossSourceCancellation() {
        RequestGenerations191 generations = new RequestGenerations191();
        AtomicBoolean activationRevoked = new AtomicBoolean(false);
        AtomicInteger queuesCancelled = new AtomicInteger(0);
        SourceCancellation191 coordinator = new SourceCancellation191(
                () -> activationRevoked.set(true),
                () -> {},
                () -> {},
                () -> {},
                generations,
                queuesCancelled::incrementAndGet,
                () -> {},
                e -> fail("unexpected error: " + e));

        int portalTicket = generations.issuePortalPlayback();
        int proxyTicket = generations.issueProxyCast();
        int liveTicket = generations.issueLiveCast();

        assertTrue(generations.isPortalPlaybackCurrent(portalTicket));
        assertTrue(generations.isProxyCastCurrent(proxyTicket));
        assertTrue(generations.isLiveCastCurrent(liveTicket));

        coordinator.cancel();

        assertTrue(activationRevoked.get());
        assertEquals(1, queuesCancelled.get());
        assertFalse(generations.isPortalPlaybackCurrent(portalTicket));
        assertFalse(generations.isProxyCastCurrent(proxyTicket));
        assertFalse(generations.isLiveCastCurrent(liveTicket));

        int nextPortal = generations.issuePortalPlayback();
        assertTrue(nextPortal > portalTicket);
        assertTrue(generations.isPortalPlaybackCurrent(nextPortal));
    }
}
