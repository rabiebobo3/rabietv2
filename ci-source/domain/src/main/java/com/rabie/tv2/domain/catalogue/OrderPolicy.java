package com.rabie.tv2.domain.catalogue;

import java.util.*;
import java.util.regex.Pattern;

/** Stable ordering, independent of Android; old ||| records are a literal delimiter, not escaped text. */
public final class OrderPolicy {
    private OrderPolicy() {}
    public static List<String> legacy(String text) {
        if (text == null || text.isEmpty()) return new ArrayList<>();
        return unique(Arrays.asList(text.split(Pattern.quote("|||"), -1)));
    }
    public static List<String> unique(List<String> values) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String value : values) if (value != null && !value.isEmpty()) result.add(value);
        return new ArrayList<>(result);
    }
    public static List<String> apply(List<String> available, List<String> saved) {
        LinkedHashSet<String> remaining = new LinkedHashSet<>(available);
        List<String> result = new ArrayList<>();
        for (String value : saved) if (remaining.remove(value)) result.add(value);
        result.addAll(remaining);
        return result;
    }
    /** Explicit reorder updates visible entries; absent/hidden entries are not forgotten. */
    public static List<String> retainMissing(List<String> visibleOrder, List<String> previous) {
        List<String> combined = new ArrayList<>(visibleOrder);
        combined.addAll(previous);
        return unique(combined);
    }
    public static String itemKey(String id, String name) {
        return id != null && !id.isEmpty() ? id : "name:" + (name == null ? "" : name);
    }
}
