package com.rabie.tv2;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.Test;
import com.rabie.tv2.features.cast.ui.CastSessionOwner191;
import com.rabie.tv2.features.login.*;
import com.rabie.tv2.features.main.MainActivity;
import com.rabie.tv2.features.main.runtime.*;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.features.dlna.control.DlnaControlTransport191;
import com.rabie.tv2.features.dlna.control.DlnaSend191;
import com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191;
import com.rabie.tv2.features.dlna.live.DlnaLiveStream191;
import com.rabie.tv2.features.dlna.live.DlnaProxyServer191;
import com.rabie.tv2.features.dlna.media.DlnaMediaHttp191;
import com.rabie.tv2.features.dlna.movie.MovieDlnaRuntime191;
import com.rabie.tv2.playback.engine.Media3Preparation191;
import com.rabie.tv2.presentation.adapters.*;

/**
 * حراس معمارية ثابتة تقرأ المصدر (لا تشغّل التطبيق). تمنع الرجوع عن حدود تحققت بقياس موثّق:
 * انظر docs/architecture/STRUCTURE-ANALYSIS.md. هذه ليست اختبار سلوك. عند إنقاص الأرقام (تقدّم معماري)
 * خفّض السقف هنا في نفس التغيير؛ وعند زيادتها اشرح السبب في المراجعة بدل رفع السقف بصمت.
 */
public class ArchitectureGuardsTest {
    // سقف ثابت = القياس عند r2 (أعضاء MainActivity في العمق الأول، باستثناء الموجّهات والمفوَّضات)
    private static final int MAX_BACKING_FIELDS = 74;
    private static final int MAX_LATEINIT = 10;
    private static final Set<String> ALLOWED_NESTED_TYPES = new HashSet<>(Arrays.asList(
            "Ch", "Server", "XtreamCallback",
            "FullSideAdapter", "GroupAdapter", "ItemAdapter", "ManageAdapter", "ServerAdapter"));
    // امتدادات على MainActivity يظلّلها عضو بنفس الاسم (يُفضَّل أن تبقى فارغة)
    private static final String[] KNOWN_SHADOWED_EXTENSIONS = new String[] {};

    private static File root(String... candidates) {
        for (String c : candidates) {
            File f = new File(c);
            if (f.isDirectory()) return f;
        }
        fail("لم يُعثر على مجلد المصدر. المحاولات: " + Arrays.toString(candidates) + " (cwd=" + new File(".").getAbsolutePath() + ")");
        return null;
    }

    private static List<File> productionJavaRoots() {
        List<File> roots = new ArrayList<>();
        for (String candidate : new String[] {"../app/src/main/java", "../feature/dlna/src/main/java", "../feature/src/main/java", "app/src/main/java", "feature/dlna/src/main/java", "feature/src/main/java", "src/main/java"}) {
            File dir = new File(candidate).getAbsoluteFile().toPath().normalize().toFile();
            if (dir.isDirectory() && !roots.contains(dir)) roots.add(dir);
        }
        if (roots.isEmpty()) return Arrays.asList(root("../feature/src/main/java", "feature/src/main/java", "src/main/java", "app/src/main/java"));
        return roots;
    }

    private static List<File> allProductionSources() {
        List<File> out = new ArrayList<>();
        for (File dir : productionJavaRoots()) out.addAll(sources(dir));
        return out;
    }

    private static File sourceFile(String relative) {
        for (File dir : productionJavaRoots()) {
            File candidate = new File(dir, "com/rabie/tv2/" + relative);
            if (candidate.isFile()) return candidate;
        }
        return new File(productionJavaRoots().get(0), "com/rabie/tv2/" + relative);
    }

    private static List<File> sources(File dir) {
        List<File> out = new ArrayList<>();
        File[] list = dir.listFiles();
        if (list == null) return out;
        for (File f : list) {
            if (f.isDirectory()) out.addAll(sources(f));
            else if (f.getName().endsWith(".kt") || f.getName().endsWith(".java")) out.add(f);
        }
        return out;
    }

