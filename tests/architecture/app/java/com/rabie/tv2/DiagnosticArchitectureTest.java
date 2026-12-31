package com.rabie.tv2;

import com.rabie.tv2.core.common.diagnostics.BoundedDiagnosticBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.core.common.diagnostics.BoundedDiagnostic169;
import com.rabie.tv2.core.common.memory.*;

/** Regression coverage for extracting an implementation behind its stable facade. */
public class DiagnosticArchitectureTest {
    @Test public void facadeAndCoreHaveIdenticalResults() {
        StringBuilder facade = new StringBuilder();
        StringBuilder core = new StringBuilder();
        Random random = new Random(176);
        String[] words = {"abc", "عربي", "\uD83D\uDE00", "\n", "123456789"};
        for (int i = 0; i < 2000; i++) {
            StringBuilder line = new StringBuilder();
            for (int j = 0, count = random.nextInt(30); j < count; j++) {
                line.append(words[random.nextInt(words.length)]);
            }
            int limit = 2 + random.nextInt(254);
            BoundedDiagnostic169.append(facade, line.toString(), limit);
            BoundedDiagnosticBuffer.append(core, line.toString(), limit);
            assertEquals(core.toString(), facade.toString());
            assertTrue(core.length() <= limit);
        }
    }

    @Test public void concurrentWritersStayBounded() throws Exception {
        StringBuilder buffer = new StringBuilder();
        List<Thread> writers = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < 500; j++) {
                    BoundedDiagnosticBuffer.append(buffer, "عربي\uD83D\uDE00\n", 1024);
                }
            });
            writers.add(t);
            t.start();
        }
        for (Thread t : writers) t.join();
        assertTrue(buffer.length() > 0);
        assertTrue(buffer.length() <= 1024);
        assertFalse(Character.isLowSurrogate(buffer.charAt(0)));
    }

    @Test public void stableFacadeRemainsResolvable() throws Exception {
        assertNotNull(Class.forName("com.rabie.tv2.core.common.diagnostics.BoundedDiagnostic169")
                .getMethod("append", StringBuilder.class, String.class, int.class));
        assertNotNull(Class.forName("com.rabie.tv2.core.common.diagnostics.BoundedDiagnosticBuffer"));
    }
}
