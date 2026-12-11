package com.rabie.tv2;

import org.junit.Test;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import static org.junit.Assert.*;

/** Fail-closed source guards plus compiled Kotlin contracts; not a symbolic Kotlin parser. */
public class FeatureBoundaries191Test {
    private static final Path ROOT = Path.of("src/main/java/com/rabie/tv2");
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
    @Test public void allMainScreenExtensionsHavePerFileCapabilityReceivers() throws Exception {
        int declarations = 0;
        try (var paths = Files.walk(ROOT)) {
            for (Path file : paths.filter(p -> p.toString().endsWith(".kt")).toList()) {
                String source = code(new String(Files.readAllBytes(file), java.nio.charset.StandardCharsets.UTF_8));
                assertFalse("Activity feature receiver returned: " + file, forbidden(source));
                Matcher methods = Pattern.compile("\\bfun\\s+(\\w+Scope191)\\.").matcher(source);
                Set<String> scopes = new HashSet<>();
                while (methods.find()) { declarations++; scopes.add(methods.group(1)); }
                assertTrue("File combines unrelated binding scopes: " + file, scopes.size() <= 1);
                for (String scope : scopes) {
                    assertTrue("Missing explicit binding contract: " + scope, Files.isRegularFile(ROOT.resolve("presentation/bindings/" + scope + ".kt")));
                    assertFalse("Binding reaches composition graph: " + file, source.contains("MainScreenComposition191"));
                    assertFalse("Aggregate screen API returned: " + file, source.contains("featurePorts191"));
                }
            }
        }
        assertEquals("Guard must cover every migrated feature method", 350, declarations);
    }
    @Test public void bindingContractsCannotReceiveOtherBindingsOrWholeScreenGraph() throws Exception {
        int scopes = 0;
        Path bindings = ROOT.resolve("presentation/bindings");
        try (var paths = Files.list(bindings)) {
            for (Path file : paths.filter(p -> p.toString().endsWith("Scope191.kt")).toList()) {
                scopes++;
                String source = code(new String(Files.readAllBytes(file), java.nio.charset.StandardCharsets.UTF_8));
                String name = file.getFileName().toString().replace(".kt", "");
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
        assertEquals("Guard cannot pass on an empty scope directory", 54, scopes);
    }
}
