package com.rabie.tv2;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.rabie.tv2.core.common.diagnostics.Diag;
import org.junit.Test;

public class DiagTest {
    @Test public void recordsLocationTypeAndCount() {
        for (int i = 0; i < 3; i++) {
            try { throw new IllegalStateException("boom"); } catch (Exception e) { Diag.swallowed(e); }
        }
        String s = Diag.snapshot();
        assertTrue(s, s.contains("IllegalStateException"));
        assertTrue(s, s.contains("DiagTest.java"));
        assertTrue(s, s.contains("x "));
    }

    @Test public void neverThrowsOnNullOrHugeInput() {
        Diag.swallowed(null);
        assertFalse(Diag.snapshot(50).length() > 200);
    }
}