    private static String read(File f) throws Exception {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    private static File mainActivityFile() {
        File f = sourceFile("features/main/MainActivity.kt");
        assertTrue("MainActivity.kt غير موجود في " + f, f.isFile());
        return f;
    }

    /** نتيجة مسح أعضاء MainActivity في العمق الأول. */
    static final class Members {
        final List<String> backing = new ArrayList<>();
        final List<String> lateinit = new ArrayList<>();
        final List<String> delegated = new ArrayList<>();
        final List<String> accessors = new ArrayList<>();
        final Set<String> funs = new HashSet<>();
        final Set<String> nestedTypes = new HashSet<>();
    }

    private static final Pattern PROP = Pattern.compile("(var|val)\\s+(\\w+)");
    private static final Pattern FUN = Pattern.compile("fun\\s+(?:<[^>]*>\\s*)?(?:[\\w.]+\\.)?(\\w+)\\s*\\(");
    private static final Pattern TYPE = Pattern.compile("(?:inner\\s+)?(?:data\\s+)?(?:class|interface|object)\\s+(\\w+)");

    static Members scan(String s) {
        Members m = new Members();
        int n = s.length();
        int i = s.indexOf('{', s.indexOf("class MainActivity")) + 1;
        int depth = 1, par = 0;
        while (i < n && depth >= 1) {
            char c = s.charAt(i);
            if (s.startsWith("//", i)) { int j = s.indexOf('\n', i); i = j < 0 ? n : j; continue; }
            if (s.startsWith("/*", i)) { int j = s.indexOf("*/", i + 2); i = j < 0 ? n : j + 2; continue; }
            if (s.startsWith("\"\"\"", i)) { int j = s.indexOf("\"\"\"", i + 3); i = j < 0 ? n : j + 3; continue; }
            if (c == '"') {
                i++;
                while (i < n && s.charAt(i) != '"') { if (s.charAt(i) == '\\') i++; i++; }
                i++;
                continue;
            }
            if (c == '\'') {
                int j = i + 1;
                j += (j < n && s.charAt(j) == '\\') ? 2 : 1;
                if (j < n && s.charAt(j) == '\'') { i = j + 1; continue; }
            }
            if (depth == 1 && par == 0 && (i == 0 || !Character.isLetterOrDigit(s.charAt(i - 1)) && s.charAt(i - 1) != '.')) {
                Matcher pm = PROP.matcher(s).region(i, n);
                if (pm.lookingAt()) {
                    int k = i;
                    while (k > 0 && "\n;{}".indexOf(s.charAt(k - 1)) < 0) k--;
                    String mods = s.substring(k, i);
                    int e = s.indexOf('\n', i);
                    String tail = s.substring(i, e < 0 ? n : e);
                    String nxt = e < 0 ? "" : s.substring(e + 1, Math.min(n, e + 120)).replaceAll("^\\s+", "");
                    String name = pm.group(2);
                    if (mods.contains("lateinit")) m.lateinit.add(name);
                    else if (Pattern.compile("\\b" + name + "\\s*(:[^=]*)?\\s+by\\s").matcher(tail).find()) m.delegated.add(name);
                    else if (Pattern.compile("^(get|set)\\s*\\(").matcher(nxt).find()
                            || Pattern.compile("\\)\\s*:\\s*[\\w<>?, ]+\\s*get\\(").matcher(tail).find()
                            || Pattern.compile("\\b" + name + "\\s*(:[^=]*)?\\s+get\\(").matcher(tail).find()) m.accessors.add(name);
                    else m.backing.add(name);
                }
                Matcher fm = FUN.matcher(s).region(i, n);
                if (fm.lookingAt()) m.funs.add(fm.group(1));
                Matcher tm = TYPE.matcher(s).region(i, n);
                if (tm.lookingAt() && !(i >= 2 && s.startsWith("::", i - 2))) m.nestedTypes.add(tm.group(1));
            }
            if (c == '(') par++;
            else if (c == ')') par--;
            else if (c == '{') depth++;
            else if (c == '}') depth--;
            i++;
        }
        return m;
    }

    @Test
    public void productionSourcesContainNoTestFrameworks() throws Exception {
        File[] roots = new File[] {
                root("src/main", "app/src/main"),
                root("../data/src/main", "data/src/main"),
                root("../domain/src/main", "domain/src/main")};
        List<String> offenders = new ArrayList<>();
        for (File r : roots) {
            for (File f : sources(r)) {
                String s = read(f);
                if (s.contains("org.junit") || s.contains("androidx.test") || s.contains("org.mockito")) offenders.add(f.getPath());
            }
        }
        assertTrue("مراجع لأطر اختبار داخل شيفرة الإنتاج: " + offenders, offenders.isEmpty());
    }

    @Test
    public void mainActivityNestedTypesDoNotGrow() throws Exception {
        Members m = scan(read(mainActivityFile()));
        Set<String> extra = new HashSet<>(m.nestedTypes);
        extra.removeAll(ALLOWED_NESTED_TYPES);
        assertTrue("أصناف جديدة متداخلة داخل MainActivity (ضعها في ملف مستقل): " + extra, extra.isEmpty());
    }

    @Test
    public void mainActivityRawStateDoesNotGrow() throws Exception {
        Members m = scan(read(mainActivityFile()));
        assertTrue("حقول حالة خام في MainActivity: " + m.backing.size() + " > " + MAX_BACKING_FIELDS
                + " — انقل الحالة الجديدة إلى مالك مستقل بدل MainActivity", m.backing.size() <= MAX_BACKING_FIELDS);
        assertTrue("lateinit في MainActivity: " + m.lateinit.size() + " > " + MAX_LATEINIT, m.lateinit.size() <= MAX_LATEINIT);
    }

    @Test
    public void noExtensionIsShadowedByAMemberOfMainActivity() throws Exception {
        Members m = scan(read(mainActivityFile()));
        Set<String> allowed = new HashSet<>(Arrays.asList(KNOWN_SHADOWED_EXTENSIONS));
        Pattern ext = Pattern.compile("fun\\s+MainActivity\\.(\\w+)\\s*\\(");
        List<String> shadowed = new ArrayList<>();
        for (File f : allProductionSources()) {
            if (!f.getName().endsWith(".kt")) continue;
            Matcher x = ext.matcher(read(f));
            while (x.find()) {
                String name = x.group(1);
                if (m.funs.contains(name) && !allowed.contains(name)) shadowed.add(name + " @ " + f.getName());
            }
        }
        assertTrue("امتدادات مكرّرة يظلّلها عضو في MainActivity (العضو هو المستدعى دائمًا): " + shadowed, shadowed.isEmpty());
    }
    @Test
    public void extractedOwnersDoNotDependOnActivity() throws Exception {
        for (String path : new String[] {
            "features/cast/ui/CastSessionOwner191.kt",
            "features/dlna/control/DlnaControlTransport191.java",
            "features/dlna/control/DlnaSend191.kt",
            "features/dlna/live/DlnaProxyServer191.java",
            "features/dlna/live/DlnaLiveStream191.kt",
            "features/dlna/discovery/DlnaDiscovery191.kt",
            "features/dlna/media/DlnaMediaHttp191.kt",
            "features/dlna/movie/MovieDlnaRuntime191.kt",
            "features/dlna/movie/MovieRelay172.java",
            "features/dlna/movie/MovieRelay174.java",
            "features/dlna/movie/MovieXml174.java",
            "features/dlna/movie/MovieRelaySession191.java",
            "playback/engine/Media3Preparation191.kt"}) {
            File owner = path.startsWith("features/")
                    ? sourceFile(path)
                    : new File("playback/src/main/java/com/rabie/tv2/playback/engine/Media3Preparation191.kt");
            if (!owner.isFile()) owner = new File("../playback/src/main/java/com/rabie/tv2/playback/engine/Media3Preparation191.kt");
            String source = read(owner);
            assertTrue(path + " depends on Activity", !source.contains("MainActivity"));
        }
        String activity = read(mainActivityFile());
        for (String old : new String[] {"dlnaBusy", "dlnaLastErr", "dlnaLastAct", "dlnaLastSvc", "dlnaProxySrv", "dlnaProxyPort", "arNormCache", "latPhCache", "verifyInFlight"}) {
            assertTrue("Removed ownership reintroduced: " + old, !activity.contains(old));
        }
    }
    @Test public void productionModelsMustNotDependOnScreenNestedTypes() throws Exception {
        java.util.List<File> files = new java.util.ArrayList<>();
        for (File root : productionJavaRoots()) {
            try (java.util.stream.Stream<java.nio.file.Path> paths = java.nio.file.Files.walk(root.toPath())) {
                paths.filter(java.nio.file.Files::isRegularFile).filter(p -> p.toString().endsWith(".kt") || p.toString().endsWith(".java")).forEach(p -> files.add(p.toFile()));
            }
        }
        for (File file : files) {
            String text = read(file);
            assertFalse("Screen-owned record dependency: " + file, java.util.regex.Pattern.compile("MainActivity\\.(Ch|Server)\\b").matcher(text).find());
        }
    }
}
