package com.rabie.tv2.core.common.diagnostics;

import com.rabie.tv2.core.common.diagnostics.BoundedDiagnosticBuffer;

/** Compatibility facade: keeps existing callers and JVM names stable. */
public final class BoundedDiagnostic169 {
    private BoundedDiagnostic169() {}

    public static void append(StringBuilder target, String line, int maxChars) {
        BoundedDiagnosticBuffer.append(target, line, maxChars);
    }
}
