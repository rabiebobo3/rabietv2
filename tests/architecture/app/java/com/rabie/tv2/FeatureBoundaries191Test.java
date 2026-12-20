package com.rabie.tv2;

import org.junit.Test;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import static org.junit.Assert.*;
import com.rabie.tv2.features.main.MainActivity;
import com.rabie.tv2.features.main.runtime.*;
import com.rabie.tv2.features.sources.servers.*;
import com.rabie.tv2.di.composition.main.MainScreenComposition191;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.features.sources.binding.MainM3uScope191;
import com.rabie.tv2.features.sources.m3u.*;

/** Fail-closed source guards plus compiled Kotlin contracts; not a symbolic Kotlin parser. */
public class FeatureBoundaries191Test {
    private static final List<Path> ROOTS = productionRoots();
    private static List<Path> productionRoots() {
        List<Path> roots = new ArrayList<>();
        for (Path candidate : List.of(
                Path.of("../feature/src/main/java/com/rabie/tv2"),
                Path.of("../app/src/main/java/com/rabie/tv2"),
                Path.of("feature/src/main/java/com/rabie/tv2"),
                Path.of("app/src/main/java/com/rabie/tv2"),
                Path.of("src/main/java/com/rabie/tv2"))) {
            Path normalized = candidate.toAbsolutePath().normalize();
            if (Files.isDirectory(normalized) && !roots.contains(normalized)) roots.add(normalized);
        }
        if (roots.isEmpty()) roots.add(Path.of("feature/src/main/java/com/rabie/tv2"));
        return roots;
    }
    private static String code(String text) {
        return text.replaceAll("(?s)\"\"\".*?\"\"\"|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|/\\*.*?\\*/|//[^\\r\\n]*", " ");
    }
    private static boolean forbidden(String text) {
        return Pattern.compile("\\bfun\\s+(?:MainActivity|AppCompatActivity|Activity)\\s*\\.").matcher(code(text)).find();
    }
    @Test public void contractGuardDistinguishesBindingsFromActivityExtensions() {
        assertTrue(forbidden("internal fun MainActivity.loadData() {}"));
        assertTrue(forbidden("fun Activity.play() {}"));
        assertFalse(forbidden("internal fun MainM3uScope191.loadData() {}"));
        assertFalse(forbidden("// fun MainActivity.play()"));
        assertFalse(forbidden("val sample = \"fun MainActivity.play()\""));
    }
    private static boolean bindingContractExists(String scope) throws Exception {
        for (Path root : ROOTS) {
            Path features = root.resolve("features");
            if (Files.isDirectory(features)) try (var paths = Files.walk(features)) {
                if (paths.anyMatch(p -> p.toString().endsWith("/binding/" + scope + ".kt"))) return true;
            }
        }
        return false;
    }
    @Test public void allMainScreenExtensionsHavePerFileCapabilityReceivers() throws Exception {
        int declarations = 0;
        for (Path root : ROOTS) try (var paths = Files.walk(root)) {
            for (Path file : paths.filter(p -> p.toString().endsWith(".kt")).toList()) {
                String source = code(new String(Files.readAllBytes(file), java.nio.charset.StandardCharsets.UTF_8));
                assertFalse("Activity feature receiver returned: " + file, forbidden(source));
                Matcher methods = Pattern.compile("\\bfun\\s+(\\w+Scope191)\\.").matcher(source);
                Set<String> scopes = new HashSet<>();
                while (methods.find()) { declarations++; scopes.add(methods.group(1)); }
                assertTrue("File combines unrelated binding scopes: " + file, scopes.size() <= 1);
                for (String scope : scopes) {
                    assertTrue("Missing feature-owned binding contract: " + scope, bindingContractExists(scope));
                    assertFalse("Binding reaches composition graph: " + file, source.contains("MainScreenComposition191"));
                    assertFalse("Aggregate screen API returned: " + file, source.contains("featurePorts191"));
                }
            }
        }
        assertEquals("Guard must cover every migrated feature extension method", 311, declarations);
    }
    @Test public void bindingContractsCannotReceiveOtherBindingsOrWholeScreenGraph() throws Exception {
        int scopes = 0;
        for (Path root : ROOTS) {
            Path features = root.resolve("features");
            if (!Files.isDirectory(features)) continue;
            try (var paths = Files.walk(features)) {
                for (Path file : paths.filter(p -> p.toString().contains("/binding/") && p.toString().endsWith("Scope191.kt")).toList()) {
                    scopes++;
                    String source = code(new String(Files.readAllBytes(file), java.nio.charset.StandardCharsets.UTF_8));
                    String name = file.getFileName().toString().replace(".kt", "");
                    assertTrue("Binding must be stored under its feature binding owner: " + file, file.getParent().getFileName().toString().equals("binding"));
                    String expectedPackage = "com.rabie.tv2.features." + file.getParent().getParent().getFileName() + ".binding";
                    assertTrue("Binding package must match owner: " + file, source.contains("package " + expectedPackage));
                    assertTrue(source.contains("internal interface " + name + "Actions"));
                    assertTrue(source.contains("private val actions: " + name + "Actions"));
                    assertFalse(source.contains("MainActivity"));
                    assertFalse(source.contains("MainScreenComposition191"));
                    assertFalse(source.contains("featurePorts191"));
                    Matcher types = Pattern.compile("\\b(\\w+Scope191)\\b").matcher(source);
                    while (types.find()) assertEquals("Foreign binding leaked into " + file, name, types.group(1));
                    assertFalse("Generic service locator in " + file, Pattern.compile("\\b(?:getService|resolve|lookup)\\s*[(<]").matcher(source).find());
                }
            }
        }
        assertEquals("Guard cannot pass on an empty scope directory", 54, scopes);
    }
}
