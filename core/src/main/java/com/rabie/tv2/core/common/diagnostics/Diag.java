package com.rabie.tv2.core.common.diagnostics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.rabie.tv2.application.CrashGuard;
import com.rabie.tv2.features.sources.servers.*;

/**
 * سجل مركزي للأخطاء التي يبتلعها التطبيق عمدًا حتى لا يتوقف (catch).
 * لا يغيّر أي سلوك: يسجّل موقع الخطأ (الملف:السطر) ونوعه وعدد مرات تكراره في ذاكرة محدودة،
 * ويُلحَق ملخصه بتقرير العطل (CrashGuard) فيسهل معرفة مكان المشكلة حتى في نسخة release.
 * لا يرمي استثناءً أبدًا ولا يحتفظ بأي كائن Throwable (فقط نصوص قصيرة).
 */
public final class Diag {
    private static final String APP_PREFIX = "com.rabie.tv2";
    private static final int MAX_KEYS = 150;
    private static final int MAX_MESSAGE = 140;
    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();
    private static long total = 0;
    private static long dropped = 0;

    private static final class Entry {
        final String where;
        final String type;
        String message;
        int count;
        long lastMillis;
        Entry(String where, String type) { this.where = where; this.type = type; }
    }

    private Diag() {}

    /** يُستدعى من كتل catch التي تتجاهل الخطأ عمدًا. */
    public static void swallowed(Throwable t) {
        try {
            if (t == null) return;
            String where = locate(t);
            String type = t.getClass().getSimpleName();
            String key = where + "|" + type;
            synchronized (ENTRIES) {
                total++;
                Entry e = ENTRIES.get(key);
                if (e == null) {
                    if (ENTRIES.size() >= MAX_KEYS) { dropped++; return; }
                    e = new Entry(where, type);
                    ENTRIES.put(key, e);
                }
                e.count++;
                e.lastMillis = System.currentTimeMillis();
                String m = redactMessage(t.getMessage());
                if (m != null) e.message = m.length() > MAX_MESSAGE ? m.substring(0, MAX_MESSAGE) : m;
            }
            try { android.util.Log.d("RabieTV2", where + " " + type); } catch (Throwable ignore) { }
        } catch (Throwable ignore) {
            // التشخيص لا يجوز أن يسبّب عطلًا بنفسه
        }
    }

    /** Best-effort redaction of structured secrets; ordinary error descriptions remain useful.
     * URLs are removed as a whole because IPTV credentials may be in path segments.
     * This is not a guarantee for arbitrary unlabelled secrets in free-form messages.
     */
    static String redactMessage(String message) {
        if (message == null) return null;
        String value = message.length() > 8192 ? message.substring(0, 8192) : message;
        value = value.replaceAll("(?i)\\b(?:https?|rtsp)://[^\\s<>\"']+", "[URL]");
        value = value.replaceAll("(?i)\\b(Bearer|Basic)\\s+[^\\s,;]+", "$1 [REDACTED]");
        value = value.replaceAll("(?i)([\"']?(?:password|passwd|pwd|username|token|access_token|refresh_token|authorization|cookie|mac|api_key)[\"']?\\s*[:=]\\s*)(?:\"[^\"]*\"|'[^']*'|[^\\s,;&}]+)", "$1[REDACTED]");
        value = value.replaceAll("(?i)\\b(?:[0-9a-f]{2}:){5}[0-9a-f]{2}\\b", "[MAC]");
        return value;
    }

    /** أول إطار يعود لكود التطبيق (أقرب مكان للمشكلة)، وإلا أول إطار متاح. */
    static String locate(Throwable t) {
        StackTraceElement[] st = t.getStackTrace();
        if (st == null || st.length == 0) return "unknown";
        for (StackTraceElement f : st) {
            String c = f.getClassName();
            if (c != null && c.startsWith(APP_PREFIX) && !c.startsWith(Diag.class.getName())) return format(f);
        }
        return format(st[0]);
    }

    private static String format(StackTraceElement f) {
        String file = f.getFileName() == null ? "?" : f.getFileName();
        return file + ":" + f.getLineNumber() + " " + f.getMethodName();
    }

    /** ملخص نصي (الأكثر تكرارًا أولًا) محدود الحجم، يصلح لتقرير العطل. */
    public static String snapshot() { return snapshot(6000); }

    public static String snapshot(int maxChars) {
        try {
            List<Entry> list;
            long t, d;
            synchronized (ENTRIES) {
                list = new ArrayList<>();
                for (Entry original : ENTRIES.values()) {
                    Entry copy = new Entry(original.where, original.type);
                    copy.message = original.message;
                    copy.count = original.count;
                    copy.lastMillis = original.lastMillis;
                    list.add(copy);
                }
                t = total; d = dropped;
            }
            if (list.isEmpty()) return "لا أخطاء مبتلَعة مسجّلة";
            Collections.sort(list, new Comparator<Entry>() {
                @Override public int compare(Entry a, Entry b) { return Integer.compare(b.count, a.count); }
            });
            StringBuilder sb = new StringBuilder();
            sb.append("إجمالي الأخطاء المبتلَعة: ").append(t);
            if (d > 0) sb.append(" (غير مسجّل التفصيل: ").append(d).append(")");
            sb.append('\n');
            for (Entry e : list) {
                String line = e.count + "x " + e.where + " — " + e.type
                        + (e.message == null ? "" : ": " + e.message) + "\n";
                if (sb.length() + line.length() > maxChars) { sb.append("…\n"); break; }
                sb.append(line);
            }
            return sb.toString();
        } catch (Throwable ignore) {
            return "تعذر إنشاء ملخص التشخيص";
        }
    }

    /** للاختبارات فقط. */
    static void reset() {
        synchronized (ENTRIES) { ENTRIES.clear(); total = 0; dropped = 0; }
    }
}
